package com.example.leobank.presentation.screens.home.transfer

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.leobank.R
import com.example.leobank.presentation.components.ContactsPermissionDialog
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.presentation.components.TransferSuccessOverlay
import com.example.leobank.presentation.components.shimmerEffect
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkCyanIconBg
import com.example.leobank.ui.theme.DarkInputBoxBg
import com.example.leobank.ui.theme.DarkLabelColor
import com.example.leobank.ui.theme.DarkPanelColor
import com.example.leobank.ui.theme.DarkSheetContainer

@Composable
fun TransferMoneyScreen(
    viewModel: TransferViewModel,
    onBackClick: () -> Unit,
    onNewCardClick: () -> Unit,
    onContactClick: (String, String) -> Unit,
    onSuccess: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted, context)
    }

    LaunchedEffect(Unit) {
        val hasOSPerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.checkAndLoadContacts(context, hasOSPerm)
    }

    val trColors = com.example.leobank.ui.theme.LeoTheme.colors
    val trTopBgModifier = if (trColors.isDark) {
        Modifier.background(trColors.background)
    } else {
        Modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(trColors.transferTopGradient))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(trTopBgModifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = trColors.accent
                    )
                }

                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.CropFree,
                        contentDescription = null,
                        tint = trColors.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.transfer_title),
                color = trColors.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (trColors.isDark) Color(0xFF1C1C1E) else trColors.iconTileBg)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = trColors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = trColors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(trColors.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        decorationBox = { innerTextField ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (uiState.searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.transfer_search_placeholder),
                                        color = trColors.textSecondary,
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(trColors.surface)
                    .padding(top = 20.dp, start = 20.dp, end = 20.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNewCardClick() }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(trColors.actionButton),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = trColors.actionButtonIcon,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = stringResource(R.string.transfer_enter_card_number),
                            color = trColors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = DarkPanelColor, thickness = 0.8.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    if (uiState.isContactsLoading) {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(6) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .shimmerEffect()
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .width(140.dp)
                                                .height(14.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .shimmerEffect()
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(90.dp)
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .shimmerEffect()
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val filteredContacts = remember(uiState.contactsList, uiState.searchQuery) {
                            val baseList = if (uiState.searchQuery.isEmpty()) {
                                uiState.contactsList
                            } else {
                                uiState.contactsList.filter { (name, number) ->
                                    name.contains(uiState.searchQuery, ignoreCase = true) ||
                                            number.contains(uiState.searchQuery)
                                }
                            }
                            baseList.sortedBy { it.first.lowercase() }
                        }

                        val groupedContacts = remember(filteredContacts) {
                            filteredContacts.groupBy { (name, _) ->
                                val firstChar = name.trim().take(1)
                                if (firstChar.isNotEmpty() && firstChar[0].isLetter()) {
                                    firstChar.uppercase()
                                } else {
                                    "#"
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            groupedContacts.forEach { (letter, contacts) ->
                                item(key = "header_$letter") {
                                    Text(
                                        text = letter.uppercase(),
                                        color = DarkLabelColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                    )
                                }

                                items(contacts, key = { it.second + it.first }) { (name, number) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.onRecipientCardChanged(number)
                                                onContactClick(name, number)
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(DarkCyanIconBg.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = name.take(1).uppercase(),
                                                color = DarkCyanIconBg,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column {
                                            Text(
                                                text = name,
                                                color = Color.White,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = number,
                                                color = DarkLabelColor,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "contacts_footer") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp, bottom = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    HorizontalDivider(color = DarkPanelColor, thickness = 0.8.dp)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = stringResource(R.string.transfer_contacts_count_format, filteredContacts.size),
                                        color = DarkLabelColor,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        TopErrorBanner(
            errorMessage = uiState.errorMessage,
            onDismiss = { viewModel.clearError() },
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding()
        )

        if (uiState.showContactsDialog) {
            ContactsPermissionDialog(
                onAllow = {
                    permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                },
                onDismiss = {
                    viewModel.showContactsDialog(false)
                }
            )
        }

        if (uiState.processStep == 1) {
            TransferSuccessOverlay(
                amountText = uiState.amountText,
                recipientCardNumber = uiState.recipientCardNumber,
                userName = uiState.cardHolderName.ifEmpty { "İstifadəçi" },
                senderCardNumber = uiState.cardNumber,
                onFinish = {
                    viewModel.finishTransferFlow {
                        onSuccess()
                    }
                }
            )
        }
    }
}
