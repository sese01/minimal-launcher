package com.seba.minimallauncher.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seba.minimallauncher.data.DefaultConfig
import com.seba.minimallauncher.util.MathEvaluator
import com.seba.minimallauncher.util.normalizeSearch
import kotlin.math.abs
import com.seba.minimallauncher.model.AppEntry
import com.seba.minimallauncher.model.FolderConfig
import com.seba.minimallauncher.model.LauncherConfig
import com.seba.minimallauncher.ui.components.MonochromeAppIcon
import com.seba.minimallauncher.ui.theme.BorderHairline
import com.seba.minimallauncher.ui.theme.OledBlack
import com.seba.minimallauncher.ui.theme.SurfaceElevated
import com.seba.minimallauncher.ui.theme.SurfaceHighlight
import com.seba.minimallauncher.ui.theme.TextMuted
import com.seba.minimallauncher.ui.theme.TextPrimary
import com.seba.minimallauncher.ui.theme.TextSecondary

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LauncherScreen(
    timeText: String,
    dateText: String,
    apps: Map<String, AppEntry>,
    config: LauncherConfig,
    isSearchOpen: Boolean,
    onSearchOpenChange: (Boolean) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onToggleMonochromeIcons: (Boolean) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleHidden: (String) -> Unit,
    onMoveAppToFolder: (String, String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onMoveFolder: (String, Int) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onResetConfig: () -> Unit,
    wallpaperBitmap: Bitmap?,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onWallpaperDarknessChange: (Float) -> Unit,
    batteryPct: Int,
    displayHz: Int,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    onExpandNotifications: () -> Unit,
    onExpandControlCenter: () -> Unit,
    onToggleAutoLaunch: (Boolean) -> Unit,
    onDockMaxItemsChange: (Int) -> Unit,
    onFolderColumnsChange: (Int) -> Unit,
    onLockScreen: () -> Unit,
    onExportConfig: () -> Unit,
    onImportConfig: () -> Unit,
    onSwipeLeftPackageChange: (String) -> Unit,
    onSwipeRightPackageChange: (String) -> Unit
) {
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var selectedApp by remember { mutableStateOf<AppEntry?>(null) }
    var showMoveFolderDialogFor by remember { mutableStateOf<AppEntry?>(null) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var folderToRename by remember { mutableStateOf<FolderConfig?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var swipePickerTarget by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = true) {
        when {
            isSearchOpen -> onSearchOpenChange(false)
            openFolderId != null -> openFolderId = null
            isSettingsOpen -> isSettingsOpen = false
            else -> Unit // Consume Back on Home so Android never finishes/restarts the launcher
        }
    }

    val hiddenSet = remember(config.hiddenPackages) { config.hiddenPackages.toSet() }
    val dockLimit = config.dockMaxItems.coerceIn(5, 8)
    val mostUsedApps = remember(config.launchCounts, config.favorites, apps, hiddenSet, dockLimit) {
        val pinned = config.favorites
            .filter { it !in hiddenSet && apps.containsKey(it) }
            .mapNotNull { apps[it] }
        val ranked = pinned.toMutableList()
        val seen = ranked.map { it.packageName }.toMutableSet()
        val byUsage = config.launchCounts.entries
            .filter { it.value > 0 && it.key !in hiddenSet && it.key !in seen && apps.containsKey(it.key) }
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { apps[it.key]?.label?.lowercase() })
            .mapNotNull { apps[it.key] }
        for (app in byUsage) {
            if (ranked.size >= dockLimit) break
            ranked.add(app)
            seen.add(app.packageName)
        }
        val fallbacks = listOf(
            "com.instagram.android",
            "com.google.android.youtube",
            "com.spotify.music",
            "com.nequi.MobileApp"
        )
        for (pkg in fallbacks) {
            if (ranked.size >= dockLimit) break
            if (pkg !in hiddenSet && pkg !in seen) {
                apps[pkg]?.let {
                    ranked.add(it)
                    seen.add(pkg)
                }
            }
        }
        ranked.take(dockLimit)
    }
    val folderCols = config.folderColumns.coerceIn(2, 3)
    val folderRows = remember(config.folders, folderCols) { config.folders.chunked(folderCols) }
    val activeFolder = remember(openFolderId, config.folders) {
        config.folders.firstOrNull { it.id == openFolderId }
    }

    var screenWidthPx by remember { mutableStateOf(1080) }
    var lastTouchX by remember { mutableStateOf(0f) }

    val homeSwipeConnection = remember(isSearchOpen, openFolderId) {
        object : NestedScrollConnection {
            var overScrollY = 0f
            var fired = false

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && !isSearchOpen && openFolderId == null && !fired) {
                    if (consumed.y != 0f) {
                        overScrollY = 0f
                    } else {
                        overScrollY += available.y
                        when {
                            overScrollY > 90f -> {
                                fired = true
                                overScrollY = 0f
                                if (lastTouchX >= screenWidthPx * 0.5f) {
                                    onExpandControlCenter()
                                } else {
                                    onExpandNotifications()
                                }
                            }
                            overScrollY < -90f -> {
                                fired = true
                                overScrollY = 0f
                                searchQuery = ""
                                onSearchOpenChange(true)
                            }
                        }
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                overScrollY = 0f
                fired = false
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                overScrollY = 0f
                fired = false
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .onSizeChanged { screenWidthPx = it.width }
            .pointerInput(isSearchOpen, openFolderId, config.swipeLeftPackage, config.swipeRightPackage) {
                var downX = 0f
                var downY = 0f
                var moved = false
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull() ?: continue
                        if (change.pressed) {
                            if (!moved) {
                                downX = change.position.x
                                downY = change.position.y
                                moved = true
                            }
                            lastTouchX = change.position.x
                        } else if (moved) {
                            moved = false
                            if (!isSearchOpen && openFolderId == null && !isSettingsOpen) {
                                val dx = change.position.x - downX
                                val dy = change.position.y - downY
                                if (abs(dx) > 160f && abs(dx) > abs(dy) * 1.6f) {
                                    if (dx < 0 && config.swipeLeftPackage.isNotEmpty()) {
                                        onLaunchApp(config.swipeLeftPackage)
                                    } else if (dx > 0 && config.swipeRightPackage.isNotEmpty()) {
                                        onLaunchApp(config.swipeRightPackage)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            .nestedScroll(homeSwipeConnection)
    ) {
        if (wallpaperBitmap != null) {
            val wallpaperImage = remember(wallpaperBitmap) { wallpaperBitmap.asImageBitmap() }
            Image(
                bitmap = wallpaperImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = remember {
                    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
                },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OledBlack.copy(alpha = config.wallpaperDarkness.coerceIn(0.55f, 0.94f)))
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(38.dp))
                Text(
                    text = timeText,
                    color = TextPrimary,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-1.5).sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = { onOpenClock() },
                            onDoubleClick = { onLockScreen() }
                        )
                        .padding(horizontal = 4.dp)
                )
                Text(
                    text = "$dateText  ·  ${batteryPct}%  ·  ${displayHz} Hz",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenCalendar() }
                        .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 24.dp)
                )
                HorizontalDivider(
                    color = BorderHairline,
                    thickness = 0.75.dp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "CAJONES",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                )
            }

            items(folderRows, key = { row -> "row_${row.joinToString("_") { it.id }}" }) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { folder ->
                        val folderApps = remember(folder.packages, apps, hiddenSet) {
                            folder.packages
                                .filter { it !in hiddenSet }
                                .mapNotNull { apps[it] }
                                .sortedBy { it.label.lowercase() }
                        }
                        FolderDrawerCard(
                            folder = folder,
                            apps = folderApps,
                            showIcons = config.showMonochromeIcons,
                            compact = folderCols == 3,
                            onClick = { openFolderId = folder.id },
                            onLongClick = { folderToRename = folder },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(folderCols - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(156.dp)) }
        }

        // Bottom dock: Most Used Apps (max 8) + Search & Settings
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(OledBlack.copy(alpha = if (wallpaperBitmap != null) 0.72f else 0.94f))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (mostUsedApps.isNotEmpty()) {
                MostUsedDockBar(
                    apps = mostUsedApps,
                    showIcons = config.showMonochromeIcons,
                    onLaunchApp = onLaunchApp,
                    onLongClickApp = { app -> selectedApp = app }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceElevated)
                        .border(0.75.dp, BorderHairline, RoundedCornerShape(24.dp))
                        .clickable {
                            searchQuery = ""
                            onSearchOpenChange(true)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Buscar",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Buscar app (o desliza arriba)",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }

                IconButton(
                    onClick = { isSettingsOpen = true },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SurfaceElevated)
                        .border(0.75.dp, BorderHairline, RoundedCornerShape(22.dp))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Ajustes",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Folder Drawer Overlay (120Hz spring open/close)
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = fadeIn(tween(180)) + scaleIn(
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialScale = 0.90f
            ),
            exit = fadeOut(tween(140)) + scaleOut(
                animationSpec = tween(140),
                targetScale = 0.94f
            )
        ) {
            activeFolder?.let { folder ->
                val folderApps = remember(folder.packages, apps, hiddenSet) {
                    folder.packages
                        .filter { it !in hiddenSet }
                        .mapNotNull { apps[it] }
                        .sortedBy { it.label.lowercase() }
                }
                FolderDrawerOverlay(
                    folder = folder,
                    apps = folderApps,
                    showIcons = config.showMonochromeIcons,
                    onLaunchApp = { pkg ->
                        openFolderId = null
                        onLaunchApp(pkg)
                    },
                    onLongClickApp = { app -> selectedApp = app },
                    onDismiss = { openFolderId = null }
                )
            }
        }

        // Instant Search Overlay (smooth vertical slide + fade)
        AnimatedVisibility(
            visible = isSearchOpen,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = 480f
                ),
                initialOffsetY = { it / 5 }
            ) + fadeIn(tween(160)),
            exit = slideOutVertically(
                animationSpec = tween(140),
                targetOffsetY = { it / 6 }
            ) + fadeOut(tween(120))
        ) {
            SearchOverlay(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                apps = apps.values.sortedBy { it.label.lowercase() },
                hiddenSet = hiddenSet,
                showIcons = config.showMonochromeIcons,
                onLaunchApp = { pkg -> onLaunchApp(pkg) },
                onLongClickApp = { app -> selectedApp = app },
                onClose = { onSearchOpenChange(false) },
                autoLaunchSingleMatch = config.autoLaunchSingleMatch
            )
        }
    }

    // App Actions Bottom Sheet
    selectedApp?.let { app ->
        val isFav = config.favorites.contains(app.packageName)
        val isHidden = hiddenSet.contains(app.packageName)
        ModalBottomSheet(
            onDismissRequest = { selectedApp = null },
            containerColor = SurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    if (config.showMonochromeIcons) {
                        MonochromeAppIcon(app.icon, app.label, size = 28.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(app.label, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Text(app.packageName, color = TextMuted, fontSize = 12.sp)
                    }
                }
                HorizontalDivider(color = BorderHairline)
                SheetAction(if (isFav) "Quitar de barra inferior" else "Fijar en barra inferior") {
                    onToggleFavorite(app.packageName)
                    selectedApp = null
                }
                SheetAction("Mover a carpeta...") {
                    showMoveFolderDialogFor = app
                    selectedApp = null
                }
                SheetAction(if (isHidden) "Mostrar app (quitar de ocultas)" else "Ocultar app") {
                    onToggleHidden(app.packageName)
                    selectedApp = null
                }
                SheetAction("Info de la aplicación") {
                    onOpenAppInfo(app.packageName)
                    selectedApp = null
                }
            }
        }
    }

    // Move to Folder Dialog
    showMoveFolderDialogFor?.let { app ->
        AlertDialog(
            onDismissRequest = { showMoveFolderDialogFor = null },
            containerColor = SurfaceElevated,
            title = { Text("Mover ${app.label}", color = TextPrimary, fontSize = 17.sp) },
            text = {
                Column {
                    config.folders.forEach { folder ->
                        Text(
                            text = folder.name,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onMoveAppToFolder(app.packageName, folder.id)
                                    showMoveFolderDialogFor = null
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoveFolderDialogFor = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    // Settings Sheet
    if (isSettingsOpen) {
        ModalBottomSheet(
            onDismissRequest = { isSettingsOpen = false },
            containerColor = SurfaceElevated
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp)
            ) {
                item {
                    Text(
                        "Ajustes del launcher",
                        color = TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Íconos monocromáticos", color = TextPrimary, fontSize = 16.sp)
                            Text(
                                if (config.showMonochromeIcons) "Estilo Niagara (texto + ícono)" else "Solo texto (estilo Olauncher)",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        Switch(
                            checked = config.showMonochromeIcons,
                            onCheckedChange = onToggleMonochromeIcons
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-abrir en búsqueda", color = TextPrimary, fontSize = 16.sp)
                            Text("Abre la app al quedar 1 solo resultado", color = TextSecondary, fontSize = 13.sp)
                        }
                        Switch(
                            checked = config.autoLaunchSingleMatch,
                            onCheckedChange = onToggleAutoLaunch
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Apps en barra inferior", color = TextSecondary, fontSize = 13.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 6, 8).forEach { count ->
                            val selected = config.dockMaxItems == count
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) TextPrimary else SurfaceHighlight)
                                    .clickable { onDockMaxItemsChange(count) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$count apps", color = if (selected) OledBlack else TextPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                    Text("Columnas de cajones", color = TextSecondary, fontSize = 13.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2, 3).forEach { cols ->
                            val selected = config.folderColumns == cols
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) TextPrimary else SurfaceHighlight)
                                    .clickable { onFolderColumnsChange(cols) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$cols columnas", color = if (selected) OledBlack else TextPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderHairline)
                    Text(
                        "GESTOS LATERALES (HOME)",
                        color = TextMuted,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                    )
                    TextButton(onClick = { swipePickerTarget = "left" }) {
                        val lbl = apps[config.swipeLeftPackage]?.label ?: "Cámara"
                        Text("Deslizar izquierda → $lbl", color = TextPrimary)
                    }
                    TextButton(onClick = { swipePickerTarget = "right" }) {
                        val lbl = apps[config.swipeRightPackage]?.label ?: "WhatsApp"
                        Text("Deslizar derecha → $lbl", color = TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderHairline)
                    Text(
                        "RESPALDO JSON",
                        color = TextMuted,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onExportConfig) { Text("Exportar", color = TextPrimary) }
                        TextButton(onClick = onImportConfig) { Text("Importar", color = TextPrimary) }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderHairline)
                    Text(
                        "FONDO DE PANTALLA",
                        color = TextMuted,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                    )
                    TextButton(onClick = onPickWallpaper) {
                        Text("Elegir fondo (escala de grises oscura)", color = TextPrimary)
                    }
                    if (wallpaperBitmap != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Oscuridad hacia negro OLED", color = TextSecondary, fontSize = 13.sp)
                            Text("${(config.wallpaperDarkness * 100).toInt()}%", color = TextPrimary, fontSize = 13.sp)
                        }
                        Slider(
                            value = config.wallpaperDarkness,
                            onValueChange = onWallpaperDarknessChange,
                            valueRange = 0.55f..0.94f
                        )
                        TextButton(onClick = onClearWallpaper) {
                            Text("Quitar fondo (negro puro OLED)", color = TextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderHairline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "CAJONES",
                            color = TextMuted,
                            fontSize = 11.sp,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { showNewFolderDialog = true }) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nuevo")
                        }
                    }
                }

                items(config.folders, key = { "cfg_${it.id}" }) { folder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = folder.name,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { folderToRename = folder }
                        )
                        IconButton(onClick = { onMoveFolder(folder.id, -1) }) {
                            Icon(Icons.Rounded.ArrowUpward, "Subir", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onMoveFolder(folder.id, 1) }) {
                            Icon(Icons.Rounded.ArrowDownward, "Bajar", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                        if (folder.id != DefaultConfig.FALLBACK_FOLDER_ID) {
                            IconButton(onClick = { onDeleteFolder(folder.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Eliminar", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                if (config.hiddenPackages.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = BorderHairline)
                        Text(
                            "APPS OCULTAS (${config.hiddenPackages.size})",
                            color = TextMuted,
                            fontSize = 11.sp,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                        )
                    }
                    items(config.hiddenPackages, key = { "hid_$it" }) { pkg ->
                        val label = apps[pkg]?.label ?: pkg
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = TextSecondary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onToggleHidden(pkg) }) {
                                Text("Mostrar", color = TextPrimary)
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = BorderHairline)
                    TextButton(
                        onClick = {
                            onResetConfig()
                            isSettingsOpen = false
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Restaurar organización inicial", color = TextSecondary)
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Nuevo cajón", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Nombre del cajón") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreateFolder(name)
                    showNewFolderDialog = false
                }) { Text("Crear", color = TextPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancelar", color = TextSecondary) }
            }
        )
    }

    swipePickerTarget?.let { side ->
        val sortedApps = remember(apps) { apps.values.sortedBy { it.label.normalizeSearch() } }
        AlertDialog(
            onDismissRequest = { swipePickerTarget = null },
            containerColor = SurfaceElevated,
            title = {
                Text(
                    if (side == "left") "App al deslizar izquierda" else "App al deslizar derecha",
                    color = TextPrimary,
                    fontSize = 16.sp
                )
            },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(sortedApps, key = { "sw_${it.packageName}" }) { app ->
                        Text(
                            text = app.label,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (side == "left") onSwipeLeftPackageChange(app.packageName)
                                    else onSwipeRightPackageChange(app.packageName)
                                    swipePickerTarget = null
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { swipePickerTarget = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    folderToRename?.let { folder ->
        var name by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { folderToRename = null },
            containerColor = SurfaceElevated,
            title = { Text("Renombrar cajón", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameFolder(folder.id, name)
                    folderToRename = null
                }) { Text("Guardar", color = TextPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { folderToRename = null }) { Text("Cancelar", color = TextSecondary) }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderDrawerCard(
    folder: FolderConfig,
    apps: List<AppEntry>,
    showIcons: Boolean,
    compact: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
        label = "drawer_card_scale"
    )
    val preview = remember(apps) { apps.take(4) }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(if (compact) 15.dp else 18.dp))
            .background(SurfaceElevated)
            .border(0.75.dp, BorderHairline, RoundedCornerShape(if (compact) 15.dp else 18.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(if (compact) 10.dp else 14.dp)
            .heightIn(min = if (showIcons) (if (compact) 92.dp else 108.dp) else 68.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (showIcons) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        MiniPreviewIcon(preview.getOrNull(0))
                        MiniPreviewIcon(preview.getOrNull(1))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        MiniPreviewIcon(preview.getOrNull(2))
                        MiniPreviewIcon(preview.getOrNull(3))
                    }
                }
                Text(
                    text = "${apps.size}",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        } else {
            Text(
                text = "${apps.size} apps",
                color = TextMuted,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Text(
            text = folder.name,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun MiniPreviewIcon(app: AppEntry?) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(SurfaceHighlight),
        contentAlignment = Alignment.Center
    ) {
        if (app != null) {
            MonochromeAppIcon(drawable = app.icon, contentDescription = app.label, size = 14.dp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderDrawerOverlay(
    folder: FolderConfig,
    apps: List<AppEntry>,
    showIcons: Boolean,
    onLaunchApp: (String) -> Unit,
    onLongClickApp: (AppEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val columns = if (showIcons) 3 else 2
    val rows = remember(apps, columns) { apps.chunked(columns) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack.copy(alpha = 0.86f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount },
                    onDragEnd = {
                        if (totalDrag > 120f) onDismiss()
                    }
                )
            }
            .padding(horizontal = 18.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(SurfaceElevated)
                .border(0.75.dp, BorderHairline, RoundedCornerShape(26.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${apps.size} aplicaciones",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(SurfaceHighlight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar cajón",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(color = BorderHairline, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(14.dp))

            if (apps.isEmpty()) {
                Text(
                    text = "Este cajón está vacío.",
                    color = TextMuted,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { app ->
                                DrawerAppTile(
                                    app = app,
                                    showIcon = showIcons,
                                    onClick = { onLaunchApp(app.packageName) },
                                    onLongClick = { onLongClickApp(app) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppTile(
    app: AppEntry,
    showIcon: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 620f),
        label = "drawer_app_scale"
    )

    if (showIcon) {
        Column(
            modifier = modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceHighlight)
                    .border(0.6.dp, BorderHairline, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                MonochromeAppIcon(drawable = app.icon, contentDescription = app.label, size = 30.dp)
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = app.label,
                color = TextPrimary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp
            )
        }
    } else {
        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceHighlight)
                .border(0.6.dp, BorderHairline, RoundedCornerShape(14.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 12.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = app.label,
                color = TextPrimary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MostUsedDockBar(
    apps: List<AppEntry>,
    showIcons: Boolean,
    onLaunchApp: (String) -> Unit,
    onLongClickApp: (AppEntry) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceElevated)
            .border(0.75.dp, BorderHairline, RoundedCornerShape(22.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(apps, key = { "dock_${it.packageName}" }) { app ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.90f else 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 640f),
                label = "dock_item_scale"
            )
            if (showIcons) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(13.dp))
                        .background(SurfaceHighlight)
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { onLongClickApp(app) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    MonochromeAppIcon(drawable = app.icon, contentDescription = app.label, size = 22.dp)
                }
            } else {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceHighlight)
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { onLongClickApp(app) }
                        )
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = app.label,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    app: AppEntry,
    showIcon: Boolean,
    fontSize: TextUnit,
    badge: String? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 620f),
        label = "app_row_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIcon) {
            MonochromeAppIcon(drawable = app.icon, contentDescription = app.label, size = 22.dp)
            Spacer(modifier = Modifier.width(14.dp))
        }
        Text(
            text = app.label,
            color = TextPrimary,
            fontSize = fontSize,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (badge != null) {
            Text(
                text = badge,
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SheetAction(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        color = TextPrimary,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp)
    )
}

@Composable
private fun SearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    apps: List<AppEntry>,
    hiddenSet: Set<String>,
    showIcons: Boolean,
    onLaunchApp: (String) -> Unit,
    onLongClickApp: (AppEntry) -> Unit,
    onClose: () -> Unit,
    autoLaunchSingleMatch: Boolean
) {
    val focusRequester = remember { FocusRequester() }
    val clipboard = LocalClipboardManager.current
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val mathResult = remember(query) { MathEvaluator.evaluate(query) }

    val filtered = remember(query, apps) {
        val q = query.normalizeSearch()
        if (q.isEmpty()) apps
        else apps.filter {
            it.label.normalizeSearch().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    LaunchedEffect(query, filtered.size, autoLaunchSingleMatch, mathResult) {
        if (mathResult == null && autoLaunchSingleMatch && query.trim().length >= 2 && filtered.size == 1) {
            onLaunchApp(filtered.first().packageName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceHighlight)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Search, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 17.sp),
                cursorBrush = SolidColor(TextPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(
                    onGo = { filtered.firstOrNull()?.let { onLaunchApp(it.packageName) } }
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { inner ->
                    if (query.isEmpty()) Text("Escribe para abrir...", color = TextMuted, fontSize = 17.sp)
                    inner()
                }
            )
            IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Rounded.Close, "Cerrar", tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (mathResult != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceElevated)
                    .border(0.75.dp, BorderHairline, RoundedCornerShape(14.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(mathResult))
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("= $mathResult", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                Text("Toca para copiar", color = TextMuted, fontSize = 12.sp)
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filtered, key = { "srch_${it.packageName}" }) { app ->
                AppRow(
                    app = app,
                    showIcon = showIcons,
                    fontSize = 17.sp,
                    badge = if (app.packageName in hiddenSet) "Oculta" else null,
                    onClick = { onLaunchApp(app.packageName) },
                    onLongClick = { onLongClickApp(app) }
                )
            }
        }
    }
}
