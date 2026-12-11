package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.InventoryRepository
import com.example.ui.screens.DailyReportScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.ItemDetailScreen
import com.example.ui.screens.ItemFormScreen
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCyan
import com.example.ui.theme.VaultCyanContainer
import com.example.ui.theme.VaultInk
import com.example.ui.theme.VaultInkSecondary
import com.example.ui.theme.VaultObsidian
import com.example.ui.theme.VaultOnCyanContainer
import com.example.ui.theme.VaultSlate
import com.example.ui.viewmodel.DailyReportViewModel
import com.example.ui.viewmodel.InventoryViewModel
import com.example.ui.viewmodel.ItemDetailViewModel
import com.example.ui.viewmodel.ItemFormViewModel
import com.example.ui.viewmodel.StockVaultViewModelFactory

object StockVaultRoutes {
  const val ROUTE_INVENTORY = "inventory"
  const val ROUTE_DAILY_REPORT = "daily_report"
  const val ROUTE_ITEM_DETAIL = "item_detail/{itemId}"
  const val ROUTE_ITEM_FORM = "item_form?itemId={itemId}"

  fun itemDetail(itemId: Long): String = "item_detail/$itemId"

  fun itemFormCreate(): String = "item_form"

  fun itemFormEdit(itemId: Long): String = "item_form?itemId=$itemId"
}

@Composable
fun StockVaultApp(repository: InventoryRepository) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val showTopLevelChrome =
    currentRoute == StockVaultRoutes.ROUTE_INVENTORY ||
      currentRoute == StockVaultRoutes.ROUTE_DAILY_REPORT

  val navigateTopLevel: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(VaultObsidian)) {
    val useNavigationRail = maxWidth >= 640.dp

    if (useNavigationRail) {
      Row(modifier = Modifier.fillMaxSize()) {
        if (showTopLevelChrome) {
          NavigationRail(
            containerColor = VaultSlate,
            windowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.fillMaxHeight(),
          ) {
            NavigationRailItem(
              selected = currentRoute == StockVaultRoutes.ROUTE_INVENTORY,
              onClick = { navigateTopLevel(StockVaultRoutes.ROUTE_INVENTORY) },
              icon = {
                Icon(
                  imageVector =
                    if (currentRoute == StockVaultRoutes.ROUTE_INVENTORY)
                      Icons.Rounded.Inventory2
                    else Icons.Outlined.Inventory2,
                  contentDescription = stringResource(R.string.nav_inventory),
                )
              },
              label = { Text(stringResource(R.string.nav_inventory)) },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = VaultCyan,
                  selectedTextColor = VaultCyan,
                  indicatorColor = VaultCyanContainer,
                  unselectedIconColor = VaultInkSecondary,
                  unselectedTextColor = VaultInkSecondary,
                ),
              modifier = Modifier.testTag("nav_rail_inventory"),
            )
            NavigationRailItem(
              selected = currentRoute == StockVaultRoutes.ROUTE_DAILY_REPORT,
              onClick = { navigateTopLevel(StockVaultRoutes.ROUTE_DAILY_REPORT) },
              icon = {
                Icon(
                  imageVector =
                    if (currentRoute == StockVaultRoutes.ROUTE_DAILY_REPORT)
                      Icons.Rounded.Assessment
                    else Icons.Outlined.Assessment,
                  contentDescription = stringResource(R.string.nav_daily_report),
                )
              },
              label = { Text(stringResource(R.string.nav_daily_report)) },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = VaultCyan,
                  selectedTextColor = VaultCyan,
                  indicatorColor = VaultCyanContainer,
                  unselectedIconColor = VaultInkSecondary,
                  unselectedTextColor = VaultInkSecondary,
                ),
              modifier = Modifier.testTag("nav_rail_report"),
            )
          }
          VerticalDivider(color = VaultBorder, thickness = 1.dp)
        }

        StockVaultNavHost(
          navController = navController,
          repository = repository,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    } else {
      Scaffold(
        containerColor = VaultObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (showTopLevelChrome) {
            HorizontalDivider(color = VaultBorder, thickness = 1.dp)
            NavigationBar(
              containerColor = VaultSlate,
              windowInsets = WindowInsets.navigationBars,
            ) {
              NavigationBarItem(
                selected = currentRoute == StockVaultRoutes.ROUTE_INVENTORY,
                onClick = { navigateTopLevel(StockVaultRoutes.ROUTE_INVENTORY) },
                icon = {
                  Icon(
                    imageVector =
                      if (currentRoute == StockVaultRoutes.ROUTE_INVENTORY)
                        Icons.Rounded.Inventory2
                      else Icons.Outlined.Inventory2,
                    contentDescription = stringResource(R.string.nav_inventory),
                  )
                },
                label = { Text(stringResource(R.string.nav_inventory)) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = VaultOnCyanContainer,
                    selectedTextColor = VaultCyan,
                    indicatorColor = VaultCyanContainer,
                    unselectedIconColor = VaultInkSecondary,
                    unselectedTextColor = VaultInkSecondary,
                  ),
                modifier = Modifier.testTag("nav_bar_inventory"),
              )
              NavigationBarItem(
                selected = currentRoute == StockVaultRoutes.ROUTE_DAILY_REPORT,
                onClick = { navigateTopLevel(StockVaultRoutes.ROUTE_DAILY_REPORT) },
                icon = {
                  Icon(
                    imageVector =
                      if (currentRoute == StockVaultRoutes.ROUTE_DAILY_REPORT)
                        Icons.Rounded.Assessment
                      else Icons.Outlined.Assessment,
                    contentDescription = stringResource(R.string.nav_daily_report),
                  )
                },
                label = { Text(stringResource(R.string.nav_daily_report)) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = VaultOnCyanContainer,
                    selectedTextColor = VaultCyan,
                    indicatorColor = VaultCyanContainer,
                    unselectedIconColor = VaultInkSecondary,
                    unselectedTextColor = VaultInkSecondary,
                  ),
                modifier = Modifier.testTag("nav_bar_report"),
              )
            }
          }
        },
      ) { innerPadding ->
        StockVaultNavHost(
          navController = navController,
          repository = repository,
          modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
      }
    }
  }
}

