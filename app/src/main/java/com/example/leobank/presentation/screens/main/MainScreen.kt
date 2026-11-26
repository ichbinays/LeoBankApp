package com.example.leobank.presentation.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.leobank.presentation.navigation.LeoBottomNavigationBar
import com.example.leobank.presentation.navigation.Screens
import com.example.leobank.presentation.navigation.bottomNavItems
import com.example.leobank.presentation.screens.home.HomeScreen
import com.example.leobank.presentation.screens.home.HomeViewModel

@Composable
fun MainScreen(
    onLogout: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    var showSupportSheet by remember { mutableStateOf(false) }

    val homeViewModel: HomeViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull(LocalViewModelStoreOwner.current) {
            "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
        },
        null
    )
    val isCardDetailVisible by homeViewModel.isCardDetailVisible.collectAsState()

    val currentRoute = bottomNavItems.find { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }?.route

    val routeString = currentDestination?.route ?: ""
    val isSubScreen = routeString.contains("SavingsAboutScreen") ||
            routeString.contains("SavingsDetailScreen") ||
            routeString.contains("ProfileScreen") ||
            routeString.contains("TopUpOptionsScreen") ||
            routeString.contains("OtherPaymentsScreen") ||
            routeString.contains("TopUpFromOtherBankScreen") ||
            routeString.contains("TopUpFromCardScreen") ||
            routeString.contains("TopUpAmountScreen") ||
            routeString.contains("TransferMoneyScreen") ||
            routeString.contains("NewCardTransferScreen") ||
            routeString.contains("TransferAmountScreen") ||
            routeString.contains("ContactTransferAmountScreen") ||
            routeString.contains("AccountRequisitesScreen") ||
            currentRoute == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        NavHost(
            navController = navController,
            startDestination = Screens.HomeScreen,
            modifier = Modifier.fillMaxSize()
        ) {
            composable<Screens.HomeScreen> {
                HomeScreen(
                    homeViewModel = homeViewModel,
                    onTopUpClick = { navController.navigate(Screens.TopUpOptionsScreen) },
                    onTransferClick = { navController.navigate(Screens.TransferMoneyScreen) },
                    onOtherPaymentsClick = { navController.navigate(Screens.OtherPaymentsScreen) }
                )
            }
            composable<Screens.TopUpOptionsScreen> {
                com.example.leobank.presentation.screens.topup.TopUpOptionsScreen(
                    onBackClick = { navController.popBackStack() },
                    onOtherBankClick = { navController.navigate(Screens.TopUpFromOtherBankScreen) },
                    onOtherCardClick = { navController.navigate(Screens.TopUpFromCardScreen) },
                    onGooglePayClick = { },
                    onCashClick = { },
                    onRequisitesClick = { navController.navigate(Screens.AccountRequisitesScreen) }
                )
            }
            composable<Screens.OtherPaymentsScreen> {
                com.example.leobank.presentation.screens.payments.OtherPaymentsScreen(
                    onBackClick = { navController.popBackStack() },
                    onCardTransferClick = { navController.navigate(Screens.TransferMoneyScreen) }
                )
            }
            composable<Screens.AccountRequisitesScreen> {
                com.example.leobank.presentation.screens.topup.AccountRequisitesScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable<Screens.TopUpFromOtherBankScreen> {
                val topUpViewModel: com.example.leobank.presentation.screens.topup.TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
                com.example.leobank.presentation.screens.topup.TopUpFromOtherBankScreen(
                    viewModel = topUpViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable<Screens.TopUpFromCardScreen> { backStackEntry ->
                val topUpViewModel: com.example.leobank.presentation.screens.topup.TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(backStackEntry)
                com.example.leobank.presentation.screens.topup.TopUpFromCardScreen(
                    viewModel = topUpViewModel,
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(Screens.TopUpAmountScreen("Başqa kartdan")) }
                )
            }
            composable<Screens.TopUpAmountScreen> { backStackEntry ->
                val amountRoute = backStackEntry.toRoute<Screens.TopUpAmountScreen>()
                val parentEntry = remember(backStackEntry) {
                    try {
                        navController.getBackStackEntry(Screens.TopUpFromCardScreen)
                    } catch (_: Exception) {
                        backStackEntry
                    }
                }
                val topUpViewModel: com.example.leobank.presentation.screens.topup.TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(parentEntry)
                com.example.leobank.presentation.screens.topup.TopUpAmountScreen(
                    viewModel = topUpViewModel,
                    sourceDescription = amountRoute.sourceDescription,
                    onBackClick = { navController.popBackStack() },
                    onSuccess = {
                        homeViewModel.fetchHomeData()
                        navController.popBackStack(Screens.HomeScreen, inclusive = false)
                    }
                )
            }
            composable<Screens.TransferMoneyScreen> {
                val transferViewModel: com.example.leobank.presentation.screens.transfer.TransferViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
                com.example.leobank.presentation.screens.transfer.TransferMoneyScreen(
                    viewModel = transferViewModel,
                    onBackClick = { navController.popBackStack() },
                    onNewCardClick = { navController.navigate(Screens.NewCardTransferScreen) },
                    onContactClick = { name, phone ->
                        navController.navigate(Screens.ContactTransferAmountScreen(name, phone))
                    },
                    onSuccess = {
                        homeViewModel.fetchHomeData()
                        navController.popBackStack(Screens.HomeScreen, inclusive = false)
                    }
                )
            }
            composable<Screens.NewCardTransferScreen> { backStackEntry ->
                val topUpViewModel: com.example.leobank.presentation.screens.topup.TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(backStackEntry)
                com.example.leobank.presentation.screens.transfer.NewCardTransferScreen(
                    viewModel = topUpViewModel,
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(Screens.TransferAmountScreen("Karta köçürmə")) }
                )
            }
            composable<Screens.TransferAmountScreen> { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    try {
                        navController.getBackStackEntry(Screens.NewCardTransferScreen)
                    } catch (_: Exception) {
                        backStackEntry
                    }
                }
                val topUpViewModel: com.example.leobank.presentation.screens.topup.TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(parentEntry)
                val transferViewModel: com.example.leobank.presentation.screens.transfer.TransferViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()

                val recipientNumber = topUpViewModel.uiState.collectAsState().value.otherCardNumber
                LaunchedEffect(recipientNumber) {
                    if (recipientNumber.isNotEmpty()) {
                        transferViewModel.onRecipientCardChanged(recipientNumber)
                    }
                }

                com.example.leobank.presentation.screens.transfer.TransferAmountScreen(
                    viewModel = transferViewModel,
                    onBackClick = { navController.popBackStack() },
                    onSuccess = {
                        homeViewModel.fetchHomeData()
                        navController.popBackStack(Screens.HomeScreen, inclusive = false)
                    }
                )
            }
            composable<Screens.ContactTransferAmountScreen> { backStackEntry ->
                val contactRoute = backStackEntry.toRoute<Screens.ContactTransferAmountScreen>()
                val transferViewModel: com.example.leobank.presentation.screens.transfer.TransferViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()

                LaunchedEffect(contactRoute.contactPhone) {
                    if (contactRoute.contactPhone.isNotEmpty()) {
                        transferViewModel.onRecipientCardChanged(contactRoute.contactPhone)
                    }
                }

                com.example.leobank.presentation.screens.transfer.ContactTransferAmountScreen(
                    contactName = contactRoute.contactName,
                    contactPhone = contactRoute.contactPhone,
                    viewModel = transferViewModel,
                    onBackClick = { navController.popBackStack() },
                    onSuccess = {
                        homeViewModel.fetchHomeData()
                        navController.popBackStack(Screens.HomeScreen, inclusive = false)
                    }
                )
            }
            composable<Screens.SavingsScreen> {
                com.example.leobank.presentation.screens.savings.SavingsScreen(
                    onInfoClick = {
                        navController.navigate(Screens.SavingsAboutScreen)
                    }
                )
            }
            composable<Screens.SavingsAboutScreen> {
                com.example.leobank.presentation.screens.savings.SavingsAboutScreen(
                    onBackClick = { navController.popBackStack() },
                    onTopicClick = { topicId ->
                        navController.navigate(Screens.SavingsDetailScreen(topicId = topicId))
                    }
                )
            }
            composable<Screens.SavingsDetailScreen> { backStackEntry ->
                val detail = backStackEntry.toRoute<Screens.SavingsDetailScreen>()
                com.example.leobank.presentation.screens.savings.SavingsDetailScreen(
                    topicId = detail.topicId,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable<Screens.ProfileScreen> {
                com.example.leobank.presentation.screens.profile.ProfileScreen(
                    onBackClick = { navController.popBackStack() },
                    onLogoutClick = { onLogout() }
                )
            }
            composable<Screens.InvestScreen> {
            }
            composable<Screens.CashbackScreen> {
                com.example.leobank.presentation.screens.edv.EdvScreen(
                    onStartClick = {}
                )
            }
            composable<Screens.MenuScreen> {
                com.example.leobank.presentation.screens.menu.MenuScreen(
                    onSupportClick = {
                        showSupportSheet = true
                    },
                    onItemClick = { itemId ->
                        when (itemId) {
                            "profile" -> navController.navigate(Screens.ProfileScreen)
                            "main_card" -> {
                                navController.navigate(Screens.HomeScreen) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            "savings" -> {
                                navController.navigate(Screens.SavingsScreen) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            "cashback" -> {
                                navController.navigate(Screens.CashbackScreen) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                )
            }
        }

        if (showSupportSheet) {
            com.example.leobank.presentation.components.SupportOverlayScreen(
                onDismiss = { showSupportSheet = false },
                modifier = Modifier.zIndex(10f)
            )
        }

        if (!isCardDetailVisible && !isSubScreen) {
            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                LeoBottomNavigationBar(
                    currentRoute = currentRoute,
                    onItemClick = { item ->
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
