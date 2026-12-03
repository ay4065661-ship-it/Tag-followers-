package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.AdminPinDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.OrderDetailPaymentScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TrackOrdersScreen
import com.example.ui.theme.BrandMagenta

object BoosterRoutes {
  const val HOME = "home"
  const val TRACK = "track"
  const val SUPPORT = "support"
  const val ORDER_DETAIL = "order_detail/{orderId}"
  const val ADMIN = "admin"
  const val PRIVACY = "privacy"
  const val TERMS = "terms"

  fun orderDetail(orderId: String): String = "order_detail/$orderId"
}

private data class TopLevelDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TopLevelDestinations =
  listOf(
    TopLevelDestination(
      route = BoosterRoutes.HOME,
      labelRes = R.string.nav_boost,
      selectedIcon = Icons.Filled.RocketLaunch,
      unselectedIcon = Icons.Outlined.RocketLaunch,
      testTag = "nav_tab_boost",
    ),
    TopLevelDestination(
      route = BoosterRoutes.TRACK,
      labelRes = R.string.nav_orders,
      selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
      unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
      testTag = "nav_tab_orders",
    ),
    TopLevelDestination(
      route = BoosterRoutes.SUPPORT,
      labelRes = R.string.nav_support,
      selectedIcon = Icons.Filled.SupportAgent,
      unselectedIcon = Icons.Outlined.SupportAgent,
      testTag = "nav_tab_support",
    ),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowersBoosterApp(viewModel: BoosterViewModel = viewModel()) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val currentRoute = currentDestination?.route

  val activePackages by viewModel.activePackages.collectAsStateWithLifecycle()
  val allPackages by viewModel.allPackages.collectAsStateWithLifecycle()
  val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
  val homeState by viewModel.homeState.collectAsStateWithLifecycle()
  val selectedPackage by viewModel.selectedPackage.collectAsStateWithLifecycle()
  val searchQuery by viewModel.orderSearchQuery.collectAsStateWithLifecycle()
  val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()

  var showAdminPinDialog by remember { mutableStateOf(false) }

  val isTopLevelRoute =
    currentRoute == BoosterRoutes.HOME ||
      currentRoute == BoosterRoutes.TRACK ||
      currentRoute == BoosterRoutes.SUPPORT

  fun openAdminOrPrompt() {
    if (isAdminUnlocked) {
      navController.navigate(BoosterRoutes.ADMIN)
    } else {
      showAdminPinDialog = true
    }
  }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 640.dp

    Scaffold(
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      topBar = {
        if (isTopLevelRoute) {
          TopAppBar(
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                  painter = painterResource(id = R.drawable.ic_booster_logo),
                  contentDescription = "Followers Booster icon",
                  modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
            },
            actions = {
              IconButton(
                onClick = ::openAdminOrPrompt,
                modifier = Modifier.testTag("topbar_admin_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.AdminPanelSettings,
                  contentDescription = "Open Admin Panel",
                  tint = BrandMagenta,
                )
              }
            },
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
              ),
          )
        }
      },
      bottomBar = {
        if (isTopLevelRoute && !useNavigationRail) {
          NavigationBar {
            TopLevelDestinations.forEach { dest ->
              val selected =
                currentDestination.hierarchy.any { it.route == dest.route }
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        horizontalArrangement = Arrangement.Start,
      ) {
        if (isTopLevelRoute && useNavigationRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            TopLevelDestinations.forEach { dest ->
              val selected =
                currentDestination.hierarchy.any { it.route == dest.route }
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = BoosterRoutes.HOME,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(BoosterRoutes.HOME) {
            HomeScreen(
              homeState = homeState,
              packages = activePackages,
              selectedPackage = selectedPackage,
              onUsernameChanged = viewModel::onUsernameChanged,
              onSelectPackage = viewModel::onSelectPackage,
              onPlaceOrder = {
                viewModel.placeOrder { createdOrderId ->
                  navController.navigate(BoosterRoutes.orderDetail(createdOrderId))
                }
              },
              onQuickTrackOrders = { navigateTopLevel(BoosterRoutes.TRACK) },
              onOpenPrivacy = { navController.navigate(BoosterRoutes.PRIVACY) },
              onOpenTerms = { navController.navigate(BoosterRoutes.TERMS) },
            )
          }

          composable(BoosterRoutes.TRACK) {
            TrackOrdersScreen(
              orders = allOrders,
              searchQuery = searchQuery,
              onSearchQueryChanged = viewModel::onOrderSearchQueryChanged,
              onLookupOrderById = viewModel::findOrderById,
              onOpenOrder = { orderId ->
                navController.navigate(BoosterRoutes.orderDetail(orderId))
              },
              onNavigateHome = { navigateTopLevel(BoosterRoutes.HOME) },
            )
          }

          composable(BoosterRoutes.SUPPORT) {
            SupportScreen(
              onOpenPrivacyPolicy = { navController.navigate(BoosterRoutes.PRIVACY) },
              onOpenTerms = { navController.navigate(BoosterRoutes.TERMS) },
              onOpenAdminPanel = ::openAdminOrPrompt,
            )
          }

          composable(
            route = BoosterRoutes.ORDER_DETAIL,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
          ) { entry ->
            val orderId = entry.arguments?.getString("orderId").orEmpty()
            val order by
              remember(orderId) { viewModel.observeOrder(orderId) }
                .collectAsStateWithLifecycle(initialValue = null)

            OrderDetailPaymentScreen(
              order = order,
              onBack = { navController.popBackStack() },
              onSubmitUpiTransactionId = { utr, onDone ->
                viewModel.submitUpiTransactionId(orderId, utr, onDone)
              },
            )
          }

          composable(BoosterRoutes.ADMIN) {
            AdminPanelScreen(
              orders = allOrders,
              packages = allPackages,
              onBack = { navController.popBackStack() },
              onLockAdmin = viewModel::lockAdmin,
              onVerifyPayment = viewModel::verifyOrderPayment,
              onRejectPayment = viewModel::rejectOrderPayment,
              onUpdateOrderStatus = viewModel::updateOrderStatus,
              onDeleteOrder = viewModel::deleteOrder,
              onSavePackage = viewModel::savePackage,
              onDeletePackage = viewModel::deletePackage,
            )
          }

          composable(BoosterRoutes.PRIVACY) {
            LegalDocumentScreen(
              isPrivacyPolicy = true,
              onBack = { navController.popBackStack() },
            )
          }

          composable(BoosterRoutes.TERMS) {
            LegalDocumentScreen(
              isPrivacyPolicy = false,
              onBack = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }

  if (showAdminPinDialog) {
    AdminPinDialog(
      onDismiss = { showAdminPinDialog = false },
      onUnlocked = {
        showAdminPinDialog = false
        viewModel.unlockAdmin()
        navController.navigate(BoosterRoutes.ADMIN)
      },
    )
  }
}
