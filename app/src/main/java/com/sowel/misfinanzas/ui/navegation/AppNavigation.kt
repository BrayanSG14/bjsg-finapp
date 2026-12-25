package com.sowel.misfinanzas.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.ui.components.GlassChromeInsetsBox
import com.sowel.misfinanzas.ui.components.GlassDefaults
import com.sowel.misfinanzas.ui.components.GlassNavItem
import com.sowel.misfinanzas.ui.components.GlassPillNavBar
import com.sowel.misfinanzas.ui.components.GlassWorkspaceSwitcher
import com.sowel.misfinanzas.ui.components.LiquidGlassBackground
import com.sowel.misfinanzas.ui.components.ProvideGlassBackdrops
import com.sowel.misfinanzas.ui.components.ProvideGlassChromeInsets
import com.sowel.misfinanzas.ui.components.backdropSource
import com.sowel.misfinanzas.ui.components.rememberBackdrop
import com.sowel.misfinanzas.ui.navegation.AccountDetail
import com.sowel.misfinanzas.ui.navegation.AddAccount
import com.sowel.misfinanzas.ui.navegation.AddCategory
import com.sowel.misfinanzas.ui.navegation.AddMovement
import com.sowel.misfinanzas.ui.navegation.Ajustes
import com.sowel.misfinanzas.ui.navegation.Analisis
import com.sowel.misfinanzas.ui.navegation.Categorias
import com.sowel.misfinanzas.ui.navegation.Cuentas
import com.sowel.misfinanzas.ui.navegation.Dashboard
import com.sowel.misfinanzas.ui.navegation.EditAccount
import com.sowel.misfinanzas.ui.navegation.EditCategory
import com.sowel.misfinanzas.ui.navegation.Movimientos
import com.sowel.misfinanzas.ui.navegation.Rendimientos
import com.sowel.misfinanzas.ui.screens.AccountDetailScreen
import com.sowel.misfinanzas.ui.screens.AccountFormScreen
import com.sowel.misfinanzas.ui.screens.AddMovementScreen
import com.sowel.misfinanzas.ui.screens.AnalisisScreen
import com.sowel.misfinanzas.ui.screens.CategoriasScreen
import com.sowel.misfinanzas.ui.screens.CategoryFormScreen
import com.sowel.misfinanzas.ui.screens.CuentasScreen
import com.sowel.misfinanzas.ui.screens.DashboardScreen
import com.sowel.misfinanzas.ui.screens.MovimientosScreen
import com.sowel.misfinanzas.ui.screens.RendimientosScreen
import com.sowel.misfinanzas.ui.screens.SettingsScreen
import com.sowel.misfinanzas.ui.viewmodel.WorkspaceViewModel
import com.sowel.misfinanzas.ui.viewmodel.WorkspaceViewModelFactory
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

