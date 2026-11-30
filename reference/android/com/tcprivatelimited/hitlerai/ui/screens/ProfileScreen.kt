package com.tcprivatelimited.hitlerai.ui.screens

import android.graphics.BitmapFactory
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcprivatelimited.hitlerai.ui.theme.LocalWorkspacePreset
import com.tcprivatelimited.hitlerai.ui.theme.LogoCoral
import com.tcprivatelimited.hitlerai.ui.theme.LogoViolet
import com.tcprivatelimited.hitlerai.ui.theme.WorkspaceBackgroundPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

private val ProfilePhotoCache = ConcurrentHashMap<String, ImageBitmap>()
private val ProfileDangerCoral = Color(0xFFE06C65)

private val AgeOptions = listOf(
    "18 or older",
    "13–17",
    "Prefer not to say"
)

/**
 * Reusable circular user avatar that renders the user's saved profile photo asynchronously off
 * the main thread, falling back cleanly to the signature brand gradient with initials.
 */
@Composable
fun UserProfileAvatar(
    userName: String,
    photoPath: String?,
    size: Dp,
    initialsFontSize: TextUnit = 15.sp,
    modifier: Modifier = Modifier
) {
    val cacheKey = remember(photoPath) {
        if (photoPath.isNullOrBlank()) null
        else {
            val f = File(photoPath)
            if (f.exists() && f.length() > 0L) "${f.absolutePath}:${f.lastModified()}" else null
        }
    }

    val decodedBitmap by produceState<ImageBitmap?>(
        initialValue = cacheKey?.let { ProfilePhotoCache[it] },
        key1 = cacheKey
    ) {
        if (cacheKey == null || photoPath.isNullOrBlank()) {
            value = null
            return@produceState
        }
        ProfilePhotoCache[cacheKey]?.let {
            value = it
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            try {
                val bmp = BitmapFactory.decodeFile(photoPath)
                bmp?.asImageBitmap()?.also { img ->
                    if (ProfilePhotoCache.size > 6) ProfilePhotoCache.clear()
                    ProfilePhotoCache[cacheKey] = img
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(LogoViolet, LogoCoral))),
        contentAlignment = Alignment.Center
    ) {
        val img = decodedBitmap
        if (img != null) {
            Image(
                bitmap = img,
                contentDescription = "Profile photo for $userName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = userName.trim().take(2).uppercase().ifBlank { "HA" },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = initialsFontSize
                ),
                color = Color.White
            )
        }
    }
}

