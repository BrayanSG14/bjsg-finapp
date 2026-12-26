package com.sowel.misfinanzas.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.domain.HealthAction
import com.sowel.misfinanzas.ui.components.LocalFormSpaceName
import com.sowel.misfinanzas.ui.components.glass.GlassBottomEdge
import com.sowel.misfinanzas.ui.components.glass.GlassDefaults
import com.sowel.misfinanzas.ui.components.glass.GlassNavBar
import com.sowel.misfinanzas.ui.components.glass.GlassNavItem
import com.sowel.misfinanzas.ui.components.glass.GlassTopEdge
import com.sowel.misfinanzas.ui.components.glass.LocalUndoHost
import com.sowel.misfinanzas.ui.components.glass.ProvideGlassChromeInsets
import com.sowel.misfinanzas.ui.components.glass.UndoNotice
import com.sowel.misfinanzas.ui.components.glass.rememberUndoHost
import com.sowel.misfinanzas.ui.feature.accounts.AccountDetailScreen
import com.sowel.misfinanzas.ui.feature.accounts.AccountFormScreen
import com.sowel.misfinanzas.ui.feature.accounts.AccountReviewViewModel
import com.sowel.misfinanzas.ui.feature.accounts.ClassifyAccountsSheet
import com.sowel.misfinanzas.ui.feature.accounts.CuentasScreen
import com.sowel.misfinanzas.ui.feature.analytics.AnalisisScreen
import com.sowel.misfinanzas.ui.feature.categories.CategoriasScreen
import com.sowel.misfinanzas.ui.feature.categories.CategoryFormScreen
import com.sowel.misfinanzas.ui.feature.dashboard.DashboardScreen
import com.sowel.misfinanzas.ui.feature.movements.AddMovementScreen
import com.sowel.misfinanzas.ui.feature.movements.MovementFilter
import com.sowel.misfinanzas.ui.feature.movements.MovimientosScreen
import com.sowel.misfinanzas.ui.feature.plans.PlanFormScreen
import com.sowel.misfinanzas.ui.feature.plans.PlansScreen
import com.sowel.misfinanzas.ui.feature.settings.SettingsScreen
import com.sowel.misfinanzas.ui.theme.Motion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.time.YearMonth

private const val NAV_HOME = "home"
private const val NAV_ACCOUNTS = "accounts"
private const val NAV_MOVEMENTS = "movements"
private const val NAV_PLANS = "plans"
private const val NAV_ANALYSIS = "analysis"

