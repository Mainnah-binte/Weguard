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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.data.repository.AdminConnection
import com.example.WGuard.viewmodel.AdminConnectionsViewModel

@Composable
fun ManageGuardians(
    navController: NavController,
    viewModel: AdminConnectionsViewModel =
        viewModel()
) {

    val connections by
    viewModel.connections.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()

    var searchQuery by remember {
        mutableStateOf("")
    }

    var connectionToRemove by remember {
        mutableStateOf<AdminConnection?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.loadConnections()
    }

    val filteredConnections =
        connections.filter { connection ->

            val query =
                searchQuery.trim().lowercase()

            query.isEmpty() ||
                    connection.userName
                        .lowercase()
                        .contains(query) ||
                    connection.userEmail
                        .lowercase()
                        .contains(query) ||
                    connection.connectedUserName
                        .lowercase()
                        .contains(query) ||
                    connection.connectedUserEmail
                        .lowercase()
                        .contains(query)
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Manage Connections",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "${connections.size} connection(s)",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(
                onClick = {
                    viewModel.loadConnections()
                }
            ) {

                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh"
                )
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = {

                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = {

                if (searchQuery.isNotEmpty()) {

                    IconButton(
                        onClick = {
                            searchQuery = ""
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            label = {
                Text("Search connections")
            },
            placeholder = {
                Text("Name or email")
            }
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        errorMessage?.let { error ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = error,
                        modifier = Modifier.weight(1f),
                        color =
                            MaterialTheme.colorScheme
                                .onErrorContainer
                    )

                    TextButton(
                        onClick = {
                            viewModel.clearError()
                        }
                    ) {

                        Text("Dismiss")
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

        if (isLoading && connections.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                CircularProgressIndicator()

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Loading connections..."
                )
            }

        } else if (filteredConnections.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 50.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text =
                        if (searchQuery.isNotEmpty())
                            "No connections found"
                        else
                            "No connections available",
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text =
                        if (searchQuery.isNotEmpty())
                            "Try a different name or email"
                        else
                            "Connected users will appear here",
                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = filteredConnections,
                    key = {
                        it.id
                    }
                ) { connection ->

                    AdminConnectionCard(
                        connection = connection,
                        onRemove = {
                            connectionToRemove =
                                connection
                        }
                    )
                }
            }
        }
    }

    connectionToRemove?.let { connection ->

        AlertDialog(
            onDismissRequest = {
                connectionToRemove = null
            },

            title = {
                Text("Remove Connection?")
            },

            text = {
                Text(
                    "Are you sure you want to remove the " +
                            "connection between " +
                            "${connection.userName} and " +
                            "${connection.connectedUserName}?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.removeConnection(
                            connection.id
                        )

                        connectionToRemove = null
                    }
                ) {

                    Text(
                        text = "Remove",
                        color =
                            MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        connectionToRemove = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminConnectionCard(
    connection: AdminConnection,
    onRemove: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {

            Text(
                text = "User",
                style =
                    MaterialTheme.typography.labelMedium
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = connection.userName,
                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(
                text = connection.userEmail,
                style =
                    MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(
                text = "Connected Person",
                style =
                    MaterialTheme.typography.labelMedium
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = connection.connectedUserName,
                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(
                text = connection.connectedUserEmail,
                style =
                    MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Status: ${connection.status}",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    modifier =
                        Modifier.weight(1f)
                )

                if (
                    connection.status.equals(
                        "accepted",
                        ignoreCase = true
                    )
                ) {

                    TextButton(
                        onClick = onRemove
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Delete,
                            contentDescription =
                                "Remove connection",
                            modifier =
                                Modifier.size(18.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.size(4.dp)
                        )

                        Text("Remove")
                    }
                }
            }
        }
    }
}