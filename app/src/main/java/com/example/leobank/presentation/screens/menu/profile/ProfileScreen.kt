package com.example.leobank.presentation.screens.menu.profile

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.example.leobank.presentation.components.LeoSingleFieldEditScreen
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.presentation.components.LeoPinScreen
import com.example.leobank.presentation.components.ContactsPermissionDialog
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.presentation.components.TopSuccessBanner
import com.example.leobank.util.BiometricHelper
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBackClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val msgSynced = stringResource(R.string.profile_contacts_synced)
    val msgPermRequired = stringResource(R.string.profile_contacts_perm_required)
    val msgBiometricError = stringResource(R.string.biometric_error)
    val biometricPromptTitle = stringResource(R.string.biometric_prompt_title)
    val biometricPromptSubtitle = stringResource(R.string.biometric_prompt_subtitle)
    val profileCancel = stringResource(R.string.profile_cancel)
    val activity = context as? FragmentActivity
    val webClientId = stringResource(R.string.default_web_client_id)

    var showPhotoSheet by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    val photoFile = remember { File(context.cacheDir, "temp_camera_photo.jpg") }
    val photoUri = remember {
        try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            val localUri = copyUriToLocalFile(context, photoUri ?: return@rememberLauncherForActivityResult)
            if (localUri != null) {
                viewModel.onProfileImageSelected(localUri)
            }
        }
    }

    fun launchCamera() {
        if (photoUri == null) {
            Toast.makeText(context, R.string.profile_camera_file_error, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            cameraLauncher.launch(photoUri)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, R.string.profile_camera_app_not_found, Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else Toast.makeText(context, R.string.profile_camera_perm_required, Toast.LENGTH_SHORT).show()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { contentUri ->
            val localUri = copyUriToLocalFile(context, contentUri)
            if (localUri != null) {
                viewModel.onProfileImageSelected(localUri)
            }
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onContactsToggled(true)
            viewModel.syncContacts(context)
            viewModel.showSuccessMessage(msgSynced)
        } else {
            viewModel.onContactsToggled(false)
            viewModel.showErrorMessage(msgPermRequired)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TopSuccessBanner(
            successMessage = uiState.successMessage,
            onDismiss = { viewModel.clearSuccessMessage() },
            modifier = Modifier.align(Alignment.TopCenter).zIndex(10f)
        )

        TopErrorBanner(
            errorMessage = uiState.errorMessage,
            onDismiss = { viewModel.clearErrorMessage() },
            modifier = Modifier.align(Alignment.TopCenter).zIndex(10f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(com.example.leobank.ui.theme.LeoTheme.colors.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = com.example.leobank.ui.theme.LeoTheme.colors.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.profile_title),
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF242426))
                        .clickable(enabled = !uiState.isImageLoading) { showPhotoSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    val photoModel: Any = if (uiState.profileImageUri.isNotEmpty()) uiState.profileImageUri else R.drawable.ic_lion
                    AsyncImage(
                        model = photoModel,
                        placeholder = painterResource(id = R.drawable.ic_lion),
                        error = painterResource(id = R.drawable.ic_lion),
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )

                    if (uiState.isImageLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFFB497E7),
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = !uiState.isImageLoading) { showPhotoSheet = true },
                    color = Color(0xFF2C243B)
                ) {
                    Text(
                        text = stringResource(R.string.profile_edit_btn),
                        color = Color(0xFFB497E7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = com.example.leobank.ui.theme.LeoTheme.colors.divider, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(12.dp))

                ProfileInfoItem(
                    icon = Icons.Default.Person,
                    iconBgColor = Color(0xFF6366F1),
                    label = stringResource(R.string.profile_label_name),
                    value = uiState.userName,
                    onClick = { viewModel.setEditingField("NAME") }
                )

                ProfileInfoItem(
                    icon = Icons.Default.Smartphone,
                    iconBgColor = Color(0xFFEC4899),
                    label = stringResource(R.string.profile_label_phone),
                    value = uiState.userPhone,
                    onClick = { viewModel.setEditingField("PHONE") }
                )

                ProfileInfoItem(
                    icon = Icons.Default.AlternateEmail,
                    iconBgColor = Color(0xFF64748B),
                    label = stringResource(R.string.profile_label_email),
                    value = uiState.userEmail,
                    onClick = { viewModel.setEditingField("EMAIL") }
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = com.example.leobank.ui.theme.LeoTheme.colors.divider, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(12.dp))

                ProfileCustomSwitchItem(
                    iconResId = R.drawable.ic_google,
                    iconBgColor = if (com.example.leobank.ui.theme.LeoTheme.colors.isDark) Color(0xFF242426) else Color(0xFFF2F2F7),
                    label = stringResource(R.string.profile_setting_google),
                    checked = uiState.isGoogleLinked,
                    isLoading = uiState.isGoogleLoading,
                    onCheckedChange = { checked ->
                        if (checked) {
                            viewModel.linkGoogleAccount(context)
                        } else {
                            viewModel.unlinkGoogleAccount(context)
                        }
                    }
                )

                ProfileSwitchItem(
                    icon = Icons.Default.Fingerprint,
                    iconBgColor = Color(0xFF8B5CF6),
                    label = stringResource(R.string.profile_setting_biometric),
                    checked = uiState.isBiometricEnabled,
                    onCheckedChange = { checked ->
                        if (checked) {
                            val isAvail = activity != null && BiometricHelper.isBiometricAvailable(activity)
                            if (!isAvail) {
                                viewModel.showErrorMessage(msgBiometricError)
                                viewModel.onBiometricToggled(false)
                            } else {
                                BiometricHelper.showBiometricPrompt(
                                    activity = activity,
                                    title = biometricPromptTitle,
                                    subtitle = biometricPromptSubtitle,
                                    negativeButtonText = profileCancel,
                                    onSuccess = {
                                        viewModel.onBiometricToggled(true)
                                    },
                                    onError = {
                                        viewModel.onBiometricToggled(false)
                                    }
                                )
                            }
                        } else {
                            viewModel.onBiometricToggled(false)
                        }
                    }
                )

                ProfileSwitchItem(
                    icon = Icons.Default.ContactPhone,
                    iconBgColor = Color(0xFFD97706),
                    label = stringResource(R.string.profile_setting_contacts),
                    checked = uiState.showInContacts,
                    onCheckedChange = { checked ->
                        if (checked) {
                            viewModel.showContactsDialog(true)
                        } else {
                            viewModel.onContactsToggled(false)
                        }
                    }
                )

                ProfileTextSettingItem(
                    icon = Icons.Default.Language,
                    iconBgColor = Color(0xFF10B981),
                    label = stringResource(R.string.profile_setting_language),
                    value = uiState.selectedLanguage,
                    onClick = { viewModel.showLanguageSheet(true) }
                )

                val modeDisplay = when (uiState.selectedThemeMode) {
                    "DARK" -> stringResource(R.string.profile_mode_dark)
                    "LIGHT" -> stringResource(R.string.profile_mode_light)
                    else -> stringResource(R.string.profile_mode_default)
                }

                ProfileTextSettingItem(
                    icon = Icons.Default.WbIncandescent,
                    iconBgColor = Color(0xFFA855F7),
                    label = stringResource(R.string.profile_setting_mode),
                    value = modeDisplay,
                    onClick = { viewModel.showThemeSheet(true) }
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = com.example.leobank.ui.theme.LeoTheme.colors.divider, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showLogoutConfirmation = true
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = Color(0xFF3B1E22)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Logout",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = stringResource(R.string.profile_logout),
                        color = Color(0xFFEF4444),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        if (showPhotoSheet) {
            ModalBottomSheet(
                onDismissRequest = { showPhotoSheet = false },
                containerColor = com.example.leobank.ui.theme.LeoTheme.colors.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSheet = false
                                viewModel.markExternalFlow()
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPermission) launchCamera()
                                else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = com.example.leobank.ui.theme.LeoTheme.colors.accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.profile_photo_camera),
                            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSheet = false
                                viewModel.markExternalFlow()
                                try {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Collections,
                            contentDescription = null,
                            tint = com.example.leobank.ui.theme.LeoTheme.colors.accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.profile_photo_gallery),
                            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        when (uiState.editingField) {
            "NAME" -> {
                LeoSingleFieldEditScreen(
                    title = stringResource(R.string.profile_name_edit_title),
                    subtitle = stringResource(R.string.profile_name_edit_subtitle),
                    initialValue = uiState.userName,
                    placeholder = stringResource(R.string.profile_name_placeholder),
                    buttonText = stringResource(R.string.profile_save),
                    onSave = { newName ->
                        viewModel.saveUserName(newName)
                        Toast.makeText(context, R.string.profile_data_updated, Toast.LENGTH_SHORT).show()
                    },
                    onBack = { viewModel.setEditingField(null) }
                )
            }
            "PHONE" -> {
                LeoSingleFieldEditScreen(
                    title = stringResource(R.string.profile_phone_edit_title),
                    subtitle = stringResource(R.string.profile_phone_edit_subtitle),
                    initialValue = "+994",
                    placeholder = "+994 50 000 00 00",
                    buttonText = stringResource(R.string.profile_next),
                    keyboardType = KeyboardType.Phone,
                    onSave = { newPhone ->
                        viewModel.saveUserPhone(newPhone)
                        Toast.makeText(context, R.string.profile_data_updated, Toast.LENGTH_SHORT).show()
                    },
                    onBack = { viewModel.setEditingField(null) }
                )
            }
            "EMAIL" -> {
                LeoSingleFieldEditScreen(
                    title = stringResource(R.string.profile_email_edit_title),
                    subtitle = null,
                    initialValue = uiState.userEmail,
                    placeholder = stringResource(R.string.profile_label_email),
                    buttonText = stringResource(R.string.profile_save),
                    keyboardType = KeyboardType.Email,
                    onSave = { newEmail ->
                        viewModel.saveUserEmail(newEmail)
                        Toast.makeText(context, R.string.profile_data_updated, Toast.LENGTH_SHORT).show()
                    },
                    onBack = { viewModel.setEditingField(null) }
                )
            }
        }

        if (uiState.showLanguageSheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.showLanguageSheet(false) },
                containerColor = com.example.leobank.ui.theme.LeoTheme.colors.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.support_language_label),
                        color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    val languages = listOf("Azərbaycan dili", "English", "Русский")
                    languages.forEach { lang ->
                        val isSelected = lang == uiState.selectedLanguage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.onLanguageSelected(lang) }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lang,
                                color = if (isSelected) com.example.leobank.ui.theme.LeoTheme.colors.textPrimary else com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = com.example.leobank.ui.theme.LeoTheme.colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showThemeSheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.showThemeSheet(false) },
                containerColor = com.example.leobank.ui.theme.LeoTheme.colors.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.profile_setting_mode),
                        color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    val modeSystemText = stringResource(R.string.profile_mode_system)
                    val modeDarkText = stringResource(R.string.profile_mode_dark)
                    val modeLightText = stringResource(R.string.profile_mode_light)
                    val modeDefaultText = stringResource(R.string.profile_mode_default)

                    val modes = listOf(
                        "SYSTEM" to "$modeDefaultText ($modeSystemText)",
                        "DARK" to modeDarkText,
                        "LIGHT" to modeLightText
                    )

                    modes.forEach { (modeKey, modeTitle) ->
                        val isSelected = modeKey == uiState.selectedThemeMode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.onThemeModeSelected(modeKey) }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = modeTitle,
                                color = if (isSelected) com.example.leobank.ui.theme.LeoTheme.colors.textPrimary else com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = com.example.leobank.ui.theme.LeoTheme.colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showPinPrompt) {
            LeoPinScreen(
                title = stringResource(R.string.pin_unlock_title),
                subtitle = stringResource(R.string.profile_setting_biometric),
                pinCode = uiState.enteredPin,
                userProfileImage = uiState.profileImageUri,
                errorText = uiState.pinError,
                isLoading = uiState.isBiometricLoading,
                onKeyClick = { viewModel.onPinKeyClick(it, activity) },
                onBackClick = { viewModel.dismissPinPrompt() }
            )
        }

        if (showLogoutConfirmation) {
            AlertDialog(
                onDismissRequest = { showLogoutConfirmation = false },
                containerColor = com.example.leobank.ui.theme.LeoTheme.colors.surface,
                title = {
                    Text(
                        text = stringResource(R.string.profile_logout),
                        color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.profile_logout_confirm_msg),
                        color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutConfirmation = false
                            viewModel.logout { onLogoutClick() }
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.profile_logout),
                            color = Color(0xFFEF4444),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showLogoutConfirmation = false }
                    ) {
                        Text(
                            text = stringResource(R.string.profile_cancel),
                            color = com.example.leobank.ui.theme.LeoTheme.colors.accent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            )
        }

        if (uiState.showContactsDialog) {
            ContactsPermissionDialog(
                onAllow = {
                    viewModel.showContactsDialog(false)
                    contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                },
                onDismiss = {
                    viewModel.showContactsDialog(false)
                    viewModel.onContactsToggled(false)
                }
            )
        }
    }
}



