package com.example.WGuard.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.ConnectionViewModel

@Composable
fun PendingRequests(
    navController: NavController,
    connectionViewModel: ConnectionViewModel =
        viewModel()
) {

    val pendingRequests by connectionViewModel
        .pendingRequests
        .collectAsState()

    val isLoading by connectionViewModel
        .isLoading
        .collectAsState()

    LaunchedEffect(Unit) {

        connectionViewModel.loadPendingRequests()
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

            IconButton(
                onClick = {
                    navController.popBackStack()
                }
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Pending Requests",
                style = MaterialTheme.typography.headlineSmall
            )
        }


        Spacer(
            modifier = Modifier.height(20.dp)
        )


        if (isLoading) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                CircularProgressIndicator()
            }

        } else if (pendingRequests.isEmpty()) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "No pending requests"
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(pendingRequests) { request ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = request.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text = request.email,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text = "Relationship: ${request.connection.relationship}",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )


                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Button(
                                    onClick = {

                                        connectionViewModel
                                            .acceptConnection(
                                                request.connection.id
                                            )
                                    },

                                    modifier = Modifier.weight(1f)
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Check,
                                        contentDescription = null
                                    )

                                    Spacer(
                                        modifier = Modifier.padding(
                                            horizontal = 4.dp
                                        )
                                    )

                                    Text(
                                        text = "Accept"
                                    )
                                }

                                OutlinedButton(
                                    onClick = {

                                        connectionViewModel
                                            .rejectConnection(
                                                request.connection.id
                                            )
                                    },

                                    modifier = Modifier.weight(1f)
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Close,
                                        contentDescription = null
                                    )

                                    Spacer(
                                        modifier = Modifier.padding(
                                            horizontal = 4.dp
                                        )
                                    )

                                    Text(
                                        text = "Reject"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}