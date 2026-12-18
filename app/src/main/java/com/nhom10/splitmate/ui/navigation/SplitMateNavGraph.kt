package com.nhom10.splitmate.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nhom10.splitmate.ui.screens.addexpense.AddExpenseScreen
import com.nhom10.splitmate.ui.screens.creategroup.CreateGroupScreen
import com.nhom10.splitmate.ui.screens.expensedetail.ExpenseDetailScreen
import com.nhom10.splitmate.ui.screens.groupdetail.GroupDetailScreen
import com.nhom10.splitmate.ui.screens.home.HomeScreen
import com.nhom10.splitmate.ui.screens.members.MembersScreen
import com.nhom10.splitmate.ui.screens.settings.SettingsScreen
import com.nhom10.splitmate.ui.screens.settlement.SettlementScreen
import com.nhom10.splitmate.ui.screens.splash.SplashScreen

@Composable
fun SplitMateNavGraph() {
    val nav = rememberNavController()
    val groupArg = navArgument("groupId") { type = NavType.LongType }
    NavHost(navController = nav, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(onReady = {
                nav.navigate(Screen.Home.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onGroupClick = { nav.navigate(Screen.GroupDetail.create(it)) },
                onCreateGroup = { nav.navigate(Screen.CreateGroup.route) },
                onOpenSettings = { nav.navigate(Screen.Settings.route) },
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { nav.popBackStack() })
        }
        composable(Screen.CreateGroup.route) {
            CreateGroupScreen(
                onBack = { nav.popBackStack() },
                onCreated = { id ->
                    nav.navigate(Screen.GroupDetail.create(id)) {
                        popUpTo(Screen.Home.route)
                    }
                },
            )
        }
        composable(Screen.GroupDetail.route, arguments = listOf(groupArg)) { entry ->
            val groupId = entry.arguments!!.getLong("groupId")
            GroupDetailScreen(
                groupId = groupId,
                onBack = { nav.popBackStack() },
                onAddExpense = { nav.navigate(Screen.AddExpense.create(groupId)) },
                onExpenseClick = { nav.navigate(Screen.ExpenseDetail.create(it)) },
                onOpenSettlement = { nav.navigate(Screen.Settlement.create(groupId)) },
                onOpenMembers = { nav.navigate(Screen.Members.create(groupId)) },
            )
        }
        composable(
            Screen.AddExpense.route,
            arguments = listOf(
                groupArg,
                navArgument("expenseId") { type = NavType.LongType; defaultValue = 0L },
            )
        ) { entry ->
            val groupId = entry.arguments!!.getLong("groupId")
            val expenseId = entry.arguments!!.getLong("expenseId")
            AddExpenseScreen(
                groupId = groupId,
                expenseId = expenseId.takeIf { it > 0 },
                onBack = { nav.popBackStack() },
                onSaved = { savedId ->
                    if (expenseId > 0) {
                        nav.popBackStack()
                    } else {
                        nav.navigate(Screen.ExpenseDetail.create(savedId)) {
                            popUpTo(Screen.GroupDetail.create(groupId))
                        }
                    }
                },
            )
        }
        composable(
            Screen.ExpenseDetail.route,
            arguments = listOf(navArgument("expenseId") { type = NavType.LongType })
        ) { entry ->
            val expenseId = entry.arguments!!.getLong("expenseId")
            ExpenseDetailScreen(
                expenseId = expenseId,
                onBack = { nav.popBackStack() },
                onEdit = { groupId -> nav.navigate(Screen.AddExpense.create(groupId, expenseId)) },
                onDeleted = { nav.popBackStack() },
            )
        }
        composable(Screen.Settlement.route, arguments = listOf(groupArg)) { entry ->
            SettlementScreen(
                groupId = entry.arguments!!.getLong("groupId"),
                onBack = { nav.popBackStack() },
            )
        }
        composable(Screen.Members.route, arguments = listOf(groupArg)) { entry ->
            MembersScreen(
                groupId = entry.arguments!!.getLong("groupId"),
                onBack = { nav.popBackStack() },
            )
        }
    }
}