@Composable
fun AppNavigation() {
    val workspaceViewModel: WorkspaceViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    val accountReviewViewModel: AccountReviewViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    val workspaces by workspaceViewModel.workspaces.collectAsStateWithLifecycle()
    val selectedWorkspace = workspaceViewModel.selectedWorkspace
    val multiSpace by workspaceViewModel.multiSpaceEnabled.collectAsStateWithLifecycle()
    // Con un solo espacio a la vista no hace falta nombrarlo.
    val spaceName: (Long) -> String? = { id ->
        workspaces.takeIf { multiSpace && it.size > 1 }?.firstOrNull { it.id == id }?.name
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val contentHaze = remember { HazeState() }
    val undoHost = rememberUndoHost()

    val resources = LocalResources.current
    val navItems = remember(resources) {
        listOf(
            GlassNavItem(
                key = NAV_HOME,
                label = resources.getString(R.string.nav_home),
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home
            ),
            GlassNavItem(
                key = NAV_ACCOUNTS,
                label = resources.getString(R.string.nav_accounts),
                selectedIcon = Icons.Rounded.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet
            ),
            GlassNavItem(
                key = NAV_MOVEMENTS,
                label = resources.getString(R.string.nav_movements),
                selectedIcon = Icons.Rounded.SwapVert,
                unselectedIcon = Icons.Outlined.SwapVert
            ),
            GlassNavItem(
                key = NAV_PLANS,
                label = resources.getString(R.string.nav_plans),
                selectedIcon = Icons.Rounded.CalendarToday,
                unselectedIcon = Icons.Outlined.CalendarToday
            ),
            GlassNavItem(
                key = NAV_ANALYSIS,
                label = resources.getString(R.string.nav_analysis),
                selectedIcon = Icons.Rounded.DonutLarge,
                unselectedIcon = Icons.Outlined.DonutLarge
            )
        )
    }

    // hasRoute compara por serializador; comparar nombres de clase falla con R8 en release.
    val selectedNavKey = currentDestination?.let { destination ->
        when {
            destination.hasRoute<Dashboard>() -> NAV_HOME
            destination.hasRoute<Cuentas>() -> NAV_ACCOUNTS
            destination.hasRoute<Movimientos>() -> NAV_MOVEMENTS
            destination.hasRoute<Planes>() -> NAV_PLANS
            destination.hasRoute<Analisis>() -> NAV_ANALYSIS
            else -> null
        }
    }

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val chromeInsets = PaddingValues(
        top = statusBarPadding + GlassDefaults.topBarSpace,
        bottom = navBarPadding + GlassDefaults.bottomBarSpace
    )
    // Los formularios van sin barra inferior: ganan espacio y no se salen de ellos sin querer.
    val formInsets = PaddingValues(top = chromeInsets.calculateTopPadding(), bottom = navBarPadding)
    val showNavBar = currentDestination?.isForm() != true

    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalUndoHost provides undoHost) {
        ProvideGlassChromeInsets(chromeInsets) {
            NavHost(
                navController = navController,
                startDestination = Dashboard,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = contentHaze),
                enterTransition = { Motion.screenEnter(direction(isPop = false)) },
                exitTransition = { Motion.screenExit(direction(isPop = false)) },
                popEnterTransition = { Motion.screenEnter(direction(isPop = true)) },
                popExitTransition = { Motion.screenExit(direction(isPop = true)) }
            ) {
                composable<Dashboard> {
                    selectedWorkspace?.let { workspace ->
                        DashboardScreen(
                            workspaceId = workspace.id,
                            onAddMovement = { navController.navigate(AddMovement(workspace.id)) },
                            onSeeAccounts = { navController.switchTab(Cuentas) },
                            onSeeAnalysis = { navController.switchTab(Analisis) },
                            onSeePlans = { navController.switchTab(Planes) },
                            onEditPlan = { planId -> navController.navigate(EditPlan(workspace.id, planId)) },
                            onAddAccount = { navController.navigate(AddAccount(workspace.id)) },
                            onAccountClick = { accountId ->
                                navController.navigate(AccountDetail(workspace.id, accountId))
                            }
                        )
                    }
                }
                composable<Cuentas> {
                    selectedWorkspace?.let { workspace ->
                        CuentasScreen(
                            workspaceId = workspace.id,
                            onAddAccount = { navController.navigate(AddAccount(workspace.id)) },
                            onAccountClick = { accountId ->
                                navController.navigate(AccountDetail(workspace.id, accountId))
                            }
                        )
                    }
                }
                composable<AddAccount> { entry ->
                    val route: AddAccount = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        AccountFormScreen(
                            workspaceId = route.workspaceId,
                            accountId = null,
                            onDone = { navController.popBackStack() }
                        )
                    }
                }
                composable<EditAccount> { entry ->
                    val route: EditAccount = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        AccountFormScreen(
                            workspaceId = route.workspaceId,
                            accountId = route.accountId,
                            onDone = { navController.popBackStack() },
                            // La cuenta archivada ya no se lista: salir también de su detalle.
                            onArchived = { navController.popBackStack<AccountDetail>(inclusive = true) }
                        )
                    }
                }
                composable<AccountDetail> { entry ->
                    val route: AccountDetail = entry.toRoute()
                    AccountDetailScreen(
                        workspaceId = route.workspaceId,
                        accountId = route.accountId,
                        onEdit = {
                            navController.navigate(
                                EditAccount(route.workspaceId, route.accountId)
                            )
                        },
                        onEditMovement = { movementId ->
                            navController.navigate(EditMovement(route.workspaceId, movementId))
                        },
                        onAddMovement = {
                            navController.navigate(AddMovement(route.workspaceId, route.accountId))
                        }
                    )
                }
                composable<Movimientos> {
                    selectedWorkspace?.let { workspace ->
                        MovimientosScreen(
                            workspaceId = workspace.id,
                            onAddMovement = {
                                navController.navigate(AddMovement(workspace.id))
                            },
                            onEditMovement = { movementId ->
                                navController.navigate(EditMovement(workspace.id, movementId))
                            }
                        )
                    }
                }
                composable<MovimientosFiltrados> { entry ->
                    val route: MovimientosFiltrados = entry.toRoute()
                    MovimientosScreen(
                        workspaceId = route.workspaceId,
                        onAddMovement = { navController.navigate(AddMovement(route.workspaceId)) },
                        onEditMovement = { movementId ->
                            navController.navigate(EditMovement(route.workspaceId, movementId))
                        },
                        initialFilter = MovementFilter(
                            month = YearMonth.parse(route.month),
                            categoryId = route.categoryId
                        )
                    )
                }
                composable<AddMovement> { entry ->
                    val route: AddMovement = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        AddMovementScreen(
                            workspaceId = route.workspaceId,
                            movementId = null,
                            onDone = { navController.popBackStack() },
                            initialAccountId = route.accountId.takeIf { it != 0L }
                        )
                    }
                }
                composable<EditMovement> { entry ->
                    val route: EditMovement = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        AddMovementScreen(
                            workspaceId = route.workspaceId,
                            movementId = route.movementId,
                            onDone = { navController.popBackStack() }
                        )
                    }
                }
                composable<Planes> {
                    selectedWorkspace?.let { workspace ->
                        PlansScreen(
                            workspaceId = workspace.id,
                            onAddPlan = { navController.navigate(AddPlan(workspace.id)) },
                            onEditPlan = { planId ->
                                navController.navigate(EditPlan(workspace.id, planId))
                            }
                        )
                    }
                }
                composable<AddPlan> { entry ->
                    val route: AddPlan = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        PlanFormScreen(
                            workspaceId = route.workspaceId,
                            planId = null,
                            onDone = { navController.popBackStack() }
                        )
                    }
                }
                composable<EditPlan> { entry ->
                    val route: EditPlan = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        PlanFormScreen(
                            workspaceId = route.workspaceId,
                            planId = route.planId,
                            onDone = { navController.popBackStack() }
                        )
                    }
                }
                composable<Analisis> {
                    selectedWorkspace?.let { workspace ->
                        AnalisisScreen(
                            workspaceId = workspace.id,
                            onCategoryClick = { categoryId, month ->
                                navController.navigate(
                                    MovimientosFiltrados(workspace.id, categoryId, month.toString())
                                )
                            },
                            onHealthAction = { action ->
                                when (action) {
                                    HealthAction.PLANS -> navController.switchTab(Planes)
                                    HealthAction.MOVEMENTS -> navController.switchTab(Movimientos)
                                    HealthAction.ACCOUNTS -> navController.switchTab(Cuentas)
                                    HealthAction.ADD_MOVEMENT ->
                                        navController.navigate(AddMovement(workspace.id))
                                }
                            }
                        )
                    }
                }
                composable<Ajustes> {
                    SettingsScreen(
                        onDataRestored = {
                            // Las pestañas guardadas pueden apuntar a ids que ya no existen.
                            navController.clearBackStack<Dashboard>()
                            navController.clearBackStack<Cuentas>()
                            navController.clearBackStack<Movimientos>()
                            navController.clearBackStack<Planes>()
                            navController.clearBackStack<Analisis>()
                            accountReviewViewModel.reset()
                            undoHost.dismiss()
                        },
                        onManageCategories = {
                            selectedWorkspace?.let { workspace ->
                                navController.navigate(Categorias(workspace.id))
                            }
                        }
                    )
                }
                composable<Categorias> { entry ->
                    val route: Categorias = entry.toRoute()
                    CategoriasScreen(
                        workspaceId = route.workspaceId,
                        onAddCategory = {
                            navController.navigate(AddCategory(route.workspaceId))
                        },
                        onCategoryClick = { categoryId ->
                            navController.navigate(
                                EditCategory(route.workspaceId, categoryId)
                            )
                        }
                    )
                }
                composable<AddCategory> { entry ->
                    val route: AddCategory = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        CategoryFormScreen(
                            workspaceId = route.workspaceId,
                            categoryId = null,
                            onDone = { navController.popBackStack() }
                        )
                    }
                }
                composable<EditCategory> { entry ->
                    val route: EditCategory = entry.toRoute()
                    FormScreen(formInsets, spaceName(route.workspaceId)) {
                        CategoryFormScreen(
                            workspaceId = route.workspaceId,
                            categoryId = route.categoryId,
                            onDone = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        }

        GlassTopEdge(
            hazeState = contentHaze,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(chromeInsets.calculateTopPadding() + 16.dp)
        )
        AnimatedVisibility(
            visible = showNavBar,
            enter = fadeIn(Motion.fade()),
            exit = fadeOut(Motion.fade()),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            GlassBottomEdge(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chromeInsets.calculateBottomPadding())
            )
        }

        AppTopBar(
            isSecondaryScreen = currentDestination != null && selectedNavKey == null,
            workspaces = if (multiSpace) workspaces else emptyList(),
            selectedWorkspaceId = selectedWorkspace?.id,
            onSelectWorkspace = workspaceViewModel::selectWorkspace,
            onSettings = { navController.navigate(Ajustes) { launchSingleTop = true } },
            onBack = {
                // Ignora un segundo toque mientras la pantalla ya se está cerrando.
                if (backStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
                    navController.popBackStack()
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
        )

        AnimatedVisibility(
            visible = showNavBar,
            enter = fadeIn(Motion.fade()),
            exit = fadeOut(Motion.fade()),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            GlassNavBar(
                items = navItems,
                selectedKey = selectedNavKey,
                onSelect = { item ->
                    when (item.key) {
                        // switchTab restauraría justo lo que se acaba de cerrar encima del
                        // Dashboard; volver atrás lo deja limpio.
                        NAV_HOME -> navController.popBackStack<Dashboard>(inclusive = false)
                        NAV_ACCOUNTS -> navController.switchTab(Cuentas)
                        NAV_MOVEMENTS -> navController.switchTab(Movimientos)
                        NAV_PLANS -> navController.switchTab(Planes)
                        NAV_ANALYSIS -> navController.switchTab(Analisis)
                    }
                },
                hazeState = contentHaze,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(12.dp)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
            )
        }

        // Por encima del botón + y de la barra; en los formularios, solo de la del sistema.
        UndoNotice(
            host = undoHost,
            hazeState = contentHaze,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showNavBar) chromeInsets.calculateBottomPadding() + 72.dp else navBarPadding + 12.dp)
                .padding(horizontal = 12.dp)
                .widthIn(max = 420.dp)
        )

        ClassifyAccountsSheet(accountReviewViewModel)
    }
}

