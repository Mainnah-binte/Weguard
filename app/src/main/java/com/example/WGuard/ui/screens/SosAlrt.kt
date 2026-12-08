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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.WGuard.viewmodel.SosViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MySosAlerts(
    navController: NavController,
    sosViewModel: SosViewModel = viewModel()
) {

    val mySosAlerts by
    sosViewModel.mySosAlerts.collectAsState()

    val isLoading by
    sosViewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        sosViewModel.loadMyActiveSosAlerts()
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
                text = "My SOS Alerts",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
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

        } else if (mySosAlerts.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "No active SOS alerts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text = "You are currently safe."
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                item {

                    Text(
                        text = "🚨 Active SOS Alerts",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Resolve an alert when you are safe."
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }


                items(
                    mySosAlerts,
                    key = { it.id }
                ) { alert ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        elevation =
                            CardDefaults.cardElevation(
                                defaultElevation = 5.dp
                            )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Warning,

                                    contentDescription =
                                        "SOS Alert"
                                )

                                Spacer(
                                    modifier =
                                        Modifier.padding(
                                            horizontal = 6.dp
                                        )
                                )

                                Text(
                                    text = "SOS ALERT",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleMedium,

                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            Text(
                                text = alert.message,

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    "Latitude: ${alert.latitude}"
                            )

                            Text(
                                text =
                                    "Longitude: ${alert.longitude}"
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    "Time: ${
                                        formatSosDateTime(
                                            alert.createdAt
                                        )
                                    }"
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Button(
                                onClick = {

                                    sosViewModel
                                        .resolveSosAlert(
                                            alert.id
                                        )
                                },

                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.CheckCircle,

                                    contentDescription =
                                        null
                                )

                                Spacer(
                                    modifier =
                                        Modifier.padding(
                                            horizontal = 4.dp
                                        )
                                )

                                Text(
                                    text = "Resolve SOS"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatSosDateTime(
    milliseconds: Long
): String {

    if (milliseconds == 0L) {
        return "-"
    }

    val formatter =
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        )

    return formatter.format(
        Date(milliseconds)
    )
}