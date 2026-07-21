package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.content.Intent
import android.util.Log
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.text.TextStyle
import android.widget.Toast
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SecretNote
import com.example.data.VaultItem
import com.example.ui.VaultViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedTab by viewModel.selectedTab.collectAsState()
    val photos by viewModel.allPhotos.collectAsState()
    val videos by viewModel.allVideos.collectAsState()
    val notes by viewModel.allNotes.collectAsState()
    val isDecoyActive by viewModel.isDecoyActive.collectAsState()

    val selectedPhoto by viewModel.selectedPhoto.collectAsState()
    val selectedVideo by viewModel.selectedVideo.collectAsState()
    val noteToEdit by viewModel.noteToEdit.collectAsState()
    val importProgress by viewModel.importProgress.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()

    val deleteIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.clearPendingDeleteIntentSender()
    }

    val pendingDeleteIntentSender by viewModel.pendingDeleteIntentSender.collectAsState()

    LaunchedEffect(pendingDeleteIntentSender) {
        pendingDeleteIntentSender?.let { sender ->
            try {
                val intentSenderRequest = androidx.activity.result.IntentSenderRequest.Builder(sender).build()
                deleteIntentLauncher.launch(intentSenderRequest)
            } catch (e: Exception) {
                android.util.Log.e("VaultScreen", "Failed to launch delete intent", e)
                viewModel.clearPendingDeleteIntentSender()
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(selectedTab) {
        searchQuery = ""
    }

    val filteredPhotos = remember(photos, searchQuery) {
        if (searchQuery.isBlank()) photos
        else photos.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val filteredVideos = remember(videos, searchQuery) {
        if (searchQuery.isBlank()) videos
        else videos.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val filteredNotes = remember(notes, searchQuery) {
        if (searchQuery.isBlank()) notes
        else notes.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.content.contains(searchQuery, ignoreCase = true)
        }
    }

    // Standard System Pickers using GetContent contract (fully automatic, no permission required)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.importMedia(it, "PHOTO") }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.importMedia(it, "VIDEO") }
    }

    // Alternative System Pickers using StartActivityForResult for maximum fallback compatibility
    val systemPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri = result.data?.data
            uri?.let { viewModel.importMedia(it, "PHOTO") }
        }
    }

    val systemVideoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri = result.data?.data
            uri?.let { viewModel.importMedia(it, "VIDEO") }
        }
    }



    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // High-fidelity Obsidian dark theme canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF040407),
                            Color(0xFF09090F),
                            Color(0xFF020203)
                        )
                    )
                )
        ) {
            // High-fidelity security glow accents
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x1F7A52D1), Color.Transparent),
                                radius = size.minDimension * 0.95f
                            ),
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.2f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x1200F5D4), Color.Transparent),
                                radius = size.minDimension * 0.85f
                            ),
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.8f)
                        )
                    }
            )
        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                if (selectedTab != VaultViewModel.VaultTab.BROWSER) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Safe",
                                    tint = Color(0xFF00F5D4), // Cyan security active accent
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = "صندوقچه امن",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        },
                        actions = {
                            if (!isDecoyActive) {
                                var showRecentlyDeletedDialog by remember { mutableStateOf(false) }
                                IconButton(
                                    onClick = { showRecentlyDeletedDialog = true },
                                    modifier = Modifier.testTag("recently_deleted_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Recently Deleted",
                                        tint = Color(0xFFFFB74D)
                                    )
                                }
                                if (showRecentlyDeletedDialog) {
                                    RecentlyDeletedDialog(
                                        viewModel = viewModel,
                                        onDismiss = { showRecentlyDeletedDialog = false }
                                    )
                                }

                                var showSettingsDialog by remember { mutableStateOf(false) }
                                IconButton(
                                    onClick = { showSettingsDialog = true },
                                    modifier = Modifier.testTag("settings_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = Color.White
                                    )
                                }
                                if (showSettingsDialog) {
                                    SettingsDialog(
                                        viewModel = viewModel,
                                        onDismiss = { showSettingsDialog = false }
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.lockVault() },
                                modifier = Modifier.testTag("lock_vault_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock Vault",
                                    tint = Color(0xFFFF5252)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color(0x14000000),
                            titleContentColor = Color.White,
                            actionIconContentColor = Color.White
                        ),
                        modifier = Modifier.border(
                            width = 0.5.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x15FFFFFF), Color.Transparent)
                            ),
                            shape = androidx.compose.ui.graphics.RectangleShape
                        )
                    )
                }
            },
            floatingActionButton = {
                val fabBg = Brush.verticalGradient(listOf(Color(0xFF9D4EDD), Color(0xFF7B2CBF)))
                val borderBrush = Brush.verticalGradient(listOf(Color(0xFFC77DFF), Color(0xFF5A189A)))
                when (selectedTab) {
                    VaultViewModel.VaultTab.PHOTOS -> {
                        FloatingActionButton(
                            onClick = {
                                launchSystemPhotoPickerDirect(context, photoPickerLauncher, systemPhotoPickerLauncher)
                            },
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .testTag("add_photo_fab")
                                .background(fabBg, CircleShape)
                                .border(1.dp, borderBrush, CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Photo")
                        }
                    }
                    VaultViewModel.VaultTab.VIDEOS -> {
                        FloatingActionButton(
                            onClick = {
                                launchSystemVideoPickerDirect(context, videoPickerLauncher, systemVideoPickerLauncher)
                            },
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .testTag("add_video_fab")
                                .background(fabBg, CircleShape)
                                .border(1.dp, borderBrush, CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Video")
                        }
                    }
                    VaultViewModel.VaultTab.NOTES -> {
                        FloatingActionButton(
                            onClick = { viewModel.editNote(SecretNote(title = "", content = "")) },
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .testTag("add_note_fab")
                                .background(fabBg, CircleShape)
                                .border(1.dp, borderBrush, CircleShape)
                        ) {
                            Icon(Icons.Default.NoteAdd, contentDescription = "Add Note")
                        }
                    }
                    VaultViewModel.VaultTab.BROWSER -> {
                        // No FAB needed for Browser tab
                    }
                }
            }
        ) { innerPadding ->
            val tabsToDisplay = if (isDecoyActive) {
                listOf(VaultViewModel.VaultTab.PHOTOS, VaultViewModel.VaultTab.VIDEOS, VaultViewModel.VaultTab.NOTES)
            } else {
                VaultViewModel.VaultTab.values().toList()
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Glassy Tabs with elegant rounded container
                TabRow(
                    selectedTabIndex = tabsToDisplay.indexOf(selectedTab).coerceAtLeast(0),
                    containerColor = Color(0x1F000000),
                    contentColor = Color.White,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    indicator = @Composable { tabPositions ->
                        val selectedIndex = tabsToDisplay.indexOf(selectedTab).coerceAtLeast(0)
                        if (selectedIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                                color = Color(0xFF00F5D4)
                            )
                        }
                    }
                ) {
                    tabsToDisplay.forEach { tab ->
                        val isSelected = selectedTab == tab
                        Tab(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(tab) },
                            selectedContentColor = Color(0xFF00F5D4),
                            unselectedContentColor = Color.White.copy(alpha = 0.5f),
                            text = {
                                Text(
                                    text = when (tab) {
                                        VaultViewModel.VaultTab.PHOTOS -> "تصاویر (${photos.size})"
                                        VaultViewModel.VaultTab.VIDEOS -> "ویدیوها (${videos.size})"
                                        VaultViewModel.VaultTab.NOTES -> "یادداشت‌ها (${notes.size})"
                                        VaultViewModel.VaultTab.BROWSER -> "مرورگر"
                                    },
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        VaultViewModel.VaultTab.PHOTOS -> Icons.Default.Image
                                        VaultViewModel.VaultTab.VIDEOS -> Icons.Default.Movie
                                        VaultViewModel.VaultTab.NOTES -> Icons.Default.Description
                                        VaultViewModel.VaultTab.BROWSER -> Icons.Default.Language
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }

                // Dynamic Search Bar
                if (selectedTab == VaultViewModel.VaultTab.PHOTOS ||
                    selectedTab == VaultViewModel.VaultTab.VIDEOS ||
                    selectedTab == VaultViewModel.VaultTab.NOTES) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("جستجو در بین فایل‌ها...", color = Color.White.copy(alpha = 0.4f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x1A000000))
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0x229D4EDD), Color(0x1200F5D4))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("vault_search_input"),
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Right),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00F5D4),
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "پاک کردن",
                                        tint = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    )
                }

                // Tab contents
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    when (selectedTab) {
                        VaultViewModel.VaultTab.PHOTOS -> {
                            PhotosGrid(
                                photos = filteredPhotos,
                                onPhotoClick = { viewModel.showPhoto(it) }
                            )
                        }
                        VaultViewModel.VaultTab.VIDEOS -> {
                            VideosGrid(
                                videos = filteredVideos,
                                onVideoClick = { viewModel.showVideo(it) }
                            )
                        }
                        VaultViewModel.VaultTab.NOTES -> {
                            NotesList(
                                notes = filteredNotes,
                                onNoteClick = { viewModel.editNote(it) },
                                onDeleteNote = { viewModel.deleteNote(it) }
                            )
                        }
                        VaultViewModel.VaultTab.BROWSER -> {
                            SecureBrowser(viewModel = viewModel)
                        }
                    }
                }
            }
        }

        // Sleek full screen Biometric Lock Overlay
        val isBiometricLocked by viewModel.isBiometricLocked.collectAsState()
        if (isBiometricLocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFA040407)) // Deep high-contrast obsidian black backdrop
                    .clickable(enabled = true, onClick = {}) // Block background clicks
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Glassmorphic Fingerprint Shield
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0x3300F5D4), Color.Transparent)
                                )
                            )
                            .border(
                                width = 2.dp,
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color(0xFF7A52D1), Color(0xFF00F5D4), Color(0xFF7A52D1))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "اثر انگشت",
                            tint = Color(0xFF00F5D4),
                            modifier = Modifier.size(64.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = "صندوقچه قفل شده است",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "لطفاً برای ادامه کار، هویت خود را با اثر انگشت تأیید کنید تا وضعیت قبلی شما کاملاً حفظ شود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    Button(
                        onClick = { viewModel.triggerBiometricPrompt() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7A52D1)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(56.dp)
                            .border(1.dp, Color(0x3300F5D4), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "اسکن اثر انگشت",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Full screen Viewers & Progress dialogs
    if (selectedPhoto != null) {
        PhotoViewerDialog(
            item = selectedPhoto!!,
            onClose = { viewModel.showPhoto(null) },
            onDelete = {
                viewModel.deleteItem(selectedPhoto!!)
            },
            onExport = {
                viewModel.exportMedia(selectedPhoto!!) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            },
            onShare = {
                viewModel.shareMedia(context, selectedPhoto!!)
            }
        )
    }

    if (selectedVideo != null) {
        VideoPlayerDialog(
            item = selectedVideo!!,
            onClose = { viewModel.showVideo(null) },
            onDelete = {
                viewModel.deleteItem(selectedVideo!!)
            },
            onExport = {
                viewModel.exportMedia(selectedVideo!!) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            },
            onShare = {
                viewModel.shareMedia(context, selectedVideo!!)
            }
        )
    }

    if (noteToEdit != null) {
        NoteEditorDialog(
            note = noteToEdit!!,
            onClose = { viewModel.editNote(null) },
            onSave = { title, content ->
                viewModel.saveNote(title, content)
            }
        )
    }

    if (importProgress != null) {
        ImportingDialog(message = importProgress!!)
    }

    if (exportProgress != null) {
        ImportingDialog(message = exportProgress!!)
    }
}

// --- Photos Grid ---
@Composable
fun PhotosGrid(
    photos: List<VaultItem>,
    onPhotoClick: (VaultItem) -> Unit
) {
    if (photos.isEmpty()) {
        EmptyStateView(
            title = "تصویری وجود ندارد",
            description = "با فشردن دکمه + در پایین صفحه، تصاویر خود را به صورت امن و مخفیانه وارد صندوقچه کنید."
        )
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(photos, key = { it.id }) { photo ->
                val bitmap = rememberVaultImage(photo.filePath)
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x1F000000))
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x33FFFFFF), Color(0x08FFFFFF))
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onPhotoClick(photo) }
                        .testTag("photo_item_${photo.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = photo.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- Videos Grid ---
@Composable
fun VideosGrid(
    videos: List<VaultItem>,
    onVideoClick: (VaultItem) -> Unit
) {
    if (videos.isEmpty()) {
        EmptyStateView(
            title = "ویدیویی وجود ندارد",
            description = "با فشردن دکمه + در پایین صفحه، ویدیوهای شخصی خود را مخفی کرده و داخل صندوقچه نگه‌داری کنید."
        )
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(videos, key = { it.id }) { video ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.2f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x33FFFFFF), Color(0x05FFFFFF))
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onVideoClick(video) }
                        .testTag("video_item_${video.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0x2A000000)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Background display / Video symbol
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color(0x7F7A52D1), Color(0x227A52D1))
                                        ),
                                        CircleShape
                                    )
                                    .border(1.dp, Color(0x60D0BCFF), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color(0xFFEADDFF),
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = video.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatSize(video.fileSize),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Notes List ---
@Composable
fun NotesList(
    notes: List<SecretNote>,
    onNoteClick: (SecretNote) -> Unit,
    onDeleteNote: (SecretNote) -> Unit
) {
    if (notes.isEmpty()) {
        EmptyStateView(
            title = "یادداشتی وجود ندارد",
            description = "یادداشت‌های مخفی، اطلاعات ورود، کارت‌های بانکی یا لیست کارهای محرمانه خود را اینجا ثبت کنید."
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(notes, key = { it.id }) { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0x339D4EDD), Color(0x1000F5D4))
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onNoteClick(note) }
                        .testTag("note_item_${note.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0x14000000)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Stylized document icon
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0x159D4EDD))
                                .border(0.5.dp, Color(0x2F9D4EDD), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = Color(0xFF00F5D4),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                  text = note.title.ifEmpty { "یادداشت بدون عنوان" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.7f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = formatDate(note.timestamp),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD0BCFF),
                                fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = { onDeleteNote(note) },
                            modifier = Modifier.testTag("delete_note_${note.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFFF8B8B)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Empty State UI ---
@Composable
fun EmptyStateView(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            // Pulsing cyber-security glowing rings
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0x229D4EDD),
                    radius = size.minDimension * 0.42f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )
                drawCircle(
                    color = Color(0x0F00F5D4),
                    radius = size.minDimension * 0.52f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                )
            }
            // Futuristic glowing lock icon container
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x1F9D4EDD), Color(0x0B00F5D4))
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x809D4EDD), Color(0x3000F5D4))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFF00F5D4),
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}