private fun copyUriToLocalFile(context: Context, uri: Uri): String? {
    return try {
        context.filesDir.listFiles { f -> f.name.startsWith("profile_photo_") }
            ?.forEach { it.delete() }

        val file = File(context.filesDir, "profile_photo_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output -> input.copyTo(output) }
        } ?: return null
        Uri.fromFile(file).toString()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
private fun ProfileInfoItem(
    icon: ImageVector,
    iconBgColor: Color,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = iconBgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProfileSwitchItem(
    icon: ImageVector,
    iconBgColor: Color,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = iconBgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = label,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            lineHeight = 18.sp
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.scale(0.8f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = com.example.leobank.ui.theme.LeoTheme.colors.toggleActive,
                uncheckedThumbColor = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                uncheckedTrackColor = com.example.leobank.ui.theme.LeoTheme.colors.divider
            )
        )
    }
}

@Composable
private fun ProfileCustomSwitchItem(
    iconResId: Int,
    iconBgColor: Color,
    label: String,
    checked: Boolean,
    isLoading: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = iconBgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = label,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = label,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            lineHeight = 18.sp
        )

        if (isLoading) {
            CircularProgressIndicator(
                color = com.example.leobank.ui.theme.LeoTheme.colors.accent,
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp
            )
        } else {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.scale(0.8f),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = com.example.leobank.ui.theme.LeoTheme.colors.toggleActive,
                    uncheckedThumbColor = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                    uncheckedTrackColor = com.example.leobank.ui.theme.LeoTheme.colors.divider
                )
            )
        }
    }
}

@Composable
private fun ProfileTextSettingItem(
    icon: ImageVector,
    iconBgColor: Color,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = iconBgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