@Composable
private fun StockVaultNavHost(
  navController: androidx.navigation.NavHostController,
  repository: InventoryRepository,
  modifier: Modifier = Modifier,
) {
  NavHost(
    navController = navController,
    startDestination = StockVaultRoutes.ROUTE_INVENTORY,
    modifier = modifier,
    enterTransition = { fadeIn(animationSpec = tween(180)) },
    exitTransition = { fadeOut(animationSpec = tween(150)) },
    popEnterTransition = { fadeIn(animationSpec = tween(180)) },
    popExitTransition = { fadeOut(animationSpec = tween(150)) },
  ) {
    composable(StockVaultRoutes.ROUTE_INVENTORY) {
      val vm: InventoryViewModel =
        viewModel(factory = StockVaultViewModelFactory(repository = repository))
      InventoryScreen(
        viewModel = vm,
        onNavigateToAdd = { navController.navigate(StockVaultRoutes.itemFormCreate()) },
        onNavigateToDetail = { itemId ->
          navController.navigate(StockVaultRoutes.itemDetail(itemId))
        },
      )
    }

    composable(StockVaultRoutes.ROUTE_DAILY_REPORT) {
      val vm: DailyReportViewModel =
        viewModel(factory = StockVaultViewModelFactory(repository = repository))
      DailyReportScreen(
        viewModel = vm,
        onNavigateToDetail = { itemId ->
          navController.navigate(StockVaultRoutes.itemDetail(itemId))
        },
      )
    }

    composable(
      route = StockVaultRoutes.ROUTE_ITEM_DETAIL,
      arguments = listOf(navArgument("itemId") { type = NavType.LongType }),
      enterTransition = {
        slideIntoContainer(
          towards = AnimatedContentTransitionScope.SlideDirection.Start,
          animationSpec = tween(240),
        ) + fadeIn(tween(180))
      },
      exitTransition = { fadeOut(tween(160)) },
      popEnterTransition = { fadeIn(tween(180)) },
      popExitTransition = {
        slideOutOfContainer(
          towards = AnimatedContentTransitionScope.SlideDirection.End,
          animationSpec = tween(220),
        ) + fadeOut(tween(160))
      },
    ) { backStackEntry ->
      val itemId = backStackEntry.arguments?.getLong("itemId") ?: 0L
      val vm: ItemDetailViewModel =
        viewModel(
          key = "detail_$itemId",
          factory = StockVaultViewModelFactory(repository = repository, itemId = itemId),
        )
      ItemDetailScreen(
        viewModel = vm,
        onNavigateBack = { navController.popBackStack() },
        onNavigateToEdit = { id -> navController.navigate(StockVaultRoutes.itemFormEdit(id)) },
      )
    }

    composable(
      route = StockVaultRoutes.ROUTE_ITEM_FORM,
      arguments =
        listOf(
          navArgument("itemId") {
            type = NavType.LongType
            defaultValue = -1L
          }
        ),
      enterTransition = {
        slideIntoContainer(
          towards = AnimatedContentTransitionScope.SlideDirection.Up,
          animationSpec = tween(240),
        ) + fadeIn(tween(180))
      },
      popExitTransition = {
        slideOutOfContainer(
          towards = AnimatedContentTransitionScope.SlideDirection.Down,
          animationSpec = tween(220),
        ) + fadeOut(tween(160))
      },
    ) { backStackEntry ->
      val rawId = backStackEntry.arguments?.getLong("itemId") ?: -1L
      val editId = if (rawId > 0L) rawId else null
      val vm: ItemFormViewModel =
        viewModel(
          key = "form_${editId ?: "new"}",
          factory = StockVaultViewModelFactory(repository = repository, itemId = editId),
        )
      ItemFormScreen(
        viewModel = vm,
        onNavigateBack = { navController.popBackStack() },
        onSaved = { navController.popBackStack() },
      )
    }
  }
}