/**
 * Full-screen Profile page matching the user's reference screenshot:
 * - Top-left circular back button
 * - Centered circular avatar with bottom-right edit pencil badge opening Profile Photo Options
 * - Centered bold display name (tappable to edit)
 * - Grouped dark rounded info card: Email, Phone number, Age
 * - Customize workspace appearance row inside Profile
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    userPhoneNumber: String,
    userAgeLabel: String,
    profilePhotoPath: String?,
    selectedPreset: WorkspaceBackgroundPreset,
    onNavigateBack: () -> Unit,
    onPickPhotoFromGallery: () -> Unit,
    onTakePhotoWithCamera: () -> Unit,
    onRemoveProfilePhoto: () -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateEmailHint: (String) -> Unit,
    onUpdatePhoneNumber: (String) -> Unit,
    onUpdateAgeLabel: (String) -> Unit,
    onOpenCustomize: () -> Unit
) {
    val preset = LocalWorkspacePreset.current
    val cardBg = preset.surfaceColor.copy(alpha = 0.92f)
    val cardBorder = preset.borderColor.copy(alpha = 0.72f)
    val dividerColor = preset.borderColor.copy(alpha = 0.50f)

    var showPhotoOptionsSheet by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showEditEmailDialog by remember { mutableStateOf(false) }
    var showEditPhoneDialog by remember { mutableStateOf(false) }
    var showEditAgeDialog by remember { mutableStateOf(false) }

    val hasCustomPhoto = !profilePhotoPath.isNullOrBlank() && File(profilePhotoPath).exists()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Top bar with circular dark back button on the left (matches reference)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("profile_back_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(preset.pillContainerColor.copy(alpha = 0.92f))
                            .border(1.dp, preset.borderColor.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to Settings",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Centered circular Profile Photo with bottom-right edit pencil badge + display name
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .semantics { contentDescription = "Change profile photo" }
                                .clickable(role = Role.Button) { showPhotoOptionsSheet = true }
                                .testTag("profile_avatar_edit_trigger"),
                            contentAlignment = Alignment.Center
                        ) {
                            UserProfileAvatar(
                                userName = userName,
                                photoPath = profilePhotoPath,
                                size = 104.dp,
                                initialsFontSize = 32.sp,
                                modifier = Modifier.border(
                                    width = 1.5.dp,
                                    color = preset.borderColor.copy(alpha = 0.75f),
                                    shape = CircleShape
                                )
                            )

                            // Circular edit pencil badge overlaid at bottom-right (matches reference)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF14151A))
                                    .border(
                                        width = 2.dp,
                                        color = preset.baseColor,
                                        shape = CircleShape
                                    )
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF23252D))
                                    .border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = CircleShape
                                    )
                                    .testTag("profile_photo_pencil_badge"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit profile photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showEditNameDialog = true }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .testTag("profile_display_name_button")
                        ) {
                            Text(
                                text = userName,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 23.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Main grouped dark rounded details card: Email, Phone number, Age (matches reference)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cardBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ProfileDetailRow(
                                icon = Icons.Outlined.AccountCircle,
                                label = "Email",
                                value = userEmail.ifBlank { "Add email" },
                                onClick = { showEditEmailDialog = true },
                                tag = "profile_row_email"
                            )
                            HorizontalDivider(color = dividerColor, thickness = 0.8.dp)
                            ProfileDetailRow(
                                icon = Icons.Outlined.Phone,
                                label = "Phone number",
                                value = userPhoneNumber.ifBlank { "Add phone" },
                                onClick = { showEditPhoneDialog = true },
                                tag = "profile_row_phone"
                            )
                            HorizontalDivider(color = dividerColor, thickness = 0.8.dp)
                            ProfileDetailRow(
                                icon = Icons.Outlined.PersonOutline,
                                label = "Age",
                                value = userAgeLabel.ifBlank { "18 or older" },
                                onClick = { showEditAgeDialog = true },
                                tag = "profile_row_age"
                            )
                        }
                    }
                }

                // Customize row inside Profile (preserves user's requirement to keep Customize in Profile)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cardBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenCustomize)
                            .testTag("profile_customize_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = LogoViolet,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Customize",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = selectedPreset.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Profile Photo Options Bottom Sheet (Gallery via zero-permission Photo Picker, Camera, Remove)
    if (showPhotoOptionsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPhotoOptionsSheet = false },
            sheetState = sheetState,
            containerColor = preset.elevatedSurfaceColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Profile photo",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PhotoOptionActionRow(
                            icon = Icons.Outlined.PhotoLibrary,
                            title = "Choose from gallery",
                            subtitle = "Select a photo from your device",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = {
                                showPhotoOptionsSheet = false
                                onPickPhotoFromGallery()
                            },
                            tag = "profile_photo_option_gallery"
                        )
                        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)
                        PhotoOptionActionRow(
                            icon = Icons.Outlined.CameraAlt,
                            title = "Take a photo",
                            subtitle = "Capture a new profile picture",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = {
                                showPhotoOptionsSheet = false
                                onTakePhotoWithCamera()
                            },
                            tag = "profile_photo_option_camera"
                        )
                        if (hasCustomPhoto) {
                            HorizontalDivider(color = dividerColor, thickness = 0.8.dp)
                            PhotoOptionActionRow(
                                icon = Icons.Outlined.DeleteOutline,
                                title = "Remove current photo",
                                subtitle = "Switch back to initials badge",
                                tint = ProfileDangerCoral,
                                onClick = {
                                    showPhotoOptionsSheet = false
                                    onRemoveProfilePhoto()
                                },
                                tag = "profile_photo_option_remove"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showEditNameDialog) {
        var draft by remember(userName) { mutableStateOf(userName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = preset.elevatedSurfaceColor,
            title = { Text("Edit display name") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Display name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_display_name_input")
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateDisplayName(draft)
                        showEditNameDialog = false
                    },
                    modifier = Modifier.testTag("profile_save_button")
                ) { Text("Save") }
            }
        )
    }

    if (showEditEmailDialog) {
        var draft by remember(userEmail) { mutableStateOf(userEmail) }
        AlertDialog(
            onDismissRequest = { showEditEmailDialog = false },
            containerColor = preset.elevatedSurfaceColor,
            title = { Text("Email") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Email address") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_email_input")
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditEmailDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateEmailHint(draft)
                        showEditEmailDialog = false
                    },
                    modifier = Modifier.testTag("profile_email_save_button")
                ) { Text("Save") }
            }
        )
    }

    if (showEditPhoneDialog) {
        var draft by remember(userPhoneNumber) { mutableStateOf(userPhoneNumber) }
        AlertDialog(
            onDismissRequest = { showEditPhoneDialog = false },
            containerColor = preset.elevatedSurfaceColor,
            title = { Text("Phone number") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Phone number") },
                    placeholder = { Text("+919876543210") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_phone_input")
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditPhoneDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePhoneNumber(draft)
                        showEditPhoneDialog = false
                    },
                    modifier = Modifier.testTag("profile_phone_save_button")
                ) { Text("Save") }
            }
        )
    }

    if (showEditAgeDialog) {
        var selected by remember(userAgeLabel) { mutableStateOf(userAgeLabel) }
        AlertDialog(
            onDismissRequest = { showEditAgeDialog = false },
            containerColor = preset.elevatedSurfaceColor,
            title = { Text("Age") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AgeOptions.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selected = option }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = selected == option,
                                onClick = { selected = option }
                            )
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAgeDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateAgeLabel(selected)
                        showEditAgeDialog = false
                    },
                    modifier = Modifier.testTag("profile_age_save_button")
                ) { Text("Save") }
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 17.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PhotoOptionActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = tint
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
