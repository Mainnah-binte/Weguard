package com.example.WGuard.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.AdminUsersViewModel
import com.example.WGuard.viewmodel.AuthViewModel
import com.example.WGuard.viewmodel.AdminConnectionsViewModel
@Composable
fun AdminDashboard(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    usersViewModel: AdminUsersViewModel = viewModel(),
    connectionsViewModel: AdminConnectionsViewModel = viewModel()
) {
    val users by usersViewModel.users.collectAsState()
    val isLoading by usersViewModel.isLoading.collectAsState()
    val connections by connectionsViewModel.connections.collectAsState()
    val activeConnectionsCount = connections.count {
        it.status.equals("accepted", ignoreCase = true)
    }
    LaunchedEffect(Unit) {
        usersViewModel.loadUsers()
        connectionsViewModel.loadConnections()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Admin Dashboard",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Manage and monitor WeGuard",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AdminStatCard(
                icon = Icons.Default.Group,
                value = if (isLoading) "..." else users.size.toString(),
                label = "Users",
                modifier = Modifier.weight(1f)
            )

            AdminStatCard(
                icon = Icons.Default.Security,
                value = activeConnectionsCount.toString(),
                label = "Connections",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AdminFeatureCard(
                    icon = Icons.Default.Group,
                    title = "Manage Users",
                    description = "View, search and manage registered users",
                    onClick = {
                        navController.navigate("manageUsers")
                    }
                )
            }
            item {
                AdminFeatureCard(
                    icon = Icons.Default.Security,
                    title = "Manage Connections",
                    description = "View and manage connected people",
                    onClick = {
                        navController.navigate("manageGuardians")
                    }
                )
            }

            item {
                AdminFeatureCard(
                    icon = Icons.Default.LocationOn,
                    title = "Manage Unsafe Zones",
                    description = "Add, edit and remove unsafe locations",
                    onClick = {
                        navController.navigate("manageUnsafeZones")
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = {
                        authViewModel.logout()
                        navController.navigate("welcome") {
                            popUpTo(0) {
                                inclusive = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Logout"
                    )

                    Spacer(modifier = Modifier.size(8.dp))

                    Text(text = "Logout")
                }
            }
        }
    }
}
@Composable
private fun AdminStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
@Composable
private fun AdminFeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(36.dp)
            )

            Spacer(modifier = Modifier.size(18.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}