@Composable
private fun FormScreen(insets: PaddingValues, spaceName: String?, content: @Composable () -> Unit) {
    ProvideGlassChromeInsets(insets) {
        CompositionLocalProvider(LocalFormSpaceName provides spaceName, content = content)
    }
}

private fun NavDestination.isForm(): Boolean =
    hasRoute<AddAccount>() || hasRoute<EditAccount>() || hasRoute<AddMovement>() || hasRoute<EditMovement>() ||
            hasRoute<AddPlan>() || hasRoute<EditPlan>() || hasRoute<AddCategory>() || hasRoute<EditCategory>()

/** Posición de una pestaña en la barra; null si es una pantalla secundaria. */
private fun NavDestination.tabIndex(): Int? = when {
    hasRoute<Dashboard>() -> 0
    hasRoute<Cuentas>() -> 1
    hasRoute<Movimientos>() -> 2
    hasRoute<Planes>() -> 3
    hasRoute<Analisis>() -> 4
    else -> null
}

/**
 * Entre pestañas el contenido se mueve hacia donde está la pestaña; en lo demás, avanzar entra por la
 * derecha y volver por la izquierda.
 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.direction(isPop: Boolean): Int {
    val from = initialState.destination.tabIndex()
    val to = targetState.destination.tabIndex()
    return when {
        from != null && to != null -> if (to >= from) 1 else -1
        isPop -> -1
        else -> 1
    }
}

private fun <T : Any> NavController.switchTab(route: T) {
    navigate(route) {
        popUpTo<Dashboard> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
