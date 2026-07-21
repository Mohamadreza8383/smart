package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.SecretNote
import com.example.data.VaultDatabase
import com.example.data.VaultItem
import com.example.data.VaultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Stack

class VaultViewModel(
    application: Application,
    private val repository: VaultRepository
) : AndroidViewModel(application) {

    // --- Calculator States ---
    private val _calcInput = MutableStateFlow("")
    val calcInput: StateFlow<String> = _calcInput.asStateFlow()

    private val _calcResult = MutableStateFlow("")
    val calcResult: StateFlow<String> = _calcResult.asStateFlow()

    private val _isPasswordSetState = MutableStateFlow(false)
    val isPasswordSetState: StateFlow<Boolean> = _isPasswordSetState.asStateFlow()

    private val _setupStep = MutableStateFlow(SetupStep.NONE)
    val setupStep: StateFlow<SetupStep> = _setupStep.asStateFlow()

    private var firstEnterPin = ""

    // --- Vault States ---
    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _isDecoyActive = MutableStateFlow(false)
    val isDecoyActive: StateFlow<Boolean> = _isDecoyActive.asStateFlow()

    private val _selectedTab = MutableStateFlow(VaultTab.PHOTOS)
    val selectedTab: StateFlow<VaultTab> = _selectedTab.asStateFlow()

    private val _selectedPhoto = MutableStateFlow<VaultItem?>(null)
    val selectedPhoto: StateFlow<VaultItem?> = _selectedPhoto.asStateFlow()

    private val _selectedVideo = MutableStateFlow<VaultItem?>(null)
    val selectedVideo: StateFlow<VaultItem?> = _selectedVideo.asStateFlow()

    private val _noteToEdit = MutableStateFlow<SecretNote?>(null)
    val noteToEdit: StateFlow<SecretNote?> = _noteToEdit.asStateFlow()

    private val _importProgress = MutableStateFlow<String?>(null)
    val importProgress: StateFlow<String?> = _importProgress.asStateFlow()

    private val _exportProgress = MutableStateFlow<String?>(null)
    val exportProgress: StateFlow<String?> = _exportProgress.asStateFlow()

    private val _pendingDeleteIntentSender = MutableStateFlow<android.content.IntentSender?>(null)
    val pendingDeleteIntentSender: StateFlow<android.content.IntentSender?> = _pendingDeleteIntentSender.asStateFlow()

    fun clearPendingDeleteIntentSender() {
        _pendingDeleteIntentSender.value = null
    }

    private val _bookmarks = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val bookmarks: StateFlow<List<Pair<String, String>>> = _bookmarks.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(false)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    // Room flows combined with decoy state
    val allPhotos: StateFlow<List<VaultItem>> = combine(
        repository.getItemsByType("PHOTO"),
        _isDecoyActive
    ) { items, isDecoy ->
        if (isDecoy) emptyList() else items
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVideos: StateFlow<List<VaultItem>> = combine(
        repository.getItemsByType("VIDEO"),
        _isDecoyActive
    ) { items, isDecoy ->
        if (isDecoy) emptyList() else items
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDeletedItems: StateFlow<List<VaultItem>> = combine(
        repository.getDeletedItems(),
        _isDecoyActive
    ) { items, isDecoy ->
        if (isDecoy) emptyList() else items
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotes: StateFlow<List<SecretNote>> = combine(
        repository.allNotes,
        _isDecoyActive
    ) { notes, isDecoy ->
        if (isDecoy) {
            listOf(
                SecretNote(
                    id = -1,
                    title = "لیست خرید سوپرمارکت",
                    content = "۱. شیر کم چرب\n۲. پنیر سفید\n۳. نان بربری\n۴. تخم مرغ ۱۰ عددی\n۵. گوجه و خیار تازه\n\nامروز حتماً قبل از ساعت ۷ شب خریداری شود تا مغازه بسته نشود.",
                    timestamp = System.currentTimeMillis() - 86400000
                ),
                SecretNote(
                    id = -2,
                    title = "برنامه تمرینی هفتگی",
                    content = "شنبه: سینه و جلو بازو\nیکشنبه: استراحت\nدوشنبه: پا و سرشانه\nسه شنبه: هوازی نیم ساعت\nچهارشنبه: پشت و پشت بازو\nپنجشنبه: استراحت فعال\nجمعه: پیاده‌روی در طبیعت",
                    timestamp = System.currentTimeMillis() - 172800000
                )
            )
        } else {
            notes
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    enum class SetupStep {
        NONE,
        ENTER_PIN,
        CONFIRM_PIN
    }

    enum class VaultTab {
        PHOTOS,
        VIDEOS,
        NOTES,
        BROWSER
    }

    init {
        checkPasswordStatus()
        purgeExpiredDeletedItems()
        loadBiometricSetting()
    }

    private fun loadBiometricSetting() {
        viewModelScope.launch {
            _isBiometricEnabled.value = repository.isBiometricEnabled()
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveBiometricEnabled(enabled)
            _isBiometricEnabled.value = enabled
        }
    }

    private fun purgeExpiredDeletedItems() {
        viewModelScope.launch {
            repository.purgeExpiredDeletedItems()
        }
    }

    private fun checkPasswordStatus() {
        viewModelScope.launch {
            val isSet = repository.isPasswordSet()
            _isPasswordSetState.value = isSet
            if (!isSet) {
                _setupStep.value = SetupStep.ENTER_PIN
            }
        }
    }

    // --- Calculator Engine Input Handling ---

    fun onCalculatorButtonClick(value: String) {
        when (value) {
            "C" -> {
                _calcInput.value = ""
                _calcResult.value = ""
            }
            "⌫" -> {
                val current = _calcInput.value
                if (current.isNotEmpty()) {
                    _calcInput.value = current.substring(0, current.length - 1)
                }
            }
            "=" -> {
                evaluateEquals()
            }
            else -> {
                // If it's a digit or operator, just append
                _calcInput.value += value
                // Auto evaluate result if it's safe to do so (ends with a number)
                tryAutoEvaluate()
            }
        }
    }

    private fun tryAutoEvaluate() {
        val expr = _calcInput.value
        if (expr.isEmpty()) return
        val lastChar = expr.last()
        if (lastChar.isDigit() || lastChar == '%') {
            try {
                val res = evaluateMathExpression(expr)
                if (res != null) {
                    _calcResult.value = res
                }
            } catch (e: Exception) {
                // Keep quiet during typing
            }
        }
    }

    private fun evaluateEquals() {
        val expr = _calcInput.value
        
        // 1. Check for Secret Password Lock Bypass or Setup
        viewModelScope.launch {
            val isSet = repository.isPasswordSet()
            if (!isSet) {
                handlePinSetup(expr)
            } else {
                val savedPin = repository.getPassword()
                val decoyPin = repository.getDecoyPassword()
                if (expr == savedPin && expr.isNotEmpty()) {
                    // Password Unlocked!
                    _isDecoyActive.value = false
                    _isVaultUnlocked.value = true
                    _calcInput.value = ""
                    _calcResult.value = ""
                    loadBookmarks()
                } else if (expr == decoyPin && expr.isNotEmpty()) {
                    // Decoy Password Unlocked!
                    _isDecoyActive.value = true
                    _isVaultUnlocked.value = true
                    _calcInput.value = ""
                    _calcResult.value = ""
                } else {
                    // Normal math evaluation
                    performMathEvaluation()
                }
            }
        }
    }

    private suspend fun handlePinSetup(expr: String) {
        // Must be digits only and length 4-8 for PIN security
        if (!expr.all { it.isDigit() } || expr.length < 4 || expr.length > 8) {
            _calcResult.value = "PIN must be 4-8 digits"
            return
        }

        when (_setupStep.value) {
            SetupStep.ENTER_PIN -> {
                firstEnterPin = expr
                _setupStep.value = SetupStep.CONFIRM_PIN
                _calcInput.value = ""
                _calcResult.value = "Confirm PIN and ="
            }
            SetupStep.CONFIRM_PIN -> {
                if (expr == firstEnterPin) {
                    repository.savePassword(expr)
                    _isPasswordSetState.value = true
                    _setupStep.value = SetupStep.NONE
                    _isVaultUnlocked.value = true // Automatically enter vault after setup
                    _calcInput.value = ""
                    _calcResult.value = ""
                } else {
                    _setupStep.value = SetupStep.ENTER_PIN
                    _calcInput.value = ""
                    _calcResult.value = "PIN mismatch! Try again"
                }
            }
            else -> {}
        }
    }

    private fun performMathEvaluation() {
        val expr = _calcInput.value
        try {
            val result = evaluateMathExpression(expr)
            if (result != null) {
                _calcResult.value = result
                _calcInput.value = result // Keep result as new starting point
            } else {
                _calcResult.value = "Error"
            }
        } catch (e: Exception) {
            _calcResult.value = "Error"
        }
    }

    // --- Infix Evaluation Engine ---
    private fun evaluateMathExpression(expression: String): String? {
        val cleanExpr = expression.replace("×", "*").replace("÷", "/")
        if (cleanExpr.isBlank()) return null
        
        return try {
            val tokens = tokenize(cleanExpr)
            val rpn = infixToRPN(tokens)
            val result = evaluateRPN(rpn)
            if (result % 1.0 == 0.0) {
                result.toInt().toString()
            } else {
                String.format("%.4f", result).trimEnd('0').trimEnd('.')
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            if (c.isWhitespace()) {
                i++
                continue
            }
            if (c.isDigit() || c == '.') {
                val sb = StringBuilder()
                while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                    sb.append(expr[i])
                    i++
                }
                tokens.add(sb.toString())
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '%') {
                tokens.add(c.toString())
                i++
            } else {
                // Unknown character, skip
                i++
            }
        }
        return tokens
    }

    private fun infixToRPN(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val operators = Stack<String>()
        
        val precedence = mapOf(
            "+" to 1, "-" to 1,
            "*" to 2, "/" to 2, "%" to 2
        )

        for (token in tokens) {
            if (token.first().isDigit() || token.contains('.')) {
                output.add(token)
            } else if (precedence.containsKey(token)) {
                while (!operators.isEmpty() && precedence.getOrDefault(operators.peek(), 0) >= precedence.getOrDefault(token, 0)) {
                    output.add(operators.pop())
                }
                operators.push(token)
            }
        }
        while (!operators.isEmpty()) {
            output.add(operators.pop())
        }
        return output
    }

    private fun evaluateRPN(rpn: List<String>): Double {
        val stack = Stack<Double>()
        for (token in rpn) {
            if (token.first().isDigit() || token.contains('.')) {
                stack.push(token.toDouble())
            } else {
                if (stack.size < 2) return 0.0
                val b = stack.pop()
                val a = stack.pop()
                val res = when (token) {
                    "+" -> a + b
                    "-" -> a - b
                    "*" -> a * b
                    "/" -> if (b != 0.0) a / b else throw ArithmeticException("Divide by zero")
                    "%" -> a % b
                    else -> 0.0
                }
                stack.push(res)
            }
        }
        return if (stack.isNotEmpty()) stack.pop() else 0.0
    }

    // --- Vault Features & Actions ---

    private val _isBiometricLocked = MutableStateFlow(false)
    val isBiometricLocked: StateFlow<Boolean> = _isBiometricLocked.asStateFlow()

    private val _biometricPromptTrigger = MutableStateFlow<Long>(0L)
    val biometricPromptTrigger: StateFlow<Long> = _biometricPromptTrigger.asStateFlow()

    fun triggerBiometricPrompt() {
        if (_isBiometricLocked.value) {
            _biometricPromptTrigger.value = System.currentTimeMillis()
        }
    }

    fun lockWithBiometric() {
        if (_isBiometricEnabled.value && _isVaultUnlocked.value) {
            _isBiometricLocked.value = true
        }
    }

    fun unlockWithBiometric() {
        _isBiometricLocked.value = false
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
        _isBiometricLocked.value = false
        _selectedTab.value = VaultTab.PHOTOS
    }

    fun selectTab(tab: VaultTab) {
        _selectedTab.value = tab
    }

    fun showPhoto(item: VaultItem?) {
        _selectedPhoto.value = item
    }

    fun showVideo(item: VaultItem?) {
        _selectedVideo.value = item
    }

    fun editNote(note: SecretNote?) {
        _noteToEdit.value = note
    }

    fun importMedia(uri: Uri, fileType: String) {
        _importProgress.value = "در حال درون‌ریزی فایل..."
        viewModelScope.launch {
            try {
                val result = repository.importFileFromUri(uri, fileType)
                if (result.isSuccess) {
                    _importProgress.value = "در حال حذف فایل اصلی از گالری..."
                    val deleteResult = repository.deleteOriginalFile(uri)
                    _importProgress.value = null
                    if (deleteResult.isFailure) {
                        val ex = deleteResult.exceptionOrNull()
                        if (ex is SecurityException) {
                            val targetUri = repository.resolveToMediaStoreUri(uri) ?: uri
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q && ex is android.app.RecoverableSecurityException) {
                                _pendingDeleteIntentSender.value = ex.userAction.actionIntent.intentSender
                            } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                                try {
                                    val contentResolver = getApplication<Application>().contentResolver
                                    val pendingIntent = android.provider.MediaStore.createDeleteRequest(contentResolver, listOf(targetUri))
                                    _pendingDeleteIntentSender.value = pendingIntent.intentSender
                                } catch (e: Exception) {
                                    android.util.Log.e("VaultViewModel", "Failed to create delete request", e)
                                }
                            }
                        } else {
                            android.widget.Toast.makeText(
                                getApplication(),
                                "فایل با موفقیت وارد شد اما نسخه اصلی حذف نگردید. خودتان می‌توانید آن را دستی حذف کنید.",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } else {
                    _importProgress.value = null
                    val errorMsg = result.exceptionOrNull()?.message ?: "خطا در کپی کردن فایل"
                    android.widget.Toast.makeText(getApplication(), "ناموفق: $errorMsg", android.widget.Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                android.util.Log.e("VaultViewModel", "Error importing media", e)
                _importProgress.value = null
                android.widget.Toast.makeText(getApplication(), "خطا در درون‌ریزی فایل", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun generateSampleGradientBitmap(color1: Int, color2: Int, title: String): android.graphics.Bitmap {
        val bitmap = android.graphics.Bitmap.createBitmap(800, 800, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        
        // Draw gradient background
        val paint = android.graphics.Paint()
        val shader = android.graphics.LinearGradient(
            0f, 0f, 800f, 800f,
            color1, color2,
            android.graphics.Shader.TileMode.CLAMP
        )
        paint.shader = shader
        canvas.drawRect(0f, 0f, 800f, 800f, paint)
        
        // Draw decorative abstract graphics (circles)
        paint.shader = null
        paint.color = android.graphics.Color.WHITE
        paint.alpha = 30
        canvas.drawCircle(400f, 400f, 300f, paint)
        paint.alpha = 50
        canvas.drawCircle(400f, 400f, 180f, paint)
        paint.alpha = 80
        canvas.drawCircle(400f, 400f, 90f, paint)
        
        // Draw decorative starry dots
        paint.color = android.graphics.Color.WHITE
        paint.alpha = 180
        canvas.drawCircle(150f, 200f, 5f, paint)
        canvas.drawCircle(650f, 180f, 8f, paint)
        canvas.drawCircle(200f, 600f, 4f, paint)
        canvas.drawCircle(600f, 550f, 6f, paint)
        canvas.drawCircle(300f, 150f, 3f, paint)
        canvas.drawCircle(500f, 700f, 5f, paint)
        
        // Draw center title/tag
        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 54f
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        }
        
        canvas.drawText(title, 400f, 420f, textPaint)
        
        return bitmap
    }

    fun importSampleGradient(color1: Int, color2: Int, name: String) {
        _importProgress.value = "در حال ساخت تصویر نمونه..."
        viewModelScope.launch {
            try {
                val bitmap = generateSampleGradientBitmap(color1, color2, name)
                val cacheDir = getApplication<Application>().cacheDir
                val tempFile = File(cacheDir, "sample_${System.currentTimeMillis()}.jpg")
                withContext(Dispatchers.IO) {
                    FileOutputStream(tempFile).use { out ->
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
                    }
                }
                val uri = Uri.fromFile(tempFile)
                val result = repository.importFileFromUri(uri, "PHOTO")
                _importProgress.value = null
                if (result.isSuccess) {
                    android.widget.Toast.makeText(getApplication(), "تصویر نمونه با موفقیت ساخته و وارد شد", android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(getApplication(), "خطا در ساخت تصویر", android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                android.util.Log.e("VaultViewModel", "Error generating sample image", e)
                _importProgress.value = null
                android.widget.Toast.makeText(getApplication(), "خطا در ساخت تصویر", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun downloadSampleVideo(videoUrl: String, fileName: String) {
        _importProgress.value = "در حال دانلود ویدیوی نمونه (ممکن است چند ثانیه طول بکشد)..."
        viewModelScope.launch {
            try {
                val cacheDir = getApplication<Application>().cacheDir
                val tempFile = File(cacheDir, "sample_${System.currentTimeMillis()}.mp4")
                
                val success = withContext(Dispatchers.IO) {
                    try {
                        val url = java.net.URL(videoUrl)
                        val connection = url.openConnection()
                        connection.connectTimeout = 15000
                        connection.readTimeout = 15000
                        connection.getInputStream().use { input ->
                            FileOutputStream(tempFile).use { output ->
                                val buffer = ByteArray(128 * 1024)
                                var bytesRead: Int
                                while (input.read(buffer).also { bytesRead = it } != -1) {
                                    output.write(buffer, 0, bytesRead)
                                }
                            }
                        }
                        true
                    } catch (e: Exception) {
                        android.util.Log.e("VaultViewModel", "Failed to download video stream", e)
                        false
                    }
                }
                
                if (!success) {
                    _importProgress.value = null
                    android.widget.Toast.makeText(getApplication(), "خطا در دانلود ویدیو. لطفا اتصال اینترنت را بررسی کنید.", android.widget.Toast.LENGTH_LONG).show()
                    return@launch
                }
                
                val uri = Uri.fromFile(tempFile)
                val result = repository.importFileFromUri(uri, "VIDEO")
                _importProgress.value = null
                if (result.isSuccess) {
                    android.widget.Toast.makeText(getApplication(), "ویدیوی نمونه با موفقیت وارد شد", android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(getApplication(), "خطا در وارد کردن ویدیو", android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                android.util.Log.e("VaultViewModel", "Error downloading sample video", e)
                _importProgress.value = null
                android.widget.Toast.makeText(getApplication(), "خطا در دانلود ویدیو. لطفا اتصال اینترنت را بررسی کنید.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    fun exportMedia(item: VaultItem, onCompleted: (Boolean, String) -> Unit) {
        _exportProgress.value = "در حال بازگردانی فایل به گالری..."
        viewModelScope.launch {
            val result = repository.exportFileToGallery(item)
            _exportProgress.value = null
            if (result.isSuccess) {
                // Delete from vault on successful export to complete the "Restore" action!
                repository.deleteItem(item)
                onCompleted(true, "فایل با موفقیت به پوشه Restored_Vault در گالری بازگردانده شد.")
            } else {
                onCompleted(false, "خطا در بازگردانی فایل: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun shareMedia(context: android.content.Context, item: VaultItem) {
        try {
            val file = java.io.File(item.filePath)
            if (!file.exists()) {
                android.widget.Toast.makeText(context, "فایل وجود ندارد", android.widget.Toast.LENGTH_SHORT).show()
                return
            }

            val fileProviderAuthority = "${context.packageName}.provider"
            val uri = androidx.core.content.FileProvider.getUriForFile(context, fileProviderAuthority, file)

            val mimeType = if (item.fileType == "PHOTO") "image/*" else "video/*"
            val shareIntent = android.content.Intent().apply {
                action = android.content.Intent.ACTION_SEND
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                type = mimeType
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(android.content.Intent.createChooser(shareIntent, "اشتراک‌گذاری با..."))
        } catch (e: Exception) {
            android.util.Log.e("VaultViewModel", "Error sharing: ${e.message}", e)
            android.widget.Toast.makeText(context, "خطا در اشتراک‌گذاری فایل", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun clearImportError() {
        _importProgress.value = null
    }

    fun deleteItem(item: VaultItem) {
        viewModelScope.launch {
            repository.softDeleteItem(item)
            if (_selectedPhoto.value?.id == item.id) {
                _selectedPhoto.value = null
            }
            if (_selectedVideo.value?.id == item.id) {
                _selectedVideo.value = null
            }
        }
    }

    fun restoreDeletedItem(item: VaultItem) {
        viewModelScope.launch {
            repository.restoreDeletedItem(item)
        }
    }

    fun permanentlyDeleteItem(item: VaultItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun saveNote(title: String, content: String) {
        val current = _noteToEdit.value
        val note = if (current != null) {
            current.copy(title = title, content = content, timestamp = System.currentTimeMillis())
        } else {
            SecretNote(title = title, content = content)
        }
        
        viewModelScope.launch {
            repository.insertNote(note)
            _noteToEdit.value = null
        }
    }

    fun deleteNote(note: SecretNote) {
        viewModelScope.launch {
            repository.deleteNote(note.id)
            if (_noteToEdit.value?.id == note.id) {
                _noteToEdit.value = null
            }
        }
    }

    fun saveNewPassword(newPin: String) {
        viewModelScope.launch {
            repository.savePassword(newPin)
        }
    }

    fun saveDecoyPassword(newPin: String) {
        viewModelScope.launch {
            repository.saveDecoyPassword(newPin)
        }
    }

    fun getDecoyPassword(onResult: (String?) -> Unit) {
        viewModelScope.launch {
            onResult(repository.getDecoyPassword())
        }
    }

    fun getMainPassword(onResult: (String?) -> Unit) {
        viewModelScope.launch {
            onResult(repository.getPassword())
        }
    }

    fun loadBookmarks() {
        viewModelScope.launch {
            val saved = repository.getBookmarks()
            if (saved != null) {
                if (saved.isEmpty()) {
                    _bookmarks.value = emptyList()
                } else {
                    val list = saved.split("\n").mapNotNull { line ->
                        val parts = line.split("|||")
                        if (parts.size == 2) {
                            Pair(parts[0], parts[1])
                        } else null
                    }
                    _bookmarks.value = list
                }
            } else {
                // Default cool secure portals
                val defaultList = listOf(
                    Pair("DuckDuckGo (جستجوی امن)", "https://duckduckgo.com"),
                    Pair("Wikipedia (دانشنامه آزاد)", "https://fa.wikipedia.org"),
                    Pair("Google (گوگل)", "https://google.com"),
                    Pair("ProtonMail (ایمیل رمزنگاری‌شده)", "https://mail.proton.me")
                )
                _bookmarks.value = defaultList
                saveBookmarksList(defaultList)
            }
        }
    }

    fun addBookmark(title: String, url: String) {
        viewModelScope.launch {
            val current = _bookmarks.value.toMutableList()
            current.removeAll { it.second == url }
            current.add(0, Pair(title, url))
            _bookmarks.value = current
            saveBookmarksList(current)
        }
    }

    fun removeBookmark(url: String) {
        viewModelScope.launch {
            val current = _bookmarks.value.toMutableList()
            current.removeAll { it.second == url }
            _bookmarks.value = current
            saveBookmarksList(current)
        }
    }

    private suspend fun saveBookmarksList(list: List<Pair<String, String>>) {
        val str = list.joinToString("\n") { "${it.first}|||${it.second}" }
        repository.saveBookmarks(str)
    }

    // --- Secure Downloads and Ad Blocker States ---
    private val _downloads = MutableStateFlow<List<DownloadInfo>>(emptyList())
    val downloads: StateFlow<List<DownloadInfo>> = _downloads.asStateFlow()

    private val _blockedTrackersCount = MutableStateFlow(0)
    val blockedTrackersCount: StateFlow<Int> = _blockedTrackersCount.asStateFlow()

    fun incrementBlockedTrackers() {
        _blockedTrackersCount.value += 1
    }

    fun resetBlockedTrackers() {
        _blockedTrackersCount.value = 0
    }

    fun removeDownloadFromList(id: String) {
        _downloads.value = _downloads.value.filter { it.id != id }
    }

    fun startDownload(url: String, contentDisposition: String?, mimeType: String?) {
        val downloadId = java.util.UUID.randomUUID().toString()
        var tempName = "downloaded_${System.currentTimeMillis()}"
        if (!contentDisposition.isNullOrEmpty()) {
            val index = contentDisposition.indexOf("filename=")
            if (index != -1) {
                var rawName = contentDisposition.substring(index + 9)
                if (rawName.startsWith("\"") && rawName.endsWith("\"")) {
                    rawName = rawName.substring(1, rawName.length - 1)
                } else if (rawName.contains(";")) {
                    rawName = rawName.substringBefore(";")
                }
                tempName = rawName.trim()
            }
        } else {
            val lastSegment = url.substringAfterLast('/')
            val queryIndex = lastSegment.indexOf('?')
            val nameCandidate = if (queryIndex != -1) lastSegment.substring(0, queryIndex) else lastSegment
            if (nameCandidate.isNotEmpty() && nameCandidate.contains('.')) {
                tempName = nameCandidate
            }
        }

        val type = when {
            mimeType?.startsWith("image/") == true -> "PHOTO"
            mimeType?.startsWith("video/") == true -> "VIDEO"
            tempName.endsWith(".jpg", ignoreCase = true) || tempName.endsWith(".jpeg", ignoreCase = true) || tempName.endsWith(".png", ignoreCase = true) || tempName.endsWith(".gif", ignoreCase = true) -> "PHOTO"
            tempName.endsWith(".mp4", ignoreCase = true) || tempName.endsWith(".mkv", ignoreCase = true) || tempName.endsWith(".avi", ignoreCase = true) || tempName.endsWith(".mov", ignoreCase = true) -> "VIDEO"
            else -> "FILE"
        }

        val newDownload = DownloadInfo(
            id = downloadId,
            fileName = tempName,
            progress = 0,
            totalSizeStr = "در حال محاسبه...",
            status = "در حال دانلود",
            fileType = type,
            vaultItem = null
        )
        _downloads.value = _downloads.value + newDownload

        viewModelScope.launch {
            val result = repository.downloadToVault(url, contentDisposition, mimeType) { progress ->
                _downloads.value = _downloads.value.map {
                    if (it.id == downloadId) {
                        it.copy(
                            progress = progress,
                            status = if (progress == 100) "کامل شده" else "در حال دانلود"
                        )
                    } else it
                }
            }
            if (result.isSuccess) {
                val item = result.getOrNull()
                val sizeStr = if (item != null) {
                    val bytes = item.fileSize
                    when {
                        bytes >= 1024 * 1024 -> String.format("%.2f MB", bytes / (1024f * 1024f))
                        bytes >= 1024 -> String.format("%.2f KB", bytes / 1024f)
                        else -> "$bytes Bytes"
                    }
                } else "نامشخص"

                _downloads.value = _downloads.value.map {
                    if (it.id == downloadId) {
                        it.copy(
                            progress = 100,
                            status = "کامل شده",
                            totalSizeStr = sizeStr,
                            fileName = item?.name ?: it.fileName,
                            vaultItem = item
                        )
                    } else it
                }
            } else {
                _downloads.value = _downloads.value.map {
                    if (it.id == downloadId) {
                        it.copy(status = "ناموفق")
                    } else it
                }
            }
        }
    }

    fun exportDownloadedFile(download: DownloadInfo, onCompleted: (Boolean, String) -> Unit) {
        val item = download.vaultItem ?: return
        _exportProgress.value = "در حال انتقال فایل به پوشه عمومی گوشی..."
        viewModelScope.launch {
            val result = repository.exportFileToGallery(item)
            _exportProgress.value = null
            if (result.isSuccess) {
                // Remove from vault on success, keep it in download history but clear the vaultItem reference
                repository.deleteItem(item)
                _downloads.value = _downloads.value.map {
                    if (it.id == download.id) {
                        it.copy(status = "منتقل شد", vaultItem = null)
                    } else it
                }
                onCompleted(true, "فایل با موفقیت به فضای عمومی گوشی منتقل شد.")
            } else {
                onCompleted(false, "خطا در انتقال فایل: ${result.exceptionOrNull()?.message}")
            }
        }
    }
}

data class DownloadInfo(
    val id: String,
    val fileName: String,
    val progress: Int,
    val totalSizeStr: String,
    val status: String, // "در حال دانلود", "کامل شده", "ناموفق"
    val fileType: String,
    val vaultItem: VaultItem? = null
)

// --- Factory ---
class VaultViewModelFactory(
    private val application: Application,
    private val repository: VaultRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VaultViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VaultViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
