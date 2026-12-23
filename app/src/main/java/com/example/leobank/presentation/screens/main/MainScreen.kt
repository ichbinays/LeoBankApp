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
import com.example.leobank.presentation.screens.home.payments.OtherPaymentsScreen
import com.example.leobank.presentation.screens.home.topup.AccountRequisitesScreen
import com.example.leobank.presentation.screens.home.topup.TopUpAmountScreen
import com.example.leobank.presentation.screens.home.topup.TopUpFromCardScreen
import com.example.leobank.presentation.screens.home.topup.TopUpFromOtherBankScreen
import com.example.leobank.presentation.screens.home.topup.TopUpOptionsScreen
import com.example.leobank.presentation.screens.home.topup.TopUpViewModel
import com.example.leobank.presentation.screens.menu.profile.ProfileScreen
import com.example.leobank.presentation.screens.home.transfer.ContactTransferAmountScreen
import com.example.leobank.presentation.screens.home.transfer.NewCardTransferScreen
import com.example.leobank.presentation.screens.home.transfer.TransferAmountScreen
import com.example.leobank.presentation.screens.home.transfer.TransferMoneyScreen
import com.example.leobank.presentation.screens.home.transfer.TransferViewModel
import java.math.BigDecimal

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
            routeString.contains("CreateTreasureNameScreen") ||
            routeString.contains("CreateTreasureTargetScreen") ||
            routeString.contains("CreateTreasureRulesScreen") ||
            routeString.contains("CreateTreasureFirstTopUpScreen") ||
            routeString.contains("TreasureDetailScreen") ||
            routeString.contains("OpenDepositScreen") ||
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
            .background(com.example.leobank.ui.theme.LeoTheme.colors.background)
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
                    onOtherPaymentsClick = { navController.navigate(Screens.OtherPaymentsScreen) },
                    onSavingsClick = {
                        navController.navigate(Screens.SavingsScreen) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable<Screens.TopUpOptionsScreen> {
                TopUpOptionsScreen(
                    onBackClick = { navController.popBackStack() },
                    onOtherBankClick = { navController.navigate(Screens.TopUpFromOtherBankScreen) },
                    onOtherCardClick = { navController.navigate(Screens.TopUpFromCardScreen) },
                    onGooglePayClick = { },
                    onCashClick = { },
                    onRequisitesClick = { navController.navigate(Screens.AccountRequisitesScreen) }
                )
            }
            composable<Screens.OtherPaymentsScreen> {
                OtherPaymentsScreen(
                    onBackClick = { navController.popBackStack() },
                    onCardTransferClick = { navController.navigate(Screens.TransferMoneyScreen) }
                )
            }
            composable<Screens.AccountRequisitesScreen> {
                AccountRequisitesScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable<Screens.TopUpFromOtherBankScreen> {
                val topUpViewModel: TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
                TopUpFromOtherBankScreen(
                    viewModel = topUpViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable<Screens.TopUpFromCardScreen> { backStackEntry ->
                val topUpViewModel: TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(backStackEntry)
                TopUpFromCardScreen(
                    viewModel = topUpViewModel,
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(Screens.TopUpAmountScreen("")) }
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
                val topUpViewModel: TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(parentEntry)
                TopUpAmountScreen(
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
                val transferViewModel: TransferViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
                TransferMoneyScreen(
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
                val topUpViewModel: TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(backStackEntry)
                NewCardTransferScreen(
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
                val topUpViewModel: TopUpViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(parentEntry)
                val transferViewModel: TransferViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()

                val recipientNumber = topUpViewModel.uiState.collectAsState().value.otherCardNumber
                LaunchedEffect(recipientNumber) {
                    if (recipientNumber.isNotEmpty()) {
                        transferViewModel.onRecipientCardChanged(recipientNumber)
                    }
                }

                TransferAmountScreen(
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
                val transferViewModel: TransferViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()

                LaunchedEffect(contactRoute.contactPhone) {
                    if (contactRoute.contactPhone.isNotEmpty()) {
                        transferViewModel.onRecipientCardChanged(contactRoute.contactPhone)
                    }
                }

                ContactTransferAmountScreen(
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
                    },
                    onOpenDepositClick = {
                        navController.navigate(Screens.OpenDepositScreen)
                    },
                    onCreateTreasureClick = {
                        navController.navigate(Screens.CreateTreasureNameScreen)
                    },
                    onTreasureClick = { treasureId ->
                        navController.navigate(Screens.TreasureDetailScreen(treasureId = treasureId))
                    }
                )
            }
            composable<Screens.OpenDepositScreen> {
                com.example.leobank.presentation.screens.savings.OpenDepositScreen(
                    onBackClick = { navController.popBackStack() },
                    onSupportClick = { showSupportSheet = true }
                )
            }
            composable<Screens.CreateTreasureNameScreen> {
                com.example.leobank.presentation.screens.savings.CreateTreasureNameScreen(
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { name ->
                        navController.navigate(Screens.CreateTreasureTargetScreen(name = name))
                    }
                )
            }
            composable<Screens.CreateTreasureTargetScreen> { backStackEntry ->
                val route = backStackEntry.toRoute<Screens.CreateTreasureTargetScreen>()
                com.example.leobank.presentation.screens.savings.CreateTreasureTargetScreen(
                    treasureName = route.name,
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { targetAmount ->
                        navController.navigate(
                            Screens.CreateTreasureRulesScreen(
                                name = route.name,
                                targetAmount = targetAmount.toPlainString()
                            )
                        )
                    }
                )
            }
            composable<Screens.CreateTreasureRulesScreen> { backStackEntry ->
                val route = backStackEntry.toRoute<Screens.CreateTreasureRulesScreen>()
                com.example.leobank.presentation.screens.savings.CreateTreasureRulesScreen(
                    treasureName = route.name,
                    targetAmount = route.targetAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { balanceRounding, expenseRounding, expensePercentage, regularPayment ->
                        navController.navigate(
                            Screens.CreateTreasureFirstTopUpScreen(
                                name = route.name,
                                targetAmount = route.targetAmount,
                                balanceRounding = balanceRounding.toPlainString(),
                                expenseRounding = expenseRounding.toPlainString(),
                                expensePercentage = expensePercentage,
                                regularPayment = regularPayment.toPlainString()
                            )
                        )
                    }
                )
            }
            composable<Screens.CreateTreasureFirstTopUpScreen> { backStackEntry ->
                val route = backStackEntry.toRoute<Screens.CreateTreasureFirstTopUpScreen>()
                com.example.leobank.presentation.screens.savings.CreateTreasureFirstTopUpScreen(
                    name = route.name,
                    targetAmount = route.targetAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    balanceRounding = route.balanceRounding.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    expenseRounding = route.expenseRounding.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    expensePercentage = route.expensePercentage,
                    regularPayment = route.regularPayment.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    onBackClick = { navController.popBackStack() },
                    onSuccess = { treasure ->
                        navController.navigate(Screens.TreasureDetailScreen(treasureId = treasure.id)) {
                            popUpTo(Screens.SavingsScreen) { inclusive = false }
                        }
                    }
                )
            }
            composable<Screens.TreasureDetailScreen> { backStackEntry ->
                val route = backStackEntry.toRoute<Screens.TreasureDetailScreen>()
                com.example.leobank.presentation.screens.savings.TreasureDetailScreen(
                    treasureId = route.treasureId,
                    onBackClick = { navController.popBackStack() }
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
                ProfileScreen(
                    onBackClick = { navController.popBackStack() },
                    onLogoutClick = { onLogout() }
                )
            }
            composable<Screens.InvestScreen> {
                com.example.leobank.presentation.screens.invest.InvestScreen()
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
