package com.example.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.WelfareCategory
import com.example.domain.GigGuardCopy
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.StatusPill
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EarningsScreen
import com.example.ui.screens.EmergencyScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.GrievanceScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelfareScreen
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GigGuardViewModel
import kotlinx.coroutines.launch

object GigGuardRoutes {
    const val DASHBOARD = "dashboard"
    const val EARNINGS = "earnings"
    const val EXPENSES = "expenses"
    const val ANALYTICS = "analytics"
    const val SAVINGS = "savings"
    const val WELFARE = "welfare"
    const val EMERGENCY = "emergency"
    const val GRIEVANCE = "grievance"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
}

private data class NavItem(
    val route: String,
    val label: (GigGuardCopy) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val allNavItems = listOf(
    NavItem(GigGuardRoutes.DASHBOARD, { it.dashboard }, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavItem(GigGuardRoutes.EARNINGS, { it.earnings }, Icons.Rounded.Payments, Icons.Outlined.Payments),
    NavItem(GigGuardRoutes.EXPENSES, { it.expenses }, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavItem(GigGuardRoutes.ANALYTICS, { it.analytics }, Icons.Rounded.Analytics, Icons.Outlined.Analytics),
    NavItem(GigGuardRoutes.SAVINGS, { it.savings }, Icons.Rounded.Savings, Icons.Outlined.Savings),
    NavItem(GigGuardRoutes.WELFARE, { it.welfare }, Icons.Rounded.VerifiedUser, Icons.Outlined.VerifiedUser),
    NavItem(GigGuardRoutes.EMERGENCY, { it.emergency }, Icons.Rounded.HealthAndSafety, Icons.Outlined.HealthAndSafety),
    NavItem(GigGuardRoutes.GRIEVANCE, { it.grievance }, Icons.Rounded.SupportAgent, Icons.Outlined.SupportAgent),
    NavItem(GigGuardRoutes.PROFILE, { it.profile }, Icons.Rounded.Person, Icons.Outlined.Person),
    NavItem(GigGuardRoutes.SETTINGS, { it.settings }, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

private val bottomBarItems = listOf(
    allNavItems[0], // Dashboard
    allNavItems[1], // Earnings
    allNavItems[2], // Expenses
    allNavItems[4], // Savings
    allNavItems[5]  // Welfare
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GigGuardApp(viewModel: GigGuardViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (!state.isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        )
        return
    }

    if (!state.session.isAuthenticated) {
        AuthScreen(
            onEnterDemoMode = viewModel::enterDemoMode,
            onSignInDemo = viewModel::signInLocalDemo,
            onCreateAccount = viewModel::createLocalAccount
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: GigGuardRoutes.DASHBOARD
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showNotifications by remember { mutableStateOf(false) }
    var showResetDemoDialog by remember { mutableStateOf(false) }

    // One-shot quick-action triggers from Dashboard
    var triggerAddIncome by remember { mutableStateOf(false) }
    var triggerAddExpense by remember { mutableStateOf(false) }
    var triggerNewTicket by remember { mutableStateOf(false) }
    var initialWelfareCat by remember { mutableStateOf<WelfareCategory?>(null) }

    fun navigateTo(route: String) {
        if (route != GigGuardRoutes.WELFARE) {
            initialWelfareCat = null
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val currentTitle = remember(currentRoute, state.copy) {
        allNavItems.firstOrNull { it.route == currentRoute }?.label?.invoke(state.copy)
            ?: state.copy.dashboard
    }

    val initials = state.profile.fullName.trim()
        .split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifBlank { "GG" }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        val isExpanded = maxWidth >= 840.dp

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = DeepNavySurface,
                            titleContentColor = TextPrimary
                        ),
                        navigationIcon = {
                            if (!isExpanded) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_navigation_drawer_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Open navigation menu",
                                        tint = ElectricCyan
                                    )
                                }
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = currentTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = state.copy.tagline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showNotifications = true },
                                modifier = Modifier.testTag("top_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadNotificationCount > 0) {
                                            Badge(containerColor = CoralExpense, contentColor = TextPrimary) {
                                                Text(state.unreadNotificationCount.coerceAtMost(99).toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Notifications",
                                        tint = TextPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElectricCyan.copy(alpha = 0.18f))
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.55f), CircleShape)
                                    .clickable { navigateTo(GigGuardRoutes.PROFILE) }
                                    .testTag("top_profile_avatar_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = DeepNavySurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            bottomBarItems.forEach { item ->
                                val selected = currentRoute == item.route
                                val label = item.label(state.copy)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        indicatorColor = ElectricCyan.copy(alpha = 0.16f),
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = GigGuardRoutes.DASHBOARD,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(GigGuardRoutes.DASHBOARD) {
                        DashboardScreen(
                            state = state,
                            onSelectPeriod = viewModel::setDatePeriod,
                            onResetDemoClick = { showResetDemoDialog = true },
                            onAddIncomeClick = {
                                triggerAddIncome = true
                                navigateTo(GigGuardRoutes.EARNINGS)
                            },
                            onAddExpenseClick = {
                                triggerAddExpense = true
                                navigateTo(GigGuardRoutes.EXPENSES)
                            },
                            onOpenAnalytics = { navigateTo(GigGuardRoutes.ANALYTICS) },
                            onOpenSupportTicket = {
                                triggerNewTicket = true
                                navigateTo(GigGuardRoutes.GRIEVANCE)
                            },
                            onOpenEarnings = { navigateTo(GigGuardRoutes.EARNINGS) },
                            onOpenExpenses = { navigateTo(GigGuardRoutes.EXPENSES) },
                            onOpenSavings = { navigateTo(GigGuardRoutes.SAVINGS) },
                            onOpenWelfare = { navigateTo(GigGuardRoutes.WELFARE) },
                            onOpenGrievance = { navigateTo(GigGuardRoutes.GRIEVANCE) }
                        )
                    }

                    composable(GigGuardRoutes.EARNINGS) {
                        EarningsScreen(
                            state = state,
                            openAddImmediately = triggerAddIncome,
                            onConsumeAddTrigger = { triggerAddIncome = false },
                            onSaveEarning = viewModel::saveEarning,
                            onDeleteEarning = viewModel::deleteEarning
                        )
                    }

                    composable(GigGuardRoutes.EXPENSES) {
                        ExpensesScreen(
                            state = state,
                            openAddImmediately = triggerAddExpense,
                            onConsumeAddTrigger = { triggerAddExpense = false },
                            onSaveExpense = viewModel::saveExpense,
                            onDeleteExpense = viewModel::deleteExpense
                        )
                    }

                    composable(GigGuardRoutes.ANALYTICS) {
                        AnalyticsScreen(state = state)
                    }

                    composable(GigGuardRoutes.SAVINGS) {
                        SavingsScreen(
                            state = state,
                            onSaveGoal = viewModel::saveSavingsGoal,
                            onDeleteGoal = viewModel::deleteSavingsGoal,
                            onAddContribution = viewModel::addSavingsContribution
                        )
                    }

                    composable(GigGuardRoutes.WELFARE) {
                        WelfareScreen(
                            state = state,
                            initialCategory = initialWelfareCat,
                            onToggleBookmark = viewModel::toggleWelfareBookmark
                        )
                    }

                    composable(GigGuardRoutes.EMERGENCY) {
                        EmergencyScreen(
                            state = state,
                            onSaveContact = viewModel::saveEmergencyContact,
                            onDeleteContact = viewModel::deleteEmergencyContact,
                            onOpenAccidentWelfare = {
                                initialWelfareCat = WelfareCategory.ACCIDENT_ASSISTANCE
                                navigateTo(GigGuardRoutes.WELFARE)
                            }
                        )
                    }

                    composable(GigGuardRoutes.GRIEVANCE) {
                        GrievanceScreen(
                            state = state,
                            openNewTicketImmediately = triggerNewTicket,
                            onConsumeNewTicketTrigger = { triggerNewTicket = false },
                            onCreateTicket = viewModel::createGrievanceTicket,
                            onUpdateTicketStatus = viewModel::updateTicketStatus,
                            onDeleteTicket = viewModel::deleteTicket
                        )
                    }

                    composable(GigGuardRoutes.PROFILE) {
                        ProfileScreen(
                            state = state,
                            onSaveProfile = viewModel::updateProfile
                        )
                    }

                    composable(GigGuardRoutes.SETTINGS) {
                        SettingsScreen(
                            state = state,
                            onSelectLanguage = viewModel::setLanguage,
                            onResetDemoData = viewModel::resetDemoData,
                            onStartFresh = viewModel::startFreshWithoutDemo,
                            onSignOut = viewModel::signOut
                        )
                    }
                }
            }
        }

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarNavigationContent(
                    currentRoute = currentRoute,
                    copy = state.copy,
                    isDemoMode = state.session.isDemoMode,
                    onSelectRoute = { navigateTo(it) },
                    onResetDemoClick = { showResetDemoDialog = true },
                    modifier = Modifier
                        .width(264.dp)
                        .fillMaxHeight()
                        .background(DeepNavySurface)
                        .statusBarsPadding()
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(SubtleBorder)
                )
                Box(modifier = Modifier.weight(1f)) {
                    mainScaffold()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = DeepNavySurface,
                        drawerContentColor = TextPrimary,
                        modifier = Modifier.width(288.dp)
                    ) {
                        SidebarNavigationContent(
                            currentRoute = currentRoute,
                            copy = state.copy,
                            isDemoMode = state.session.isDemoMode,
                            onSelectRoute = { route ->
                                scope.launch { drawerState.close() }
                                navigateTo(route)
                            },
                            onResetDemoClick = {
                                scope.launch { drawerState.close() }
                                showResetDemoDialog = true
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            ) {
                mainScaffold()
            }
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = state.notifications,
            onMarkRead = viewModel::markNotificationRead,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onClearAll = viewModel::clearNotifications,
            onDismiss = { showNotifications = false }
        )
    }

    if (showResetDemoDialog) {
        ConfirmActionDialog(
            title = "Reset Demo Data?",
            message = "Restore Arun Kumar's original realistic sample earnings, expenses, savings goals, welfare bookmarks, and simulated grievance tickets?",
            confirmLabel = "RESET DEMO",
            isDestructive = false,
            onConfirm = {
                viewModel.resetDemoData()
                showResetDemoDialog = false
            },
            onDismiss = { showResetDemoDialog = false }
        )
    }
}

@Composable
private fun SidebarNavigationContent(
    currentRoute: String,
    copy: GigGuardCopy,
    isDemoMode: Boolean,
    onSelectRoute: (String) -> Unit,
    onResetDemoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_gigguard_logo),
                contentDescription = "GigGuard Logo",
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("GIGGUARD", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text("SDG 10 · Fintech Shield", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
            }
        }

        if (isDemoMode) {
            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                StatusPill(text = "DEMO MODE ACTIVE", color = AmberWarning)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(6.dp))

        allNavItems.forEach { item ->
            val selected = currentRoute == item.route
            val label = item.label(copy)
            NavigationDrawerItem(
                selected = selected,
                onClick = { onSelectRoute(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = ElectricCyan.copy(alpha = 0.16f),
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("drawer_nav_${item.route}")
            )
        }

        if (isDemoMode) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberWarning.copy(alpha = 0.14f))
                    .border(1.dp, AmberWarning.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onResetDemoClick)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("drawer_reset_demo_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(copy.resetDemo, style = MaterialTheme.typography.labelLarge, color = AmberWarning)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