// --- Photo Viewer Dialog ---
@Composable
fun PhotoViewerDialog(
    item: VaultItem,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    onShare: () -> Unit
) {
    val bitmap = rememberVaultImage(item.filePath, reqWidth = 1024, reqHeight = 1024)
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var showDetails by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040407))
        ) {
            // Interactive Zoomable Image Frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            if (scale > 1f) {
                                offset = androidx.compose.ui.geometry.Offset(
                                    x = offset.x + pan.x,
                                    y = offset.y + pan.y
                                )
                            } else {
                                offset = androidx.compose.ui.geometry.Offset.Zero
                            }
                        }
                    }
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        // Double tap or single tap to reset zoom
                        if (scale > 1f) {
                            scale = 1f; offset = androidx.compose.ui.geometry.Offset.Zero
                        } else {
                            showDetails = false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }
            }

            // Top Action Bar with glass effect
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Text(
                    text = item.name,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    textAlign = TextAlign.Right
                )

                // Info Details Toggle Button
                IconButton(
                    onClick = { showDetails = !showDetails },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (showDetails) Color(0x3300F5D4) else Color.Black.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Details",
                        tint = if (showDetails) Color(0xFF00F5D4) else Color.White
                    )
                }
            }

            // File Details Overlay Panel
            AnimatedVisibility(
                visible = showDetails,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp, start = 16.dp, end = 16.dp)
            ) {
                val file = java.io.File(item.filePath)
                val fileSizeKb = if (file.exists()) file.length() / 1024 else 0
                val dateStr = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(item.timestamp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xE612121A))
                        .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "اطلاعات فایل تصویری",
                        color = Color(0xFF00F5D4),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    val infoRows = listOf(
                        "نام فایل:" to item.name,
                        "اندازه فایل:" to "$fileSizeKb KB",
                        "تاریخ افزودن:" to dateStr,
                        "محل ذخیره:" to "صندوقچه رمزگذاری‌شده"
                    )

                    infoRows.forEach { (label, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = value,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Left
                            )
                            Text(
                                text = label,
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                }
            }

            // Reset Zoom Instruction Badge
            if (scale > 1f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "برای بازنشانی زوم ضربه بزنید • ${String.format("%.1f", scale)}x",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bottom Action Bar with clear Persian text labels inside gorgeous glass card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                        )
                    )
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x1F000000))
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Share action
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onShare() }
                            .padding(8.dp)
                            .testTag("share_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "اشتراک‌گذاری",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "اشتراک‌گذاری",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Restore/Export action
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onExport()
                                onClose()
                            }
                            .padding(8.dp)
                            .testTag("restore_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "بازگردانی به گالری",
                            tint = Color(0xFF00F5D4),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "بازگردانی به گالری",
                            color = Color(0xFF00F5D4),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Delete action
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onDelete()
                                onClose()
                            }
                            .padding(8.dp)
                            .testTag("delete_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حذف",
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "حذف از برنامه",
                            color = Color(0xFFFF5252),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// --- Video Player Dialog (Native VideoView integration with custom Compose controllers) ---
@Composable
fun VideoPlayerDialog(
    item: VaultItem,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    onShare: () -> Unit
) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    var speedIndex by remember { mutableStateOf(1) } // starts at 1.0f
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    var showControls by remember { mutableStateOf(true) }
    var showDetails by remember { mutableStateOf(false) }

    // Pulsing Double-tap feedbacks
    var leftPulsing by remember { mutableStateOf(false) }
    var rightPulsing by remember { mutableStateOf(false) }

    LaunchedEffect(leftPulsing) {
        if (leftPulsing) {
            delay(650)
            leftPulsing = false
        }
    }

    LaunchedEffect(rightPulsing) {
        if (rightPulsing) {
            delay(650)
            rightPulsing = false
        }
    }

    // Periodically update currentPosition and duration when playing
    LaunchedEffect(isPlaying, videoViewRef) {
        if (isPlaying) {
            while (isPlaying && videoViewRef != null) {
                videoViewRef?.let { vv ->
                    currentPosition = vv.currentPosition.toLong()
                    duration = vv.duration.toLong()
                }
                delay(250)
            }
        }
    }

    // Auto-hide controls after 5 seconds of playing
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(5000)
            showControls = false
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040407))
                .clickable { showControls = !showControls },
            contentAlignment = Alignment.Center
        ) {
            // Immersive Video Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                // Android Native VideoView with custom controllers in Compose
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            try {
                                setVideoPath(item.filePath)
                            } catch (e: Exception) {
                                Log.e("VaultScreen", "Failed to set video path", e)
                            }
                            setOnPreparedListener { mp ->
                                mp.isLooping = false
                                duration = mp.duration.toLong()
                                mediaPlayerRef = mp
                                start()
                                isPlaying = true
                            }
                            setOnCompletionListener {
                                isPlaying = false
                                currentPosition = 0
                                seekTo(0)
                            }
                            setOnErrorListener { _, _, _ ->
                                android.widget.Toast.makeText(ctx, "خطا در پخش ویدیو", android.widget.Toast.LENGTH_SHORT).show()
                                true // handled
                            }
                            videoViewRef = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Double Tap Gestures Zones over Video
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left Side: Rewind
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        videoViewRef?.let { vv ->
                                            val newPos = (vv.currentPosition - 10000).coerceAtLeast(0)
                                            vv.seekTo(newPos)
                                            currentPosition = newPos.toLong()
                                            leftPulsing = true
                                        }
                                    },
                                    onTap = {
                                        showControls = !showControls
                                    }
                                )
                            }
                    )
                    // Right Side: Forward
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        videoViewRef?.let { vv ->
                                            val newPos = (vv.currentPosition + 10000).coerceAtMost(vv.duration)
                                            vv.seekTo(newPos)
                                            currentPosition = newPos.toLong()
                                            rightPulsing = true
                                        }
                                    },
                                    onTap = {
                                        showControls = !showControls
                                    }
                                )
                            }
                    )
                }

                // Glowing Double Tap Visual Indicators
                AnimatedVisibility(
                    visible = leftPulsing,
                    enter = fadeIn() + scaleIn(initialScale = 0.8f),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 48.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0x3300F5D4))
                                .border(1.dp, Color(0xFF00F5D4).copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FastRewind, contentDescription = null, tint = Color(0xFF00F5D4), modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("۱۰- ثانیه", color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedVisibility(
                    visible = rightPulsing,
                    enter = fadeIn() + scaleIn(initialScale = 0.8f),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 48.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0x3300F5D4))
                                .border(1.dp, Color(0xFF00F5D4).copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = null, tint = Color(0xFF00F5D4), modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("۱۰+ ثانیه", color = Color(0xFF00F5D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Control Overlays
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    // Top Toolbar overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }

                        Text(
                            text = item.name,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 16.dp),
                            textAlign = TextAlign.Right
                        )

                        // Upgraded Feature: Video Info Panel Toggle
                        IconButton(
                            onClick = { showDetails = !showDetails },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(CircleShape)
                                .background(if (showDetails) Color(0x3300F5D4) else Color.Black.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Details",
                                tint = if (showDetails) Color(0xFF00F5D4) else Color.White
                            )
                        }

                        // Upgraded Feature: Playback Speed Button (Glass pill)
                        Button(
                            onClick = {
                                speedIndex = (speedIndex + 1) % speeds.size
                                val nextSpeed = speeds[speedIndex]
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                    mediaPlayerRef?.let { mp ->
                                        try {
                                            val params = mp.playbackParams
                                            params.speed = nextSpeed
                                            mp.playbackParams = params
                                        } catch (e: Exception) {
                                            Log.e("VideoPlayerDialog", "Failed to set playback speed", e)
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = "${speeds[speedIndex]}x",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Share Button
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                                .testTag("share_video_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                        }

                        // Restore/Export Button
                        IconButton(
                            onClick = {
                                onExport()
                                onClose()
                            },
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                                .testTag("restore_video_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Restore to Gallery", tint = Color(0xFF00F5D4))
                        }

                        IconButton(
                            onClick = {
                                onDelete()
                                onClose()
                             },
                             modifier = Modifier
                                 .clip(CircleShape)
                                 .background(Color.Black.copy(alpha = 0.4f))
                                 .testTag("delete_video_btn")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF4D4D))
                        }
                    }

                    // Video Info Details Drawer (Top aligned)
                    AnimatedVisibility(
                        visible = showDetails,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = 84.dp, start = 16.dp, end = 16.dp)
                    ) {
                        val file = java.io.File(item.filePath)
                        val fileSizeKb = if (file.exists()) file.length() / 1024 / 1024 else 0
                        val dateStr = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault())
                            .format(java.util.Date(item.timestamp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xE612121A))
                                .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "اطلاعات فایل ویدیویی",
                                color = Color(0xFF00F5D4),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            
                            val infoRows = listOf(
                                "نام فایل:" to item.name,
                                "حجم ویدیو:" to "$fileSizeKb MB",
                                "تاریخ افزودن:" to dateStr,
                                "مدت زمان کل:" to formatTime(duration)
                            )

                            infoRows.forEach { (label, value) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = value,
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Left
                                    )
                                    Text(
                                        text = label,
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(start = 12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Middle Play/Pause and Seek Buttons (Rewind / Fast Forward)
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rewind 10s Button
                        IconButton(
                            onClick = {
                                videoViewRef?.let { vv ->
                                    val newPos = (vv.currentPosition - 10000).coerceAtLeast(0)
                                    vv.seekTo(newPos)
                                    currentPosition = newPos.toLong()
                                    leftPulsing = true
                                }
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastRewind,
                                contentDescription = "Rewind 10s",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        // Play / Pause Button with glorious glowing purple outline
                        IconButton(
                            onClick = {
                                videoViewRef?.let { vv ->
                                    if (vv.isPlaying) {
                                        vv.pause()
                                        isPlaying = false
                                    } else {
                                        vv.start()
                                        isPlaying = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(80.dp)
                                .background(Color(0xFF7A52D1), CircleShape)
                                .border(1.dp, Color(0xFF00F5D4).copy(alpha = 0.4f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        // Fast Forward 10s Button
                        IconButton(
                            onClick = {
                                videoViewRef?.let { vv ->
                                    val newPos = (vv.currentPosition + 10000).coerceAtMost(vv.duration)
                                    vv.seekTo(newPos)
                                    currentPosition = newPos.toLong()
                                    rightPulsing = true
                                }
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastForward,
                                contentDescription = "Forward 10s",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    // Bottom Seekbar & Timing controls with beautiful glassmorphism
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                            .padding(bottom = 32.dp, top = 20.dp, start = 20.dp, end = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x2212121A))
                                .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(20.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Elapsed Time
                                Text(
                                    text = formatTime(currentPosition),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium
                                )

                                // Custom Styled Slider
                                Slider(
                                    value = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
                                    onValueChange = { progress ->
                                        videoViewRef?.let { vv ->
                                            val targetMs = (progress * duration).toInt()
                                            vv.seekTo(targetMs)
                                            currentPosition = targetMs.toLong()
                                        }
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF00F5D4),
                                        activeTrackColor = Color(0xFF00F5D4),
                                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 12.dp)
                                )

                                // Total Duration
                                Text(
                                    text = formatTime(duration),
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

// --- Note Editor Dialog ---
@Composable
fun NoteEditorDialog(
    note: SecretNote,
    onClose: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf(note.title) }
    var content by remember { mutableStateOf(note.content) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // High-fidelity Obsidian dark theme canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF040407),
                                Color(0xFF09090F),
                                Color(0xFF020203)
                            )
                        )
                    )
            ) {
                // Glow accents
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x1F7A52D1), Color.Transparent),
                                    radius = size.minDimension * 0.95f
                                ),
                                center = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.2f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x1200F5D4), Color.Transparent),
                                    radius = size.minDimension * 0.85f
                                ),
                                center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.8f)
                            )
                        }
                )
            }
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            Text(
                                text = if (note.id == 0) "یادداشت جدید" else "ویرایش یادداشت",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onClose) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    if (title.isNotBlank() || content.isNotBlank()) {
                                        onSave(title, content)
                                    }
                                },
                                modifier = Modifier.testTag("save_note_btn")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "Save", tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color(0x1F000000),
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White,
                            actionIconContentColor = Color.White
                        )
                    )
                },
                modifier = Modifier.fillMaxSize()
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان", color = Color.White.copy(alpha = 0.5f)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x16000000))
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0x229D4EDD), Color(0x1200F5D4))
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .testTag("note_title_input"),
                        textStyle = TextStyle(color = Color.White, textAlign = TextAlign.Right),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00F5D4),
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("متن یادداشت...", color = Color.White.copy(alpha = 0.5f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x16000000))
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0x229D4EDD), Color(0x1200F5D4))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("note_content_input"),
                        textStyle = TextStyle(color = Color.White, textAlign = TextAlign.Right),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00F5D4),
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }
            }
        }
    }
}

