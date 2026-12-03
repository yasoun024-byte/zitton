package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PreferencesManager
import com.example.data.local.ZaytounDatabase
import com.example.data.repository.ZaytounRepository
import com.example.ui.screens.ArticlesScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.OrdersTrackingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.WilayaPickerSheet
import com.example.ui.theme.ZaytounBladiTheme
import com.example.ui.viewmodel.ZaytounViewModel

enum class MainTab(
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    STORE("المتجر", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    ARTICLES("المقالات", Icons.AutoMirrored.Filled.Article, Icons.AutoMirrored.Outlined.Article),
    CART("السلة", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart),
    ORDERS("طلباتي", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
    PROFILE("حسابي", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZaytounApp()
        }
    }
}

@Composable
fun ZaytounApp() {
    val context = LocalContext.current.applicationContext
    val repository = remember {
        val db = ZaytounDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        ZaytounRepository(
            userDao = db.userDao(),
            cartDao = db.cartDao(),
            favoriteDao = db.favoriteDao(),
            orderDao = db.orderDao(),
            prefs = prefs
        )
    }
    val viewModel: ZaytounViewModel = viewModel(factory = ZaytounViewModel.factory(repository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ZaytounBladiTheme(darkTheme = uiState.isDarkMode) {
        if (uiState.activeUser == null) {
            AuthScreen(
                isDarkMode = uiState.isDarkMode,
                isLoading = uiState.isAuthLoading,
                errorMessage = uiState.authError,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onLogin = viewModel::login,
                onRegister = viewModel::register,
                onDemoLogin = viewModel::loginDemoAccount,
                onClearError = viewModel::clearAuthError
            )
        } else {
            AuthenticatedMainScaffold(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun AuthenticatedMainScaffold(
    uiState: com.example.ui.viewmodel.AppUiState,
    viewModel: ZaytounViewModel
) {
    var currentTab by rememberSaveable { mutableStateOf(MainTab.STORE) }
    var selectedOrderId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showWilayaPicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (showWilayaPicker) {
        WilayaPickerSheet(
            selectedWilayaCode = uiState.selectedWilaya.code,
            onWilayaSelected = { wilaya -> viewModel.selectWilaya(wilaya.code) },
            onDismiss = { showWilayaPicker = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val badgeCount = when (tab) {
                                MainTab.CART -> uiState.cartCount
                                MainTab.ORDERS -> uiState.activeOrdersCount
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = {
                                    if (tab != MainTab.ORDERS) selectedOrderId = null
                                    currentTab = tab
                                },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = currentTab == tab,
                                        badgeCount = badgeCount
                                    )
                                },
                                label = { Text(tab.labelAr) },
                                modifier = Modifier.testTag("nav_tab_${tab.name}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        MainTab.entries.forEach { tab ->
                            val badgeCount = when (tab) {
                                MainTab.CART -> uiState.cartCount
                                MainTab.ORDERS -> uiState.activeOrdersCount
                                else -> 0
                            }
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = {
                                    if (tab != MainTab.ORDERS) selectedOrderId = null
                                    currentTab = tab
                                },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = currentTab == tab,
                                        badgeCount = badgeCount
                                    )
                                },
                                label = { Text(tab.labelAr) },
                                modifier = Modifier.testTag("rail_tab_${tab.name}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize()
                    ) {
                        when (currentTab) {
                            MainTab.STORE -> StoreScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onCategorySelect = viewModel::selectCategory,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onOpenWilayaPicker = { showWilayaPicker = true },
                                onAddToCart = viewModel::addToCart,
                                onToggleFavorite = viewModel::toggleFavorite
                            )

                            MainTab.ARTICLES -> ArticlesScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateArticleSearchQuery,
                                onCategorySelect = viewModel::selectArticleCategory,
                                onAddProductToCart = { product -> viewModel.addToCart(product, 1) }
                            )

                            MainTab.CART -> CartCheckoutScreen(
                                uiState = uiState,
                                onOpenWilayaPicker = { showWilayaPicker = true },
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onBrowseStore = { currentTab = MainTab.STORE },
                                onPlaceOrder = viewModel::placeOrder,
                                onOrderCompletedNavigate = { orderId ->
                                    selectedOrderId = orderId
                                    currentTab = MainTab.ORDERS
                                }
                            )

                            MainTab.ORDERS -> OrdersTrackingScreen(
                                orders = uiState.orders,
                                selectedOrderId = selectedOrderId,
                                onSelectOrder = { selectedOrderId = it },
                                observeOrder = viewModel::observeOrder,
                                observeOrderEvents = viewModel::observeOrderEvents,
                                onAdvanceStep = viewModel::advanceOrderStep,
                                onBrowseStore = { currentTab = MainTab.STORE }
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                uiState = uiState,
                                onSetDarkMode = viewModel::setDarkMode,
                                onOpenWilayaPicker = { showWilayaPicker = true },
                                onUpdateProfile = viewModel::updateProfile,
                                onAddToCart = { product -> viewModel.addToCart(product, 1) },
                                onLogout = viewModel::logout
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: MainTab,
    selected: Boolean,
    badgeCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(badgeCount.toString()) }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.labelAr)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.labelAr)
    }
}
