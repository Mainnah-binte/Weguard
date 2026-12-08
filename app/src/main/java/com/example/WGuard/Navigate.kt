package com.example.WGuard.ui.navigate

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.WGuard.ui.screens.AddGuardian
import com.example.WGuard.ui.screens.AddTrustedContact
import com.example.WGuard.ui.screens.AdminDashboard
import com.example.WGuard.ui.screens.AdminLogin
import com.example.WGuard.ui.screens.EditProfile
import com.example.WGuard.ui.screens.FakeCall
import com.example.WGuard.ui.screens.FakeCallActive
import com.example.WGuard.ui.screens.GuardianDashboard
import com.example.WGuard.ui.screens.Helpline
import com.example.WGuard.ui.screens.Home
import com.example.WGuard.ui.screens.Journey
import com.example.WGuard.ui.screens.JourneyDetail
import com.example.WGuard.ui.screens.LiveLocationView
import com.example.WGuard.ui.screens.Location
import com.example.WGuard.ui.screens.Login
import com.example.WGuard.ui.screens.ManageGuardians
import com.example.WGuard.ui.screens.ManagePermissions
import com.example.WGuard.ui.screens.ManageUnsafeZones
import com.example.WGuard.ui.screens.ManageUsers
import com.example.WGuard.ui.screens.MySosAlerts
import com.example.WGuard.ui.screens.Nearby
import com.example.WGuard.ui.screens.Notifications
import com.example.WGuard.ui.screens.PendingRequests
import com.example.WGuard.ui.screens.Profile
import com.example.WGuard.ui.screens.Register
import com.example.WGuard.ui.screens.ReportUnsafePlace
import com.example.WGuard.ui.screens.RoleSelection
import com.example.WGuard.ui.screens.SearchLocation
import com.example.WGuard.ui.screens.ShareWithContacts
import com.example.WGuard.ui.screens.SosDetail
import com.example.WGuard.ui.screens.SosHistory
import com.example.WGuard.ui.screens.TrustedContacts
import com.example.WGuard.ui.screens.Welcome

import com.example.WGuard.viewmodel.NotificationViewModel