// --- Importing Loader Dialog ---
@Composable
fun ImportingDialog(message: String) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1E152A), // matching secret space color
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x33C084FC)),
            tonalElevation = 8.dp,
            modifier = Modifier.padding(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFC084FC),
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// --- Image Decoder Cache Helpers ---
private val thumbnailCache = object : android.util.LruCache<String, android.graphics.Bitmap>(
    (Runtime.getRuntime().maxMemory() / 8).coerceAtLeast(4 * 1024 * 1024).toInt() // Use 1/8th of available memory or at least 4MB
) {
    override fun sizeOf(key: String, value: android.graphics.Bitmap): Int {
        return value.byteCount
    }
}

private fun decodeSampledBitmap(filePath: String, reqWidth: Int, reqHeight: Int): android.graphics.Bitmap? {
    try {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(filePath, options)
        
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        
        options.inSampleSize = inSampleSize
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeFile(filePath, options)
    } catch (e: Throwable) {
        Log.e("VaultScreen", "Error sub-decoding bitmap", e)
        return null
    }
}

@Composable
fun rememberVaultImage(filePath: String, reqWidth: Int = 300, reqHeight: Int = 300): ImageBitmap? {
    val cacheKey = "$filePath-$reqWidth-$reqHeight"
    var bitmap by remember(cacheKey) { 
        mutableStateOf<ImageBitmap?>(
            try {
                thumbnailCache.get(cacheKey)?.asImageBitmap()
            } catch (t: Throwable) {
                null
            }
        ) 
    }
    if (bitmap == null) {
        LaunchedEffect(cacheKey) {
            withContext(Dispatchers.IO) {
                try {
                    val file = File(filePath)
                    if (file.exists()) {
                        val androidBitmap = decodeSampledBitmap(file.absolutePath, reqWidth, reqHeight)
                        androidBitmap?.let { decoded ->
                            thumbnailCache.put(cacheKey, decoded)
                            val imageBitmap = try {
                                decoded.asImageBitmap()
                            } catch (t: Throwable) {
                                null
                            }
                            if (imageBitmap != null) {
                                withContext(Dispatchers.Main) {
                                    bitmap = imageBitmap
                                }
                            }
                        }
                    }
                } catch (e: Throwable) {
                    Log.e("VaultScreen", "Error decoding bitmap", e)
                }
            }
        }
    }
    return bitmap
}

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
    return String.format(Locale.US, "%.1f %s", bytes / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    viewModel: VaultViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var currentMainPin by remember { mutableStateOf("") }
    var newMainPin by remember { mutableStateOf("") }
    var confirmMainPin by remember { mutableStateOf("") }

    var decoyPin by remember { mutableStateOf("") }
    var confirmDecoyPin by remember { mutableStateOf("") }

    var savedMainPin by remember { mutableStateOf("") }
    var savedDecoyPin by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.getMainPassword { savedMainPin = it ?: "" }
        viewModel.getDecoyPassword { savedDecoyPin = it ?: "" }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x409D4EDD), Color(0x1000F5D4))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            color = Color(0xF209090F),
            tonalElevation = 8.dp
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "بستن", tint = Color.White)
                        }
                        Text(
                            text = "تنظیمات صندوقچه امن",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00F5D4)
                        )
                    }
                }

                // Section 1: Change Main Password
                item {
                    Text(
                        text = "تغییر رمز عبور اصلی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = currentMainPin,
                        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 8) currentMainPin = it },
                        label = { Text("رمز عبور اصلی فعلی", color = Color.White.copy(alpha = 0.6f)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(textAlign = TextAlign.Right, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0x22FFFFFF),
                            focusedContainerColor = Color(0x11FFFFFF),
                            unfocusedContainerColor = Color(0x08FFFFFF)
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = newMainPin,
                        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 8) newMainPin = it },
                        label = { Text("رمز عبور اصلی جدید (۴ تا ۸ رقم)", color = Color.White.copy(alpha = 0.6f)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(textAlign = TextAlign.Right, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0x22FFFFFF),
                            focusedContainerColor = Color(0x11FFFFFF),
                            unfocusedContainerColor = Color(0x08FFFFFF)
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = confirmMainPin,
                        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 8) confirmMainPin = it },
                        label = { Text("تکرار رمز عبور اصلی جدید", color = Color.White.copy(alpha = 0.6f)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(textAlign = TextAlign.Right, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0x22FFFFFF),
                            focusedContainerColor = Color(0x11FFFFFF),
                            unfocusedContainerColor = Color(0x08FFFFFF)
                        )
                    )
                }

                item {
                    Button(
                        onClick = {
                            if (currentMainPin != savedMainPin) {
                                Toast.makeText(context, "رمز عبور فعلی نادرست است", Toast.LENGTH_SHORT).show()
                            } else if (newMainPin.length < 4 || newMainPin.length > 8) {
                                Toast.makeText(context, "رمز عبور اصلی جدید باید ۴ تا ۸ رقم باشد", Toast.LENGTH_SHORT).show()
                            } else if (newMainPin != confirmMainPin) {
                                Toast.makeText(context, "رمز عبور اصلی جدید با تکرار آن مطابقت ندارد", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveNewPassword(newMainPin)
                                savedMainPin = newMainPin
                                currentMainPin = ""
                                newMainPin = ""
                                confirmMainPin = ""
                                Toast.makeText(context, "رمز عبور اصلی با موفقیت تغییر کرد", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7A52D1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ثبت رمز عبور اصلی جدید", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Section 2: Decoy / Guest Mode Password
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "رمز عبور کاذب (حالت مهمان)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                item {
                    Text(
                        text = "یک رمز عبور دوم (متفاوت از اصلی) تعریف کنید. اگر کسی شما را مجبور به باز کردن برنامه کرد، این رمز را وارد کنید تا یک صندوقچه خالی و یادداشت‌های عادی به او نشان داده شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = decoyPin,
                        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 8) decoyPin = it },
                        label = { Text("رمز عبور کاذب جدید (۴ تا ۸ رقم)", color = Color.White.copy(alpha = 0.6f)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(textAlign = TextAlign.Right, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0x22FFFFFF),
                            focusedContainerColor = Color(0x11FFFFFF),
                            unfocusedContainerColor = Color(0x08FFFFFF)
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = confirmDecoyPin,
                        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 8) confirmDecoyPin = it },
                        label = { Text("تکرار رمز عبور کاذب جدید", color = Color.White.copy(alpha = 0.6f)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(textAlign = TextAlign.Right, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0x22FFFFFF),
                            focusedContainerColor = Color(0x11FFFFFF),
                            unfocusedContainerColor = Color(0x08FFFFFF)
                        )
                    )
                }

                item {
                    Button(
                        onClick = {
                            if (decoyPin == savedMainPin) {
                                Toast.makeText(context, "رمز عبور کاذب نمی‌تواند مشابه رمز عبور اصلی باشد", Toast.LENGTH_SHORT).show()
                            } else if (decoyPin.length < 4 || decoyPin.length > 8) {
                                Toast.makeText(context, "رمز عبور کاذب باید ۴ تا ۸ رقم باشد", Toast.LENGTH_SHORT).show()
                            } else if (decoyPin != confirmDecoyPin) {
                                Toast.makeText(context, "رمز عبور کاذب با تکرار آن مطابقت ندارد", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveDecoyPassword(decoyPin)
                                savedDecoyPin = decoyPin
                                decoyPin = ""
                                confirmDecoyPin = ""
                                Toast.makeText(context, "رمز عبور کاذب با موفقیت فعال/تغییر کرد", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A3780)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ثبت رمز عبور کاذب", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Section 3: Biometric Fingerprint Lock
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "قفل با اثر انگشت",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                item {
                    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x0AFFFFFF))
                            .border(1.dp, Color(0x15FFFFFF), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { viewModel.setBiometricEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF00F5D4),
                                checkedTrackColor = Color(0xFF7A52D1)
                            )
                        )
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = "فعالسازی قفل اثر انگشت",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "هنگام خروج و ورود مجدد به برنامه، با اثر انگشت احراز هویت کنید.",
                                color = Color.White.copy(alpha = 0.6f),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Right
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "نسخه برنامه: v1.4.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}

data class BrowserTab(
    val id: String,
    val title: String,
    val url: String,
    val showHomeScreen: Boolean
)

@Composable
fun SecureBrowser(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bookmarks by viewModel.bookmarks.collectAsState()

    // Multi-tab states
    var tabs by remember {
        mutableStateOf(
            listOf(
                BrowserTab(
                    id = "1",
                    title = "صفحه جدید",
                    url = "",
                    showHomeScreen = true
                )
            )
        )
    }
    var activeTabId by remember { mutableStateOf("1") }

    // Settings
    var searchEngine by remember { mutableStateOf("DuckDuckGo") } // DuckDuckGo, Google, Bing
    var isDesktopMode by remember { mutableStateOf(false) }
    var isJavaScriptEnabled by remember { mutableStateOf(true) }

    var showDownloadsDialog by remember { mutableStateOf(false) }
    var showShieldStatsDialog by remember { mutableStateOf(false) }
    val blockedTrackersCount by viewModel.blockedTrackersCount.collectAsState()

    // Active Tab helper
    val activeTab = tabs.find { it.id == activeTabId } ?: tabs.first()

    var inputQuery by remember { mutableStateOf("") }
    var currentUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showHomeScreen by remember { mutableStateOf(true) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    val desktopUserAgent = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    // Synchronize UI states with the active tab when tab changes
    LaunchedEffect(activeTabId) {
        val tab = tabs.find { it.id == activeTabId } ?: tabs.first()
        inputQuery = tab.url
        currentUrl = tab.url
        showHomeScreen = tab.showHomeScreen
        if (!tab.showHomeScreen && tab.url.isNotEmpty()) {
            webViewInstance?.settings?.userAgentString = if (isDesktopMode) desktopUserAgent else null
            webViewInstance?.settings?.javaScriptEnabled = isJavaScriptEnabled
            webViewInstance?.loadUrl(tab.url)
        }
    }

    // Apply Desktop Mode & JS settings dynamically
    LaunchedEffect(isDesktopMode, isJavaScriptEnabled) {
        webViewInstance?.let { webView ->
            webView.settings.userAgentString = if (isDesktopMode) desktopUserAgent else null
            webView.settings.javaScriptEnabled = isJavaScriptEnabled
            if (!showHomeScreen && currentUrl.isNotEmpty()) {
                webView.reload()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // --- BROWSER SUB-HEADER CONTROL PANEL ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF09090F))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Exit Browser Button
                Button(
                    onClick = { viewModel.selectTab(VaultViewModel.VaultTab.PHOTOS) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("خروج از مرورگر", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Security Incognito Indicator Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x1F00F5D4))
                        .border(1.dp, Color(0x3300F5D4), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "مرور کاملاً امن و ناشناس",
                        color = Color(0xFF00F5D4),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFF00F5D4),
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            // --- 1. TABS BAR ---
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(tabs) { tab ->
                val isActive = tab.id == activeTabId
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isActive) Color(0xFF32284F) else Color(0x0FFFFFFF)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isActive) Color(0xFFD0BCFF) else Color(0x15FFFFFF),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { activeTabId = tab.id }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (tab.showHomeScreen) Icons.Default.Home else Icons.Default.Language,
                        contentDescription = null,
                        tint = if (isActive) Color(0xFFD0BCFF) else Color.LightGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (tab.showHomeScreen) "صفحه جدید" else tab.title.take(15) + (if (tab.title.length > 15) "..." else ""),
                        color = if (isActive) Color.White else Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                    )
                    if (tabs.size > 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                val index = tabs.indexOf(tab)
                                val newTabs = tabs.filter { it.id != tab.id }
                                tabs = newTabs
                                if (isActive) {
                                    val nextActiveIndex = if (index >= newTabs.size) newTabs.size - 1 else index
                                    activeTabId = newTabs[nextActiveIndex].id
                                }
                            },
                            modifier = Modifier.size(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "بستن تب",
                                tint = if (isActive) Color(0xFFFF8B8B) else Color.Gray,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
            
            // Add Tab Button
            item {
                IconButton(
                    onClick = {
                        val newId = java.util.UUID.randomUUID().toString()
                        tabs = tabs + BrowserTab(id = newId, title = "صفحه جدید", url = "", showHomeScreen = true)
                        activeTabId = newId
                    },
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF7A52D1))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "تب جدید",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // --- 2. ADDRESS / SEARCH BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputQuery,
                onValueChange = { inputQuery = it },
                placeholder = { Text("جستجو یا آدرس سایت...", color = Color.White.copy(alpha = 0.5f)) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                    .background(Color(0x11FFFFFF), RoundedCornerShape(12.dp)),
                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFD0BCFF),
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                leadingIcon = {
                    // Click search icon to switch search engines
                    IconButton(
                        onClick = {
                            searchEngine = when (searchEngine) {
                                "DuckDuckGo" -> "Google"
                                "Google" -> "Bing"
                                else -> "DuckDuckGo"
                            }
                            Toast.makeText(context, "موتور جستجو: $searchEngine", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "تغییر موتور جستجو",
                            tint = when (searchEngine) {
                                "DuckDuckGo" -> Color(0xFF4CAF50)
                                "Google" -> Color(0xFF4285F4)
                                else -> Color(0xFFFFB74D)
                            }
                        )
                    }
                },
                trailingIcon = {
                    if (inputQuery.isNotEmpty()) {
                        IconButton(onClick = { inputQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Go Button
            Button(
                onClick = {
                    if (inputQuery.isNotBlank()) {
                        var target = inputQuery.trim()
                        if (!target.startsWith("http://") && !target.startsWith("https://")) {
                            if (target.contains(".") && !target.contains(" ")) {
                                target = "https://$target"
                            } else {
                                val queryUrl = when (searchEngine) {
                                    "Google" -> "https://www.google.com/search?q="
                                    "Bing" -> "https://www.bing.com/search?q="
                                    else -> "https://duckduckgo.com/?q="
                                }
                                target = "$queryUrl${java.net.URLEncoder.encode(target, "UTF-8")}"
                            }
                        }
                        
                        // Update active tab URL & State
                        currentUrl = target
                        inputQuery = target
                        showHomeScreen = false
                        tabs = tabs.map {
                            if (it.id == activeTabId) {
                                it.copy(url = target, showHomeScreen = false)
                            } else {
                                it
                            }
                        }
                        webViewInstance?.loadUrl(target)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7A52D1)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Text("برو", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // --- 3. DYNAMIC PROGRESS / SECURE CONTROLS ROW ---
        if (isLoading) {
            androidx.compose.material3.LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .padding(vertical = 1.dp),
                color = Color(0xFFD0BCFF),
                trackColor = Color.Transparent
            )
        } else {
            Spacer(modifier = Modifier.height(3.dp))
        }

        // Custom Quick settings status indicator strip (Shield, AdBlock Stats, Downloads and Desktop Toggle)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // JS Shield
            item {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            isJavaScriptEnabled = !isJavaScriptEnabled
                            Toast.makeText(
                                context,
                                if (isJavaScriptEnabled) "جاوا اسکریپت فعال شد"
                                else "جاوا اسکریپت غیرفعال شد (حداکثر امنیت)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .background(if (isJavaScriptEnabled) Color(0x1F4CAF50) else Color(0x1FFF1744))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isJavaScriptEnabled) Color(0xFF4CAF50) else Color(0xFFFF1744),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isJavaScriptEnabled) "سپر فعال" else "اسکریپت‌ها مسدود",
                        color = if (isJavaScriptEnabled) Color(0xFF81C784) else Color(0xFFFF5252),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // AdBlock Stats Badge
            item {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showShieldStatsDialog = true }
                        .background(Color(0x15FFFFFF))
                        .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFF81C784),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "مسدود شده: $blockedTrackersCount",
                        color = Color(0xFF81C784),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Secure Downloads Dialog Button
            item {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDownloadsDialog = true }
                        .background(Color(0x1F7A52D1))
                        .border(1.dp, Color(0x337A52D1), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = Color(0xFFD0BCFF),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "دانلودها",
                        color = Color(0xFFD0BCFF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Desktop / Mobile Mode Toggle
            item {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            isDesktopMode = !isDesktopMode
                            Toast.makeText(
                                context,
                                if (isDesktopMode) "حالت دسکتاپ فعال شد" else "حالت موبایل فعال شد",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .background(if (isDesktopMode) Color(0x1F00E5FF) else Color(0x1FFFFFFF))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = if (isDesktopMode) Color(0xFF00E5FF) else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isDesktopMode) "حالت دسکتاپ" else "حالت موبایل",
                        color = if (isDesktopMode) Color(0xFF00E5FF) else Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        }

        // --- 4. CENTRAL VIEW AREA ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF040407))
        ) {
            if (showHomeScreen) {
                // Bookmarks & Quick Access
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x05FFFFFF))
                                .border(1.dp, Color(0x10FFFFFF), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x1F00F5D4))
                                    .border(1.dp, Color(0xFF00F5D4), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF00F5D4),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "مرورگر امنیتی صندوقچه (Incognito)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00F5D4),
                                modifier = Modifier.padding(bottom = 6.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                text = "بدون ذخیره کوکی، حافظه پنهان یا تاریخچه مرورگر. تمام فعالیت‌های شما پس از بستن برنامه کاملاً حذف خواهند شد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }

                    // Predefined Premium Quick Access Shortcuts Grid
                    item {
                        Text(
                            text = "میانبرهای دسترسی سریع",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                        )
                        
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val shortcutsRow1 = listOf(
                                Triple("گوگل", "https://www.google.com", Color(0xFF4285F4)),
                                Triple("داک داک گو", "https://duckduckgo.com", Color(0xFFDE5833)),
                                Triple("ویکی‌پدیا", "https://fa.wikipedia.org", Color(0xFF9E9E9E))
                            )
                            val shortcutsRow2 = listOf(
                                Triple("گیت‌هاب", "https://github.com", Color(0xFF24292E)),
                                Triple("یاهو", "https://yahoo.com", Color(0xFF6001D2)),
                                Triple("ورزش سه", "https://www.varzesh3.com", Color(0xFFFFB74D))
                            )

                            // Row 1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                shortcutsRow1.forEach { (name, url, color) ->
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(84.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                currentUrl = url
                                                inputQuery = url
                                                showHomeScreen = false
                                                tabs = tabs.map {
                                                    if (it.id == activeTabId) {
                                                        it.copy(url = url, showHomeScreen = false)
                                                    } else {
                                                        it
                                                    }
                                                }
                                                webViewInstance?.loadUrl(url)
                                            },
                                        colors = CardDefaults.cardColors(containerColor = Color(0x0FFFFFFF)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x12FFFFFF))
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(color.copy(alpha = 0.15f))
                                                    .border(1.dp, color.copy(alpha = 0.3f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = name.take(1),
                                                    color = color,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = name,
                                                color = Color.White.copy(alpha = 0.85f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            // Row 2
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                shortcutsRow2.forEach { (name, url, color) ->
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(84.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                currentUrl = url
                                                inputQuery = url
                                                showHomeScreen = false
                                                tabs = tabs.map {
                                                    if (it.id == activeTabId) {
                                                        it.copy(url = url, showHomeScreen = false)
                                                    } else {
                                                        it
                                                    }
                                                }
                                                webViewInstance?.loadUrl(url)
                                            },
                                        colors = CardDefaults.cardColors(containerColor = Color(0x0FFFFFFF)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x12FFFFFF))
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(color.copy(alpha = 0.15f))
                                                    .border(1.dp, color.copy(alpha = 0.3f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = name.take(1),
                                                    color = color,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = name,
                                                color = Color.White.copy(alpha = 0.85f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "نشانک‌های شما (Bookmarks)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                        )
                    }

                    if (bookmarks.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x05FFFFFF))
                                    .border(1.dp, Color(0x10FFFFFF), RoundedCornerShape(16.dp))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "لیست نشانک‌ها خالی است. برای افزودن نشانک به وب‌سایت‌های فعال، روی ستاره در نوار کنترل پایین ضربه بزنید.",
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(bookmarks) { bookmark ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x0DFFFFFF))
                                    .border(1.dp, Color(0x10FFFFFF), RoundedCornerShape(16.dp))
                                    .clickable {
                                        currentUrl = bookmark.second
                                        inputQuery = bookmark.second
                                        showHomeScreen = false
                                        tabs = tabs.map {
                                            if (it.id == activeTabId) {
                                                it.copy(url = bookmark.second, showHomeScreen = false)
                                            } else {
                                                it
                                            }
                                        }
                                        webViewInstance?.loadUrl(bookmark.second)
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x1F7A52D1))
                                        .border(1.dp, Color(0x337A52D1), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = null,
                                        tint = Color(0xFFD0BCFF),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bookmark.first,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = bookmark.second,
                                        color = Color.White.copy(alpha = 0.5f),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.removeBookmark(bookmark.second) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "حذف",
                                        tint = Color(0xFFFF8B8B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Web Browser Frame
                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                    isLoading = true
                                    url?.let {
                                        currentUrl = it
                                        inputQuery = it
                                    }
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    url?.let {
                                        currentUrl = it
                                        inputQuery = it
                                        // Update active tab state automatically
                                        tabs = tabs.map { tab ->
                                            if (tab.id == activeTabId) {
                                                tab.copy(
                                                    url = it,
                                                    title = view?.title ?: tab.title,
                                                    showHomeScreen = false
                                                )
                                            } else {
                                                tab
                                            }
                                        }
                                    }
                                }

                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: android.webkit.WebResourceRequest?
                                ): android.webkit.WebResourceResponse? {
                                    val urlString = request?.url?.toString() ?: ""
                                    val trackerKeywords = listOf(
                                        "doubleclick.net", "google-analytics.com", "googlesyndication.com",
                                        "googletagservices.com", "googleadservices.com", "adnxs.com",
                                        "adservice.google", "analytics.google", "facebook.net",
                                        "scorecardresearch.com", "quantserve.com", "pubmatic.com",
                                        "rubiconproject.com", "openx.net", "criteo.com", "casalemedia.com",
                                        "outbrain.com", "taboola.com", "hotjar.com", "mixpanel.com",
                                        "amplitude.com", "adskeeper", "click", "banner", "popunder"
                                    )
                                    val isTracker = trackerKeywords.any { urlString.contains(it, ignoreCase = true) }
                                    if (isTracker) {
                                        viewModel.incrementBlockedTrackers()
                                        return android.webkit.WebResourceResponse(
                                            "text/plain",
                                            "UTF-8",
                                            java.io.ByteArrayInputStream(ByteArray(0))
                                        )
                                    }
                                    return super.shouldInterceptRequest(view, request)
                                }
                            }
                            webChromeClient = WebChromeClient()
                            
                            // Secure Vault Download Listener
                            setDownloadListener { url, _, contentDisposition, mimeType, _ ->
                                viewModel.startDownload(url, contentDisposition, mimeType)
                                Toast.makeText(context, "دانلود در فضای مخفی آغاز شد...", Toast.LENGTH_SHORT).show()
                            }

                            settings.apply {
                                javaScriptEnabled = isJavaScriptEnabled
                                domStorageEnabled = true
                                databaseEnabled = false
                                cacheMode = WebSettings.LOAD_NO_CACHE
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                }
                            }
                            clearCache(true)
                            clearHistory()
                            webViewInstance = this
                            loadUrl(currentUrl.ifEmpty { "https://duckduckgo.com" })
                        }
                    },
                    update = { webView ->
                        webViewInstance = webView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // --- 5. BOTTOM NAVIGATION CONTROLS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x1F000000))
                .border(1.dp, Color(0x15FFFFFF), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back Button
            IconButton(
                onClick = { webViewInstance?.let { if (it.canGoBack()) it.goBack() } },
                enabled = webViewInstance?.canGoBack() == true && !showHomeScreen
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = if (webViewInstance?.canGoBack() == true && !showHomeScreen) Color.White else Color.White.copy(alpha = 0.3f)
                )
            }

            // Forward Button
            IconButton(
                onClick = { webViewInstance?.let { if (it.canGoForward()) it.goForward() } },
                enabled = webViewInstance?.canGoForward() == true && !showHomeScreen
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "جلو",
                    modifier = Modifier.graphicsLayer(rotationZ = 180f),
                    tint = if (webViewInstance?.canGoForward() == true && !showHomeScreen) Color.White else Color.White.copy(alpha = 0.3f)
                )
            }

            // Home Button
            IconButton(
                onClick = {
                    showHomeScreen = true
                    currentUrl = ""
                    inputQuery = ""
                    tabs = tabs.map {
                        if (it.id == activeTabId) {
                            it.copy(showHomeScreen = true, url = "")
                        } else {
                            it
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "خانه",
                    tint = if (showHomeScreen) Color(0xFFD0BCFF) else Color.White
                )
            }

            // Refresh Button
            IconButton(
                onClick = { webViewInstance?.reload() },
                enabled = !showHomeScreen
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "به‌روزرسانی",
                    tint = if (!showHomeScreen) Color.White else Color.White.copy(alpha = 0.3f)
                )
            }

            // Save Bookmark Button
            val isBookmarked = bookmarks.any { it.second == currentUrl } && currentUrl.isNotEmpty()
            IconButton(
                onClick = {
                    if (currentUrl.isNotEmpty()) {
                        if (isBookmarked) {
                            viewModel.removeBookmark(currentUrl)
                        } else {
                            val title = webViewInstance?.title ?: "صفحه جدید"
                            viewModel.addBookmark(title, currentUrl)
                        }
                    }
                },
                enabled = currentUrl.isNotEmpty() && !showHomeScreen
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "نشانک کردن",
                    tint = if (isBookmarked) Color(0xFFFFD700) else if (currentUrl.isNotEmpty() && !showHomeScreen) Color.White else Color.White.copy(alpha = 0.3f)
                )
            }

            // Secure History & Cookies Clean button (Ultimate Privacy)
            IconButton(
                onClick = {
                    webViewInstance?.apply {
                        clearCache(true)
                        clearHistory()
                        clearFormData()
                        clearSslPreferences()
                    }
                    val cookieManager = android.webkit.CookieManager.getInstance()
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                        cookieManager.removeAllCookies(null)
                        cookieManager.flush()
                    } else {
                        @Suppress("DEPRECATION")
                        cookieManager.removeAllCookie()
                    }
                    showHomeScreen = true
                    currentUrl = ""
                    inputQuery = ""
                    
                    // Reset all tabs to home screen
                    tabs = listOf(
                        BrowserTab(
                            id = "1",
                            title = "صفحه جدید",
                            url = "",
                            showHomeScreen = true
                        )
                    )
                    activeTabId = "1"
                    
                    Toast.makeText(context, "تمامی کوکی‌ها، تاریخچه، تب‌ها و اطلاعات کش مرورگر به صورت کاملاً امن پاکسازی شدند.", Toast.LENGTH_LONG).show()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "پاکسازی کوکی‌ها و تاریخچه",
                    tint = Color(0xFFFF8B8B)
                )
            }
        }
    }

    if (showDownloadsDialog) {
        SecureDownloadsDialog(
            viewModel = viewModel,
            onDismiss = { showDownloadsDialog = false }
        )
    }

    if (showShieldStatsDialog) {
        ShieldStatsDialog(
            viewModel = viewModel,
            onDismiss = { showShieldStatsDialog = false }
        )
    }
}

@Composable
fun RecentlyDeletedDialog(
    viewModel: VaultViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val deletedItems by viewModel.allDeletedItems.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x409D4EDD), Color(0x1000F5D4))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            color = Color(0xF209090F),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "بستن", tint = Color.White)
                    }
                    Text(
                        text = "حذف شده‌های اخیر",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Explanatory Subtitle
                Text(
                    text = "فایل‌های حذف شده تا ۳۰ روز در این پوشه باقی می‌مانند و سپس به طور خودکار و برای همیشه پاک می‌شوند.",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Right
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (deletedItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = Color(0x44FFFFFF),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "پوشه حذف شده‌های اخیر خالی است",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(deletedItems, key = { it.id }) { item ->
                            val bitmap = rememberVaultImage(item.filePath, reqWidth = 150, reqHeight = 150)
                            val thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000L
                            val elapsed = System.currentTimeMillis() - item.deletedTimestamp
                            val remainingDays = maxOf(0L, (thirtyDaysInMillis - elapsed) / (24 * 60 * 60 * 1000L))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x0AFFFFFF), RoundedCornerShape(12.dp))
                                    .border(0.5.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Actions and Details column on the left (RTL support, so content on left/right is flipped)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = item.name,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$remainingDays روز باقی‌مانده تا حذف دائمی",
                                        color = Color(0xFFFFB74D),
                                        fontSize = 11.sp
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Permanent Delete Action Button
                                        Button(
                                            onClick = {
                                                viewModel.permanentlyDeleteItem(item)
                                                Toast.makeText(context, "فایل برای همیشه پاک شد", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp).testTag("perm_delete_btn_${item.id}")
                                        ) {
                                            Text("حذف دائمی", color = Color.White, fontSize = 10.sp)
                                        }

                                        // Restore to Gallery Button
                                        Button(
                                            onClick = {
                                                viewModel.exportMedia(item) { success, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp).testTag("restore_gallery_btn_${item.id}")
                                        ) {
                                            Text("بازیابی به گالری", color = Color.White, fontSize = 10.sp)
                                        }

                                        // Restore back to Vault (App) Button
                                        Button(
                                            onClick = {
                                                viewModel.restoreDeletedItem(item)
                                                Toast.makeText(context, "فایل به صندوقچه بازگردانده شد", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp).testTag("restore_app_btn_${item.id}")
                                        ) {
                                            Text("بازیابی به برنامه", color = Color.White, fontSize = 10.sp)
                                        }
                                    }
                                }

                                // Thumbnail on the right
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x22FFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap,
                                            contentDescription = item.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (item.fileType == "PHOTO") Icons.Default.Image else Icons.Default.Movie,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecureDownloadsDialog(
    viewModel: VaultViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val downloads by viewModel.downloads.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x40FFFFFF), Color(0x05FFFFFF))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            color = Color(0xF21C1B1F),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "بستن", tint = Color.White)
                    }
                    Text(
                        text = "دانلودهای صندوقچه امن",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Explanatory Subtitle
                Text(
                    text = "فایل‌ها مستقیم به صورت کاملاً رمزگذاری‌شده و پنهان در فضای مخفی صندوقچه دانلود می‌شوند و در گالری معمولی گوشی نمایش داده نخواهند شد.",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Right
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (downloads.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "هیچ فایلی هنوز دانلود نشده است",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(downloads) { download ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color(0x33FFFFFF), Color(0x05FFFFFF))
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                colors = CardDefaults.cardColors(containerColor = Color(0x22000000)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = { viewModel.removeDownloadFromList(download.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "حذف رکورد",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = download.fileName,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Right
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        if (download.status == "در حال دانلود") {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = if (download.progress >= 0) "${download.progress}%" else "در حال دریافت...",
                                                    color = Color(0xFFD0BCFF),
                                                    fontSize = 11.sp
                                                )
                                                androidx.compose.material3.LinearProgressIndicator(
                                                    progress = { if (download.progress >= 0) download.progress / 100f else 0.5f },
                                                    modifier = Modifier.width(80.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                                                    color = Color(0xFFD0BCFF),
                                                    trackColor = Color(0x22FFFFFF)
                                                )
                                            }
                                        } else {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                if (download.status == "کامل شده" && download.vaultItem != null) {
                                                    Row(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable {
                                                                viewModel.exportDownloadedFile(download) { success, msg ->
                                                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                                }
                                                            }
                                                            .background(Color(0xFF2E7D32))
                                                            .border(1.dp, Color(0x6081C784), RoundedCornerShape(8.dp))
                                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Save,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "انتقال به گوشی",
                                                            color = Color.White,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = download.totalSizeStr,
                                                    color = Color.LightGray,
                                                    fontSize = 11.sp
                                                )
                                                Text(
                                                    text = download.status,
                                                    color = if (download.status == "کامل شده") Color(0xFF81C784)
                                                           else if (download.status == "منتقل شد") Color(0xFF4CAF50)
                                                           else Color(0xFFFF8B8B),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (download.status == "کامل شده") Color(0x1F4CAF50)
                                                else if (download.status == "ناموفق") Color(0x1FFF1744)
                                                else Color(0x1F9E9E9E)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (download.fileType) {
                                                "PHOTO" -> Icons.Default.Image
                                                "VIDEO" -> Icons.Default.Movie
                                                else -> Icons.Default.Description
                                            },
                                            contentDescription = null,
                                            tint = if (download.status == "کامل شده") Color(0xFF4CAF50)
                                            else if (download.status == "ناموفق") Color(0xFFFF1744)
                                            else Color.LightGray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShieldStatsDialog(
    viewModel: VaultViewModel,
    onDismiss: () -> Unit
) {
    val blockedCount by viewModel.blockedTrackersCount.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x40FFFFFF), Color(0x05FFFFFF))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            color = Color(0xF21C1B1F),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "بستن", tint = Color.White)
                    }
                    Text(
                        text = "سپر ضد تبلیغ و امنیت سایبری",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Beautiful Canvas for real-time visualization
                Box(
                    modifier = Modifier.size(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color(0x1F81C784),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )
                        drawArc(
                            color = Color(0xFF81C784),
                            startAngle = -90f,
                            sweepAngle = if (blockedCount > 0) Math.min(360f, blockedCount * 12f) else 15f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$blockedCount",
                            color = Color(0xFF81C784),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "عنصر مسدود شده",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "سپر فعال صندوقچه تمام تبلیغات آزاردهنده، کدهای ردیابی شبکه‌های اجتماعی، کلوکی ردیاب‌ها و اسکریپت‌های پنهان را فیلتر و مسدود می‌کند.",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Details of blocked items categories
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val items = listOf(
                        Triple("ردیاب‌های تبلیغاتی (Ad Trackers)", "${(blockedCount * 0.6).toInt()}", Color(0xFF4CAF50)),
                        Triple("کدهای ردگیری رفتاری (Behavioral Scripts)", "${(blockedCount * 0.3).toInt()}", Color(0xFF4285F4)),
                        Triple("پاپ‌آپ‌ها و بنرهای مزاحم (Pop-ups)", "${(blockedCount * 0.1).toInt()}", Color(0xFFFFB74D))
                    )

                    items.forEach { (label, count, color) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x0AFFFFFF))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = count,
                                color = color,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = label,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Clear Stats Button
                Button(
                    onClick = { viewModel.resetBlockedTrackers() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ریست کردن آمار سپر دفاعی", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- Highly Compatible System Picker Fallbacks ---

fun launchSystemPhotoPickerDirect(
    context: android.content.Context,
    contentLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    fallbackLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    try {
        contentLauncher.launch("image/*")
    } catch (e1: Exception) {
        Log.e("VaultScreen", "photoPicker GetContent contract failed, trying Intent fallbacks", e1)
        val intentGetContent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        val intentPick = Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
            type = "image/*"
        }
        val intentOpenDoc = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        try {
            fallbackLauncher.launch(intentGetContent)
        } catch (e2: Exception) {
            try {
                fallbackLauncher.launch(intentPick)
            } catch (e3: Exception) {
                try {
                    fallbackLauncher.launch(intentOpenDoc)
                } catch (e4: Exception) {
                    Log.e("VaultScreen", "All photo picker options failed", e4)
                    android.widget.Toast.makeText(context, "هیچ برنامه‌ای برای انتخاب عکس روی دستگاه یافت نشد", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}

fun launchSystemVideoPickerDirect(
    context: android.content.Context,
    contentLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    fallbackLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    try {
        contentLauncher.launch("video/*")
    } catch (e1: Exception) {
        Log.e("VaultScreen", "videoPicker GetContent contract failed, trying Intent fallbacks", e1)
        val intentGetContent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "video/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        val intentPick = Intent(Intent.ACTION_PICK, android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI).apply {
            type = "video/*"
        }
        val intentOpenDoc = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "video/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        try {
            fallbackLauncher.launch(intentGetContent)
        } catch (e2: Exception) {
            try {
                fallbackLauncher.launch(intentPick)
            } catch (e3: Exception) {
                try {
                    fallbackLauncher.launch(intentOpenDoc)
                } catch (e4: Exception) {
                    Log.e("VaultScreen", "All video picker options failed", e4)
                    android.widget.Toast.makeText(context, "هیچ برنامه‌ای برای انتخاب ویدیو روی دستگاه یافت نشد", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}


