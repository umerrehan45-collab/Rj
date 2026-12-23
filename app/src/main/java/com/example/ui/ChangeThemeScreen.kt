package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ThemeColorOption
import com.example.data.ThemeModeOption
import com.example.ui.theme.AppThemeData
import com.example.ui.theme.ThemeManager

@Composable
fun ChangeVyaparThemeScreen(
    appliedColor: ThemeColorOption,
    appliedMode: ThemeModeOption,
    appliedHomeStyle: String,
    wallpaperType: String,
    wallpaperGalleryPath: String,
    onOpenWallpaper: () -> Unit,
    onApplyTheme: (ThemeColorOption, ThemeModeOption, String) -> Unit,
    onDismiss: () -> Unit
) {
    var pendingColor by remember(appliedColor) { mutableStateOf(appliedColor) }
    var pendingMode by remember(appliedMode) { mutableStateOf(appliedMode) }
    var pendingHomeStyle by remember(appliedHomeStyle) { mutableStateOf(appliedHomeStyle) }

    val context = LocalContext.current
    val themeManager = remember { ThemeManager.getInstance(context) }
    var activeAppTheme by remember { mutableStateOf(themeManager.current) }
    var showCustomColorDialog by remember { mutableStateOf(false) }
    var customHexInput by remember { mutableStateOf("#00897B") }

    val galleryThumb = remember(wallpaperType, wallpaperGalleryPath) {
        if (wallpaperType == WALLPAPER_GALLERY && wallpaperGalleryPath.isNotBlank()) {
            decodeSampledBitmap(wallpaperGalleryPath, maxDimension = 360)
        } else {
            null
        }
    }

    val wallpaperName = when {
        wallpaperType == WALLPAPER_GOLDEN_WAVE -> "Golden Wave"
        wallpaperType == WALLPAPER_GALLERY && galleryThumb != null -> "Gallery Photo"
        else -> "Default (None)"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .heightIn(min = 58.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("change_theme_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Change RJ Vyapar Theme",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top: Home Wallpaper Card
                    item(key = "theme_home_wallpaper_card") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenWallpaper)
                                .testTag("theme_screen_home_wallpaper_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    when {
                                        wallpaperType == WALLPAPER_GOLDEN_WAVE -> {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_golden_wave_1797824586898),
                                                contentDescription = "Golden Wave wallpaper",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        wallpaperType == WALLPAPER_GALLERY && galleryThumb != null -> {
                                            Image(
                                                bitmap = galleryThumb.asImageBitmap(),
                                                contentDescription = "Gallery wallpaper",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        else -> {
                                            Icon(
                                                imageVector = Icons.Rounded.Wallpaper,
                                                contentDescription = "Home Wallpaper",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Home Wallpaper",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = wallpaperName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Change Home background",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open Home Wallpaper",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item(key = "theme_section_divider") {
                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                    }

                    // Section header: App Theme
                    item(key = "theme_app_theme_header") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "App Theme",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Existing 3 Home Display Themes kept exact in name, color, and working
                    item(key = "theme_option_sky_ledger") {
                        HomeThemeOptionCard(
                            title = "Sky Blue",
                            subtitle = "To Receive / Pay",
                            isSelected = pendingHomeStyle == "SKY_LEDGER",
                            isApplied = appliedHomeStyle == "SKY_LEDGER",
                            testTag = "home_display_sky_ledger",
                            onClick = { pendingHomeStyle = "SKY_LEDGER" },
                            preview = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFFBBE0FF), Color(0xFFD5ECFF))
                                            )
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp),
                                        verticalArrangement = Arrangement.Bottom,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(14.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.White.copy(alpha = 0.92f))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(14.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.White.copy(alpha = 0.92f))
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }

                    item(key = "theme_option_classic") {
                        HomeThemeOptionCard(
                            title = "Classic White",
                            subtitle = "Parties / Tx / Items",
                            isSelected = pendingHomeStyle == "CLASSIC",
                            isApplied = appliedHomeStyle == "CLASSIC",
                            testTag = "home_display_classic",
                            onClick = { pendingHomeStyle = "CLASSIC" },
                            preview = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFF1F3F6))
                                        .padding(6.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(12.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.White)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(10.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFFDECEF))
                                                    .border(0.8.dp, Color(0xFFD92D46), RoundedCornerShape(4.dp))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(10.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.White)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(14.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.White)
                                        )
                                    }
                                }
                            }
                        )
                    }

                    item(key = "theme_option_dashboard") {
                        HomeThemeOptionCard(
                            title = "Dashboard",
                            subtitle = "Business Dashboard",
                            isSelected = pendingHomeStyle == "DASHBOARD",
                            isApplied = appliedHomeStyle == "DASHBOARD",
                            testTag = "home_display_dashboard",
                            onClick = { pendingHomeStyle = "DASHBOARD" },
                            preview = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFFE8EEFF), Color(0xFFF7F8FC))
                                            )
                                        )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Dashboard,
                                        contentDescription = null,
                                        tint = Color(0xFF3949AB),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        )
                    }

                    // CODE NO. 2 - THEME SYSTEM
                    item(key = "code_no_2_theme_system") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth().testTag("code_no_2_theme_system_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Palette,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Themes (Code No. 2)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (activeAppTheme != null) {
                                        TextButton(
                                            onClick = {
                                                themeManager.resetToDefault()
                                                activeAppTheme = null
                                            }
                                        ) {
                                            Text("Reset Default", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }

                                Text(
                                    text = "Blue, Green, Black Gold, Maroon, Purple & Custom Color",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Preset Themes Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    AppThemeData.themes.forEach { theme ->
                                        val isSelected = activeAppTheme?.name == theme.name
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    activeAppTheme = theme
                                                    themeManager.setTheme(theme)
                                                }
                                                .padding(horizontal = 2.dp, vertical = 6.dp)
                                                .testTag("app_theme_${theme.name.lowercase().replace(" ", "_")}")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(theme.background)
                                                    .border(
                                                        width = if (isSelected) 3.dp else 1.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFCFD8DC),
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(theme.primary)
                                                ) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = "Selected",
                                                            tint = if (theme.primary == Color.Black) Color(0xFFFFD700) else Color.White,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = theme.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 11.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                                // Apni marzi ka color (Custom Color)
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Apni marzi ka color",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        TextButton(onClick = { showCustomColorDialog = true }) {
                                            Text("Pick Color")
                                        }
                                    }

                                    // Quick custom color swatches
                                    val customPalette = listOf(
                                        Color(0xFFE64A19),
                                        Color(0xFF00897B),
                                        Color(0xFFFF5722),
                                        Color(0xFFC2185B),
                                        Color(0xFF303F9F),
                                        Color(0xFF0097A7),
                                        Color(0xFFFFA000),
                                        Color(0xFF6A1B9A),
                                        Color(0xFF4E342E)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        customPalette.forEach { c ->
                                            val isCustomSelected = activeAppTheme?.name == "Custom" && activeAppTheme?.primary == c
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(c)
                                                    .clickable {
                                                        themeManager.setCustomColor(c)
                                                        activeAppTheme = themeManager.current
                                                    }
                                                    .then(
                                                        if (isCustomSelected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                                        else Modifier
                                                    )
                                            ) {
                                                if (isCustomSelected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Selected",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Existing Accent Color options preserved untouched
                    item(key = "theme_accent_colors") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Color & Mode",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ThemeColorOption.entries.forEach { option ->
                                        val selected = pendingColor == option
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    pendingColor = option
                                                    themeManager.resetToDefault()
                                                    activeAppTheme = null
                                                }
                                                .padding(6.dp)
                                                .testTag("theme_color_${option.name.lowercase()}")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(option.hexPreview))
                                                    .then(
                                                        if (selected) {
                                                            Modifier.border(
                                                                3.dp,
                                                                MaterialTheme.colorScheme.onSurface,
                                                                CircleShape
                                                            )
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Selected",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = if (option == ThemeColorOption.VYAPAR_RED) "Standard" else option.label.split(" ").first(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ThemeModeOption.entries.forEach { mode ->
                                        FilterChip(
                                            selected = pendingMode == mode,
                                            onClick = { pendingMode = mode },
                                            leadingIcon = if (pendingMode == mode) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                            label = { Text(mode.label) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Apply Theme Button
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = { onApplyTheme(pendingColor, pendingMode, pendingHomeStyle) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("apply_theme_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Apply Theme", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (showCustomColorDialog) {
            CustomColorPickerDialog(
                initialHex = customHexInput,
                onDismiss = { showCustomColorDialog = false },
                onApplyColor = { color, hexUsed ->
                    themeManager.setCustomColor(color)
                    activeAppTheme = themeManager.current
                    customHexInput = hexUsed
                    showCustomColorDialog = false
                }
            )
        }
    }
}

@Composable
fun CustomColorPickerDialog(
    initialHex: String = "#00897B",
    onDismiss: () -> Unit,
    onApplyColor: (Color, String) -> Unit
) {
    var hexText by remember { mutableStateOf(initialHex) }
    var selectedSwatch by remember { mutableStateOf<Color?>(null) }
    val dialogSwatches = listOf(
        Color(0xFFE64A19), Color(0xFF00897B), Color(0xFFFF5722),
        Color(0xFFC2185B), Color(0xFF303F9F), Color(0xFF0097A7),
        Color(0xFFFFA000), Color(0xFF6A1B9A), Color(0xFF4E342E),
        Color(0xFF2E7D32), Color(0xFFD81B60), Color(0xFF1E88E5)
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apni marzi ka color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Color swatch chunein ya Hex code likhein:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dialogSwatches.take(6).forEach { c ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable {
                                    selectedSwatch = c
                                    hexText = "#%02X%02X%02X".format(
                                        (c.red * 255).toInt(),
                                        (c.green * 255).toInt(),
                                        (c.blue * 255).toInt()
                                    )
                                }
                                .then(if (selectedSwatch == c) Modifier.border(2.5.dp, Color.Black, CircleShape) else Modifier)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dialogSwatches.drop(6).forEach { c ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable {
                                    selectedSwatch = c
                                    hexText = "#%02X%02X%02X".format(
                                        (c.red * 255).toInt(),
                                        (c.green * 255).toInt(),
                                        (c.blue * 255).toInt()
                                    )
                                }
                                .then(if (selectedSwatch == c) Modifier.border(2.5.dp, Color.Black, CircleShape) else Modifier)
                        )
                    }
                }
                OutlinedTextField(
                    value = hexText,
                    onValueChange = { hexText = it },
                    label = { Text("Hex Color Code (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_color_hex_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = parseCustomHexColor(hexText) ?: selectedSwatch
                    if (parsed != null) {
                        onApplyColor(parsed, hexText)
                    }
                },
                modifier = Modifier.testTag("apply_custom_color_button")
            ) { Text("Apply Color") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun parseCustomHexColor(input: String): Color? {
    val clean = input.trim().removePrefix("#")
    return try {
        when (clean.length) {
            6 -> Color(java.lang.Long.parseLong("FF$clean", 16))
            8 -> Color(java.lang.Long.parseLong(clean, 16))
            else -> null
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun HomeThemeOptionCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    isApplied: Boolean,
    testTag: String,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            ) {
                preview()
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isApplied) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Applied",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isSelected) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Surface(
                    color = Color.Transparent,
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.size(28.dp)
                ) {}
            }
        }
    }
}