private const val NAV_HOME = "home"
private const val NAV_ACCOUNTS = "accounts"
private const val NAV_MOVEMENTS = "movements"
private const val NAV_ANALYSIS = "analysis"
private const val NAV_SETTINGS = "settings"

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val workspaceViewModel: WorkspaceViewModel = viewModel(
        factory = WorkspaceViewModelFactory(app.container.workspaceRepository)
    )

    val workspaces by workspaceViewModel.workspaces.collectAsStateWithLifecycle()
    val selectedWorkspace = workspaceViewModel.selectedWorkspace

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val backgroundHaze = remember { HazeState() }
    val contentHaze = remember { HazeState() }

    val backdrop = rememberBackdrop()

    val navItems = remember {
        listOf(
            GlassNavItem(
                key = NAV_HOME,
                label = "Inicio",
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home
            ),
            GlassNavItem(
                key = NAV_ACCOUNTS,
                label = "Cuentas",
                selectedIcon = Icons.Rounded.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet
            ),
            GlassNavItem(
                key = NAV_MOVEMENTS,
                label = "Movimientos",
                selectedIcon = Icons.Rounded.SwapVert,
                unselectedIcon = Icons.Outlined.SwapVert
            ),
            GlassNavItem(
                key = NAV_ANALYSIS,
                label = "Análisis",
                selectedIcon = Icons.Rounded.DonutLarge,
                unselectedIcon = Icons.Outlined.DonutLarge
            ),
            GlassNavItem(
                key = NAV_SETTINGS,
                label = "Ajustes",
                selectedIcon = Icons.Rounded.Tune,
                unselectedIcon = Icons.Outlined.Tune
            )
        )
    }

    val selectedNavKey = when (currentDestination?.route) {
        Dashboard::class.qualifiedName -> NAV_HOME
        Cuentas::class.qualifiedName -> NAV_ACCOUNTS
        Movimientos::class.qualifiedName -> NAV_MOVEMENTS
        Analisis::class.qualifiedName -> NAV_ANALYSIS
        Ajustes::class.qualifiedName -> NAV_SETTINGS
        else -> null
    }

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val chromeInsets = PaddingValues(
        top = statusBarPadding + GlassDefaults.topBarSpace,
        bottom = navBarPadding + GlassDefaults.bottomBarSpace
    )

    Box(modifier = Modifier.fillMaxSize()) {

        LiquidGlassBackground(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = backgroundHaze)
                .backdropSource(backdrop)
        )

        ProvideGlassBackdrops(
            surfaceBackdrop = backdrop,
            chromeBackdrop = null
        ) {
            ProvideGlassChromeInsets(chromeInsets) {

                NavHost(
                    navController = navController,
                    startDestination = Dashboard,
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = contentHaze, zIndex = 1f)
                ) {
                    composable<Dashboard> {
                        selectedWorkspace?.let { workspace ->
                            DashboardScreen(
                                workspaceId = workspace.id,
                                hazeState = backgroundHaze,
                                onAddMovement = { navController.navigate(AddMovement(workspace.id)) },
                                onSeeAccounts = { navController.switchTab(Cuentas) },
                                onSeeAnalysis = { navController.switchTab(Analisis) },
                                onAccountClick = { accountId ->
                                    navController.navigate(AccountDetail(workspace.id, accountId))
                                }
                            )
                        }
                    }
                    composable<Cuentas> {
                        selectedWorkspace?.let { workspace ->
                            GlassChromeInsetsBox {
                                CuentasScreen(
                                    workspaceId = workspace.id,
                                    hazeState = backgroundHaze,
                                    onAddAccount = { navController.navigate(AddAccount(workspace.id)) },
                                    onAccountClick = { accountId ->
                                        navController.navigate(AccountDetail(workspace.id, accountId))
                                    }
                                )
                            }
                        }
                    }
                    composable<AddAccount> { entry ->
                        val route: AddAccount = entry.toRoute()
                        GlassChromeInsetsBox {
                            AccountFormScreen(
                                workspaceId = route.workspaceId,
                                accountId = null,
                                onDone = { navController.popBackStack() }
                            )
                        }
                    }
                    composable<EditAccount> { entry ->
                        val route: EditAccount = entry.toRoute()
                        GlassChromeInsetsBox {
                            AccountFormScreen(
                                workspaceId = route.workspaceId,
                                accountId = route.accountId,
                                onDone = { navController.popBackStack() }
                            )
                        }
                    }
                    composable<AccountDetail> { entry ->
                        val route: AccountDetail = entry.toRoute()
                        GlassChromeInsetsBox {
                            AccountDetailScreen(
                                accountId = route.accountId,
                                hazeState = backgroundHaze,
                                onEdit = {
                                    navController.navigate(
                                        EditAccount(route.workspaceId, route.accountId)
                                    )
                                }
                            )
                        }
                    }
                    composable<Movimientos> {
                        selectedWorkspace?.let { workspace ->
                            GlassChromeInsetsBox {
                                MovimientosScreen(
                                    workspaceId = workspace.id,
                                    hazeState = backgroundHaze,
                                    onAddMovement = {
                                        navController.navigate(AddMovement(workspace.id))
                                    }
                                )
                            }
                        }
                    }
                    composable<AddMovement> { entry ->
                        val route: AddMovement = entry.toRoute()
                        GlassChromeInsetsBox {
                            AddMovementScreen(
                                workspaceId = route.workspaceId,
                                onSaved = { navController.popBackStack() }
                            )
                        }
                    }
                    composable<Analisis> {
                        selectedWorkspace?.let { workspace ->
                            GlassChromeInsetsBox {
                                AnalisisScreen(
                                    workspaceId = workspace.id,
                                    hazeState = backgroundHaze,
                                    onViewYields = {
                                        navController.navigate(Rendimientos(workspace.id))
                                    }
                                )
                            }
                        }
                    }
                    composable<Rendimientos> { entry ->
                        val route: Rendimientos = entry.toRoute()
                        GlassChromeInsetsBox {
                            RendimientosScreen(
                                workspaceId = route.workspaceId,
                                hazeState = backgroundHaze
                            )
                        }
                    }
                    composable<Ajustes> {
                        GlassChromeInsetsBox {
                            SettingsScreen(
                                hazeState = backgroundHaze,
                                onManageCategories = {
                                    selectedWorkspace?.let { workspace ->
                                        navController.navigate(Categorias(workspace.id))
                                    }
                                }
                            )
                        }
                    }
                    composable<Categorias> { entry ->
                        val route: Categorias = entry.toRoute()
                        GlassChromeInsetsBox {
                            CategoriasScreen(
                                workspaceId = route.workspaceId,
                                hazeState = backgroundHaze,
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
                    }
                    composable<AddCategory> { entry ->
                        val route: AddCategory = entry.toRoute()
                        GlassChromeInsetsBox {
                            CategoryFormScreen(
                                workspaceId = route.workspaceId,
                                categoryId = null,
                                onDone = { navController.popBackStack() }
                            )
                        }
                    }
                    composable<EditCategory> { entry ->
                        val route: EditCategory = entry.toRoute()
                        GlassChromeInsetsBox {
                            CategoryFormScreen(
                                workspaceId = route.workspaceId,
                                categoryId = route.categoryId,
                                onDone = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassWorkspaceSwitcher(
                    options = workspaces,
                    selectedKey = selectedWorkspace?.id,
                    keyOf = { it.id },
                    label = { it.name },
                    onSelect = { workspaceViewModel.selectWorkspace(it) },
                    hazeState = contentHaze
                )
            }

            GlassPillNavBar(
                items = navItems,
                selectedKey = selectedNavKey,
                onSelect = { item ->
                    when (item.key) {
                        NAV_HOME -> navController.switchTab(Dashboard)
                        NAV_ACCOUNTS -> navController.switchTab(Cuentas)
                        NAV_MOVEMENTS -> navController.switchTab(Movimientos)
                        NAV_ANALYSIS -> navController.switchTab(Analisis)
                        NAV_SETTINGS -> navController.switchTab(Ajustes)
                    }
                },
                hazeState = contentHaze,
                visibleItems = 3,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 14.dp)
            )
        }
    }
}

private fun <T : Any> NavController.switchTab(route: T) {
    navigate(route) {
        popUpTo<Dashboard> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