@Composable
fun Navigate(
    onThemeChanged: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val notificationViewModel: NotificationViewModel = viewModel()
    val unreadCount by notificationViewModel.unreadCount.collectAsState()

    LaunchedEffect(Unit) {
        notificationViewModel
            .loadNotifications()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar =
        currentRoute == "home" ||
                currentRoute ==
                "trustedContacts" ||
                currentRoute ==
                "journey" ||
                currentRoute ==
                "notifications"

    Scaffold(

        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                MainBottomNavigation(
                    navController = navController,
                    currentRoute = currentRoute,
                    unreadCount = unreadCount
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "welcome",
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(

                        if (
                            showBottomBar
                        ) {

                            innerPadding

                        } else {

                            PaddingValues()
                        }
                    )
        ) {
            composable("welcome") {
                Welcome(navController = navController)
            }

            composable("login") {
                Login(navController = navController)
            }

            composable("register") {
                Register(navController = navController)
            }

            composable("home") {
                Home(navController = navController)
            }

            composable("trustedContacts") {
                TrustedContacts(navController = navController)
            }

            composable("journey") {
                Journey(navController = navController)
            }

            composable(
                route = "journeyDetail/{journeyId}",
                arguments =
                    listOf(
                        navArgument(
                            "journeyId"
                        ) {
                            type = NavType.StringType
                        }
                    )
            ) { backStackEntry ->
                val journeyId =
                    backStackEntry
                        .arguments
                        ?.getString(
                            "journeyId"
                        )
                if (
                    !journeyId.isNullOrBlank()
                ) {
                    JourneyDetail(
                        navController = navController,
                        journeyId = journeyId
                    )
                }
            }

            composable("notifications") {
                Notifications(
                    navController = navController,
                    viewModel = notificationViewModel
                )
            }

            composable("location") {
                Location(navController = navController)
            }

            composable("shareWithContacts") {
                ShareWithContacts(navController = navController)
            }

            composable("searchLocation") {
                SearchLocation(navController = navController)
            }

            composable("guardianDashboard") {
                GuardianDashboard(navController = navController)
            }

            composable("addGuardian") {
                AddGuardian(navController = navController)
            }

            composable("addTrustedContact") {
                AddTrustedContact(navController = navController)
            }

            composable("pendingRequests") {
                PendingRequests(navController = navController)
            }

            composable(
                route =
                    "liveLocationView/{userId}/{userName}",
                arguments =
                    listOf(
                        navArgument(
                            "userId"
                        ) {
                            type = NavType.StringType
                        },
                        navArgument(
                            "userName"
                        ) {
                            type = NavType.StringType
                        }
                    )
            ) { backStackEntry ->

                val userId =
                    backStackEntry
                        .arguments
                        ?.getString(
                            "userId"
                        )
                        ?: return@composable

                val userName =
                    backStackEntry
                        .arguments
                        ?.getString(
                            "userName"
                        )
                        ?: ""

                LiveLocationView(
                    navController = navController,
                    userId = userId,
                    userName = userName
                )
            }

            composable(
                route =
                    "managePermissions/{connectionId}",
                arguments =
                    listOf(
                        navArgument(
                            "connectionId"
                        ) {
                            type = NavType.StringType
                        }
                    )
            ) { backStackEntry ->

                val connectionId =
                    backStackEntry
                        .arguments
                        ?.getString(
                            "connectionId"
                        )

                if (
                    connectionId != null
                ) {
                    ManagePermissions(
                        navController = navController,
                        connectionId = connectionId
                    )
                }
            }

            composable("fakeCall") {
                FakeCall(navController = navController)
            }

            composable("fakeCallActive") {
                FakeCallActive(navController = navController)
            }

            composable(
                "profile"
            ) {

                Profile(

                    navController =
                        navController,

                    onThemeChanged = { enabled ->

                        onThemeChanged(
                            enabled
                        )
                    }
                )
            }


            composable(
                "editProfile"
            ) {

                EditProfile(

                    onBack = {
                        navController.popBackStack()
                    }
                )
            }



            composable(
                "mySosAlerts"
            ) {

                MySosAlerts(
                    navController =
                        navController
                )
            }


            composable(
                "sosHistory"
            ) {

                SosHistory(
                    navController =
                        navController
                )
            }



            composable(

                route =
                    "sosDetail/{alertId}",

                arguments =
                    listOf(

                        navArgument(
                            "alertId"
                        ) {

                            type =
                                NavType.StringType
                        }
                    )

            ) { backStackEntry ->

                val alertId =
                    backStackEntry
                        .arguments
                        ?.getString(
                            "alertId"
                        )


                if (
                    !alertId.isNullOrBlank()
                ) {

                    SosDetail(

                        navController =
                            navController,

                        alertId =
                            alertId
                    )
                }
            }



            composable(
                "nearby"
            ) {

                Nearby(
                    navController =
                        navController
                )
            }


            composable(
                "roleSelection"
            ) {

                RoleSelection(
                    navController =
                        navController
                )
            }


            composable(
                "adminLogin"
            ) {

                AdminLogin(
                    navController =
                        navController
                )
            }


            composable(
                "adminDashboard"
            ) {

                AdminDashboard(
                    navController =
                        navController
                )
            }


            composable(
                "manageUsers"
            ) {

                ManageUsers(
                    navController =
                        navController
                )
            }


            composable(
                "manageGuardians"
            ) {

                ManageGuardians(
                    navController =
                        navController
                )
            }


            composable(
                "manageUnsafeZones"
            ) {

                ManageUnsafeZones(
                    navController =
                        navController
                )
            }

            composable("helpline") {
                Helpline(
                    navController = navController
                )
            }

            composable("reportUnsafePlace") {
                ReportUnsafePlace(
                    navController = navController
                )
            }
        }
    }
}


@Composable
private fun MainBottomNavigation(

    navController:
    NavHostController,

    currentRoute:
    String?,

    unreadCount:
    Int
) {

    NavigationBar(

        containerColor =
            MaterialTheme
                .colorScheme
                .surface,

        tonalElevation =
            0.dp

    ) {

        NavigationBarItem(

            selected =
                currentRoute ==
                        "home",

            onClick = {

                navigateToMainScreen(
                    navController =
                        navController,

                    route =
                        "home"
                )
            },

            icon = {

                Icon(

                    imageVector =
                        Icons.Default.Home,

                    contentDescription =
                        "Home"
                )
            },

            label = null,

            colors =
                NavigationBarItemDefaults
                    .colors(

                        selectedIconColor =
                            MaterialTheme
                                .colorScheme
                                .primary,

                        unselectedIconColor =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant,

                        indicatorColor =
                            Color.Transparent
                    )
        )

        NavigationBarItem(

            selected =
                currentRoute ==
                        "trustedContacts",

            onClick = {

                navigateToMainScreen(
                    navController =
                        navController,

                    route =
                        "trustedContacts"
                )
            },

            icon = {

                Icon(

                    imageVector =
                        Icons.Default.People,

                    contentDescription =
                        "Trusted Contacts"
                )
            },

            label = null,

            colors =
                NavigationBarItemDefaults
                    .colors(

                        selectedIconColor =
                            MaterialTheme
                                .colorScheme
                                .primary,

                        unselectedIconColor =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant,

                        indicatorColor =
                            Color.Transparent
                    )
        )

        NavigationBarItem(

            selected =
                currentRoute ==
                        "journey",

            onClick = {

                navigateToMainScreen(
                    navController =
                        navController,

                    route =
                        "journey"
                )
            },

            icon = {

                Icon(

                    imageVector =
                        Icons.Default.AccessTime,

                    contentDescription =
                        "Journey"
                )
            },

            label = null,

            colors =
                NavigationBarItemDefaults
                    .colors(

                        selectedIconColor =
                            MaterialTheme
                                .colorScheme
                                .primary,

                        unselectedIconColor =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant,

                        indicatorColor =
                            Color.Transparent
                    )
        )


        NavigationBarItem(
            selected =
                currentRoute == "notifications",

            onClick = {
                navigateToMainScreen(
                    navController = navController,
                    route = "notifications"
                )
            },

            icon = {

                if (
                    unreadCount > 0
                ) {

                    BadgedBox(

                        badge = {

                            Badge {

                                Text(

                                    text =
                                        if (
                                            unreadCount > 99
                                        ) {

                                            "99+"

                                        } else {

                                            unreadCount
                                                .toString()
                                        }
                                )
                            }
                        }

                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications"
                        )
                    }

                } else {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications"
                    )
                }
            },
            label = null,
            colors =
                NavigationBarItemDefaults
                    .colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = Color.Transparent
                    )
        )
    }
}

private fun navigateToMainScreen(
    navController:
    NavController,
    route:
    String
) {
    navController.navigate(
        route
    ) {
        popUpTo("home") {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}