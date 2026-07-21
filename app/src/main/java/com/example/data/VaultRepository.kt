package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class VaultRepository(
    private val context: Context,
    private val vaultDao: VaultDao
) {
    val allItems: Flow<List<VaultItem>> = vaultDao.getAllItems()
    val allNotes: Flow<List<SecretNote>> = vaultDao.getAllNotes()

    fun getItemsByType(type: String): Flow<List<VaultItem>> = vaultDao.getItemsByType(type)

    // Password / Config operations
    suspend fun getPassword(): String? {
        return vaultDao.getConfig("vault_pin")?.configValue
    }

    suspend fun savePassword(pin: String) {
        vaultDao.saveConfig(VaultConfig("vault_pin", pin))
    }

    suspend fun isPasswordSet(): Boolean {
        return getPassword() != null
    }

    suspend fun getDecoyPassword(): String? {
        return vaultDao.getConfig("decoy_pin")?.configValue
    }

    suspend fun saveDecoyPassword(pin: String) {
        vaultDao.saveConfig(VaultConfig("decoy_pin", pin))
    }

    suspend fun getBookmarks(): String? {
        return vaultDao.getConfig("vault_bookmarks")?.configValue
    }

    suspend fun saveBookmarks(bookmarksStr: String) {
        vaultDao.saveConfig(VaultConfig("vault_bookmarks", bookmarksStr))
    }

    suspend fun isBiometricEnabled(): Boolean {
        return vaultDao.getConfig("biometric_enabled")?.configValue == "true"
    }

    suspend fun saveBiometricEnabled(enabled: Boolean) {
        vaultDao.saveConfig(VaultConfig("biometric_enabled", enabled.toString()))
    }

    // Notes
    suspend fun insertNote(note: SecretNote) = vaultDao.insertNote(note)

    suspend fun deleteNote(id: Int) = vaultDao.deleteNoteById(id)

    // Items (Photos/Videos)
    suspend fun deleteItem(item: VaultItem) {
        withContext(Dispatchers.IO) {
            try {
                val file = File(item.filePath)
                if (file.exists()) {
                    file.delete()
                }
                vaultDao.deleteItemById(item.id)
            } catch (e: Exception) {
                Log.e("VaultRepository", "Error deleting file: ${e.message}")
            }
        }
    }

    /**
     * Imports a file from a device Uri into the private secure storage.
     */
    suspend fun importFileFromUri(uri: Uri, fileType: String): Result<VaultItem> {
        return withContext(Dispatchers.IO) {
            try {
                val contentResolver = context.contentResolver
                
                // Get original filename and size
                var fileName = "imported_${UUID.randomUUID()}"
                var fileSize = 0L
                
                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIndex != -1) {
                            fileName = cursor.getString(nameIndex)
                        }
                        if (sizeIndex != -1) {
                            fileSize = cursor.getLong(sizeIndex)
                        }
                    }
                }

                // Ensure private vault directory exists
                val vaultDir = File(context.filesDir, "secure_vault")
                if (!vaultDir.exists()) {
                    vaultDir.mkdirs()
                }

                // Create a unique name to prevent collisions
                val fileExtension = fileName.substringAfterLast('.', "")
                val secureFileName = "enc_${System.currentTimeMillis()}_${UUID.randomUUID()}" + 
                        if (fileExtension.isNotEmpty()) ".$fileExtension" else ""
                val destFile = File(vaultDir, secureFileName)

                // Copy stream with buffered streams and larger buffer for maximum performance
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    java.io.BufferedInputStream(inputStream).use { bis ->
                        java.io.BufferedOutputStream(FileOutputStream(destFile)).use { bos ->
                            val buffer = ByteArray(128 * 1024) // 128KB buffer
                            var read: Int
                            while (bis.read(buffer).also { read = it } != -1) {
                                bos.write(buffer, 0, read)
                            }
                            bos.flush()
                        }
                    }
                } ?: return@withContext Result.failure(Exception("Could not open input stream"))

                // Save in Database
                val vaultItem = VaultItem(
                    name = fileName,
                    filePath = destFile.absolutePath,
                    fileType = fileType,
                    fileSize = if (fileSize > 0) fileSize else destFile.length()
                )
                vaultDao.insertItem(vaultItem)
                
                Result.success(vaultItem)
            } catch (e: Exception) {
                Log.e("VaultRepository", "Error importing file: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    /**
     * Deletes the original file from the system MediaStore/Gallery after import.
     */
    suspend fun deleteOriginalFile(uri: Uri): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                if (uri.scheme == "file") {
                    val file = uri.path?.let { File(it) }
                    if (file != null && file.exists()) {
                        val deleted = file.delete()
                        if (deleted) {
                            return@withContext Result.success(true)
                        }
                    }
                }

                val contentResolver = context.contentResolver
                
                // Strategy 1: Try DocumentProvider SAF deletion if it is a Document Uri
                if (android.provider.DocumentsContract.isDocumentUri(context, uri)) {
                    try {
                        val deleted = android.provider.DocumentsContract.deleteDocument(contentResolver, uri)
                        if (deleted) {
                            return@withContext Result.success(true)
                        }
                    } catch (e: Exception) {
                        Log.w("VaultRepository", "DocumentsContract.deleteDocument failed, trying contentResolver.delete: ${e.message}")
                    }
                }
                
                // Strategy 2: Direct deletion of URI
                val deleted = contentResolver.delete(uri, null, null)
                if (deleted > 0) {
                    Result.success(true)
                } else {
                    // Strategy 3: Try to map the document-provider URI to canonical MediaStore URI and delete it
                    val resolvedUri = resolveToMediaStoreUri(uri)
                    if (resolvedUri != null && resolvedUri != uri) {
                        try {
                            val deletedResolved = contentResolver.delete(resolvedUri, null, null)
                            if (deletedResolved > 0) {
                                Result.success(true)
                            } else {
                                Result.failure(Exception("Failed to delete original file (0 rows deleted)"))
                            }
                        } catch (e: SecurityException) {
                            // Propagate SecurityException for the resolved MediaStore URI to prompt the user
                            throw e
                        }
                    } else {
                        Result.failure(Exception("No rows deleted"))
                    }
                }
            } catch (e: SecurityException) {
                // Catching SecurityException/RecoverableSecurityException to propagate to the ViewModel
                Result.failure(e)
            } catch (e: Exception) {
                Log.e("VaultRepository", "Error deleting original: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    fun resolveToMediaStoreUri(uri: Uri): Uri? {
        try {
            val uriString = uri.toString()
            if (uriString.contains("com.android.providers.media.documents/document")) {
                val docId = android.provider.DocumentsContract.getDocumentId(uri)
                val split = docId.split(":")
                if (split.size == 2) {
                    val type = split[0]
                    val id = split[1]
                    return when (type) {
                        "image" -> Uri.withAppendedPath(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                        "video" -> Uri.withAppendedPath(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                        else -> null
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("VaultRepository", "Failed to resolve MediaStore URI: ${e.message}")
        }
        return null
    }

    /**
     * Restores/Exports a secure file from the vault back into the public system storage.
     */
    suspend fun exportFileToGallery(item: VaultItem): Result<Uri> {
        return withContext(Dispatchers.IO) {
            try {
                val file = File(item.filePath)
                if (!file.exists()) {
                    return@withContext Result.failure(Exception("Secure file does not exist"))
                }

                val contentResolver = context.contentResolver
                
                // Determine public collection URI
                val collectionUri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    when (item.fileType) {
                        "PHOTO" -> android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                        "VIDEO" -> android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        else -> android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
                    }
                } else {
                    null // Will write directly to the public directories on legacy Android
                }

                if (collectionUri == null) {
                    val publicDir = android.os.Environment.getExternalStoragePublicDirectory(
                        when (item.fileType) {
                            "PHOTO" -> android.os.Environment.DIRECTORY_PICTURES
                            "VIDEO" -> android.os.Environment.DIRECTORY_MOVIES
                            else -> android.os.Environment.DIRECTORY_DOWNLOADS
                        }
                    )
                    val destFile = File(publicDir, item.name)
                    file.inputStream().use { inStream ->
                        destFile.outputStream().use { outStream ->
                            inStream.copyTo(outStream)
                        }
                    }
                    android.media.MediaScannerConnection.scanFile(
                        context,
                        arrayOf(destFile.absolutePath),
                        null,
                        null
                    )
                    return@withContext Result.success(Uri.fromFile(destFile))
                }

                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, item.name)
                    val mimeType = when (item.fileType) {
                        "PHOTO" -> "image/*"
                        "VIDEO" -> "video/*"
                        else -> "*/*"
                    }
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mimeType)

                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        val relativePath = when (item.fileType) {
                            "PHOTO" -> android.os.Environment.DIRECTORY_PICTURES + "/Restored_Vault"
                            "VIDEO" -> android.os.Environment.DIRECTORY_MOVIES + "/Restored_Vault"
                            else -> android.os.Environment.DIRECTORY_DOWNLOADS + "/Restored_Vault"
                        }
                        put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                        put(android.provider.MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                }

                val insertedUri = contentResolver.insert(collectionUri, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to insert media row"))

                contentResolver.openOutputStream(insertedUri)?.use { outStream ->
                    file.inputStream().use { inStream ->
                        inStream.copyTo(outStream)
                    }
                }

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 0)
                    contentResolver.update(insertedUri, contentValues, null, null)
                }

                Result.success(insertedUri)
            } catch (e: Exception) {
                Log.e("VaultRepository", "Error exporting: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    fun getDeletedItems(): Flow<List<VaultItem>> = vaultDao.getDeletedItems()

    suspend fun downloadToVault(
        url: String,
        contentDisposition: String?,
        mimeType: String?,
        onProgress: (Int) -> Unit
    ): Result<VaultItem> {
        return withContext(Dispatchers.IO) {
            try {
                // Resolve filename
                var fileName = "downloaded_${System.currentTimeMillis()}"
                if (!contentDisposition.isNullOrEmpty()) {
                    val index = contentDisposition.indexOf("filename=")
                    if (index != -1) {
                        var rawName = contentDisposition.substring(index + 9)
                        if (rawName.startsWith("\"") && rawName.endsWith("\"")) {
                            rawName = rawName.substring(1, rawName.length - 1)
                        } else if (rawName.contains(";")) {
                            rawName = rawName.substringBefore(";")
                        }
                        fileName = rawName.trim()
                    }
                } else {
                    // Try to extract from URL
                    val lastSegment = url.substringAfterLast('/')
                    val queryIndex = lastSegment.indexOf('?')
                    val nameCandidate = if (queryIndex != -1) lastSegment.substring(0, queryIndex) else lastSegment
                    if (nameCandidate.isNotEmpty() && nameCandidate.contains('.')) {
                        fileName = nameCandidate
                    }
                }

                // Determine file type (PHOTO, VIDEO, FILE)
                val type = when {
                    mimeType?.startsWith("image/") == true -> "PHOTO"
                    mimeType?.startsWith("video/") == true -> "VIDEO"
                    fileName.endsWith(".jpg", ignoreCase = true) || fileName.endsWith(".jpeg", ignoreCase = true) || fileName.endsWith(".png", ignoreCase = true) || fileName.endsWith(".gif", ignoreCase = true) -> "PHOTO"
                    fileName.endsWith(".mp4", ignoreCase = true) || fileName.endsWith(".mkv", ignoreCase = true) || fileName.endsWith(".avi", ignoreCase = true) || fileName.endsWith(".mov", ignoreCase = true) -> "VIDEO"
                    else -> "FILE"
                }

                val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout = 15000
                conn.requestMethod = "GET"
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                conn.connect()

                if (conn.responseCode != java.net.HttpURLConnection.HTTP_OK) {
                    return@withContext Result.failure(Exception("HTTP error ${conn.responseCode}"))
                }

                val fileLength = conn.contentLength
                val inputStream = conn.inputStream

                val vaultDir = File(context.filesDir, "secure_vault")
                if (!vaultDir.exists()) {
                    vaultDir.mkdirs()
                }

                val fileExtension = fileName.substringAfterLast('.', "")
                val secureFileName = "enc_${System.currentTimeMillis()}_${UUID.randomUUID()}" + 
                        if (fileExtension.isNotEmpty()) ".$fileExtension" else ""
                val destFile = File(vaultDir, secureFileName)

                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(4096)
                    var bytesRead: Int
                    var totalBytesRead = 0L
                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead
                        if (fileLength > 0) {
                            val percent = ((totalBytesRead * 100) / fileLength).toInt()
                            onProgress(percent)
                        } else {
                            onProgress(-1) // Indeterminate
                        }
                    }
                    output.flush()
                }

                // Save to DB
                val vaultItem = VaultItem(
                    name = fileName,
                    filePath = destFile.absolutePath,
                    fileType = type,
                    fileSize = destFile.length()
                )
                vaultDao.insertItem(vaultItem)
                Result.success(vaultItem)
            } catch (e: Exception) {
                Log.e("VaultRepository", "Error downloading file: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    suspend fun softDeleteItem(item: VaultItem) {
        withContext(Dispatchers.IO) {
            val updated = item.copy(isDeleted = true, deletedTimestamp = System.currentTimeMillis())
            vaultDao.insertItem(updated)
        }
    }

    suspend fun restoreDeletedItem(item: VaultItem) {
        withContext(Dispatchers.IO) {
            val updated = item.copy(isDeleted = false, deletedTimestamp = 0L)
            vaultDao.insertItem(updated)
        }
    }

    suspend fun purgeExpiredDeletedItems() {
        withContext(Dispatchers.IO) {
            try {
                val thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000L
                val threshold = System.currentTimeMillis() - thirtyDaysInMillis
                val deletedItems = vaultDao.getAllDeletedItemsRaw()
                for (item in deletedItems) {
                    if (item.deletedTimestamp < threshold) {
                        Log.i("VaultRepository", "Purging expired item: ${item.name}, deleted at ${item.deletedTimestamp}")
                        val file = File(item.filePath)
                        if (file.exists()) {
                            file.delete()
                        }
                        vaultDao.deleteItemById(item.id)
                    }
                }
            } catch (e: Exception) {
                Log.e("VaultRepository", "Error purging expired items: ${e.message}", e)
            }
        }
    }
}
