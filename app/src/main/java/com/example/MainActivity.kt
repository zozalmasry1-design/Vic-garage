package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.VicGarageDatabase
import com.example.data.model.GarageCatalog
import com.example.data.repository.BookingRepository
import com.example.ui.VicGarageViewModel
import com.example.ui.VicGarageViewModelFactory
import com.example.ui.navigation.VicRoutes
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.theme.VicGarageTheme
import com.example.ui.util.openPhoneDialer
import com.example.ui.util.openWhatsAppChat
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = VicGarageDatabase.getInstance(applicationContext)
        val repository = BookingRepository(database.bookingDao())
        val viewModelFactory = VicGarageViewModelFactory(repository)

        setContent {
            VicGarageTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    VicGarageApp(viewModelFactory = viewModelFactory)
                }
            }
        }
    }
}

private data class NavTabItem(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavItems = listOf(
    NavTabItem(
        route = VicRoutes.HOME,
        labelResId = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    NavTabItem(
        route = VicRoutes.SERVICES,
        labelResId = R.string.nav_services,
        selectedIcon = Icons.Rounded.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_services"
    ),
    NavTabItem(
        route = VicRoutes.BOOKING,
        labelResId = R.string.nav_booking,
        selectedIcon = Icons.Rounded.EventAvailable,
        unselectedIcon = Icons.Outlined.EventAvailable,
        testTag = "nav_booking"
    ),
    NavTabItem(
        route = VicRoutes.ORDERS,
        labelResId = R.string.nav_orders,
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_orders"
    )
)

@Composable
fun VicGarageApp(
    viewModelFactory: VicGarageViewModelFactory
) {
    val viewModel: VicGarageViewModel = viewModel(factory = viewModelFactory)
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val formState by viewModel.bookingForm.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showChrome = currentRoute != null && currentRoute != VicRoutes.SPLASH

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val noDialerMessage = stringResource(R.string.error_no_dialer)
    val noWhatsAppMessage = stringResource(R.string.error_no_whatsapp)

    fun showError(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = if (showChrome) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = backStackEntry?.destination?.hierarchy?.any {
                                it.route == item.route
                            } == true
                            val label = stringResource(item.labelResId)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    NavTabIcon(
                                        item = item,
                                        selected = selected,
                                        ordersCount = bookings.size,
                                        label = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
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
                if (showChrome && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = backStackEntry?.destination?.hierarchy?.any {
                                it.route == item.route
                            } == true
                            val label = stringResource(item.labelResId)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    NavTabIcon(
                                        item = item,
                                        selected = selected,
                                        ordersCount = bookings.size,
                                        label = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = VicRoutes.SPLASH
                    ) {
                        composable(VicRoutes.SPLASH) {
                            SplashScreen(
                                onStartClick = {
                                    navController.navigate(VicRoutes.HOME) {
                                        popUpTo(VicRoutes.SPLASH) { inclusive = true }
                                    }
                                },
                                onPhoneClick = {
                                    openPhoneDialer(
                                        context = context,
                                        phoneNumber = GarageCatalog.GARAGE_PHONE,
                                        onError = { showError(noDialerMessage) }
                                    )
                                }
                            )
                        }

                        composable(VicRoutes.HOME) {
                            HomeScreen(
                                bookingCount = bookings.size,
                                onBookNowClick = { navigateToTab(VicRoutes.BOOKING) },
                                onOpenWashServices = { navigateToTab(VicRoutes.SERVICES) },
                                onSelectServiceForBooking = { serviceId ->
                                    viewModel.selectServiceById(serviceId)
                                    navigateToTab(VicRoutes.BOOKING)
                                },
                                onOpenOrders = { navigateToTab(VicRoutes.ORDERS) },
                                onCallGarage = {
                                    openPhoneDialer(
                                        context = context,
                                        phoneNumber = GarageCatalog.GARAGE_PHONE,
                                        onError = { showError(noDialerMessage) }
                                    )
                                },
                                onOpenWhatsApp = {
                                    openWhatsAppChat(
                                        context = context,
                                        rawPhoneNumber = GarageCatalog.GARAGE_PHONE,
                                        onError = { showError(noWhatsAppMessage) }
                                    )
                                }
                            )
                        }

                        composable(VicRoutes.SERVICES) {
                            ServicesScreen(
                                onServiceSelected = { service ->
                                    viewModel.selectService(service)
                                    navigateToTab(VicRoutes.BOOKING)
                                }
                            )
                        }

                        composable(VicRoutes.BOOKING) {
                            BookingScreen(
                                formState = formState,
                                onServiceSelected = viewModel::selectService,
                                onCarTypeChanged = viewModel::setCarType,
                                onNameChanged = viewModel::updateCustomerName,
                                onPhoneChanged = viewModel::updatePhoneNumber,
                                onDateChanged = viewModel::updateAppointmentDate,
                                onTimeChanged = viewModel::updateAppointmentTime,
                                onConfirmBooking = viewModel::confirmBooking,
                                onConfirmWhatsApp = { saved ->
                                    openWhatsAppChat(
                                        context = context,
                                        rawPhoneNumber = GarageCatalog.GARAGE_PHONE,
                                        message = viewModel.buildWhatsAppConfirmationMessage(saved),
                                        onError = { showError(noWhatsAppMessage) }
                                    )
                                }
                            )
                        }

                        composable(VicRoutes.ORDERS) {
                            OrdersScreen(
                                bookings = bookings,
                                onCallCustomer = { phone ->
                                    openPhoneDialer(
                                        context = context,
                                        phoneNumber = phone,
                                        onError = { showError(noDialerMessage) }
                                    )
                                },
                                onWhatsAppCustomer = { phone ->
                                    openWhatsAppChat(
                                        context = context,
                                        rawPhoneNumber = phone,
                                        onError = { showError(noWhatsAppMessage) }
                                    )
                                },
                                onDeleteBooking = viewModel::deleteBooking,
                                onClearAllBookings = viewModel::clearAllBookings,
                                onBookNowClick = { navigateToTab(VicRoutes.BOOKING) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    item: NavTabItem,
    selected: Boolean,
    ordersCount: Int,
    label: String
) {
    val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.route == VicRoutes.ORDERS && ordersCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(text = ordersCount.toString())
                }
            }
        ) {
            Icon(imageVector = iconVector, contentDescription = label)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = label)
    }
}
