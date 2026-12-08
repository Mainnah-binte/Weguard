package com.example.WGuard.ui.screens

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.ConnectionViewModel
import com.example.WGuard.viewmodel.SosViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GuardianDashboard(
    navController: NavController,
    connectionViewModel: ConnectionViewModel =
        viewModel(),
    sosViewModel: SosViewModel =
        viewModel()
) {

    val connectedPeople by
    connectionViewModel
        .connectedPeople
        .collectAsState()

    val receivedSosAlerts by
    sosViewModel
        .receivedSosAlerts
        .collectAsState()

    val connectionLoading by
    connectionViewModel
        .isLoading
        .collectAsState()

    val sosLoading by
    sosViewModel
        .isLoading
        .collectAsState()

    val context =
        LocalContext.current

    LaunchedEffect(Unit) {

        connectionViewModel
            .loadConnectedPeople()

        sosViewModel
            .loadReceivedSosAlerts()
    }

    val isLoading =
        connectionLoading || sosLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Row(
            modifier =
                Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {
                    navController.popBackStack()
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ArrowBack,

                    contentDescription =
                        "Back"
                )
            }

            Text(
                text =
                    "Safety Dashboard",

                style =
                    MaterialTheme.typography.headlineSmall,

                fontWeight =
                    FontWeight.Bold
            )
        }

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )

        Text(
            text =
                "People connected to you for safety",

            style =
                MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier =
                Modifier.height(20.dp)
        )

        if (isLoading) {

            Column(
                modifier =
                    Modifier.fillMaxSize(),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                CircularProgressIndicator()
            }

        } else {

            LazyColumn(
                modifier =
                    Modifier.fillMaxSize(),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                if (receivedSosAlerts.isNotEmpty()) {

                    item {

                        Text(
                            text =
                                "🚨 Active SOS Alerts",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleLarge,

                            fontWeight =
                                FontWeight.Bold
                        )
                    }

                    items(
                        receivedSosAlerts,
                        key = {
                            it.id
                        }
                    ) { alert ->

                        Card(
                            modifier =
                                Modifier.fillMaxWidth(),

                            elevation =
                                CardDefaults
                                    .cardElevation(
                                        defaultElevation =
                                            6.dp
                                    )
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(16.dp)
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
                                        text =
                                            "SOS ALERT",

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
                                    text =
                                        "From: ${alert.userName}",

                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        alert.message
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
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
                                        Modifier.height(12.dp)
                                )

                                Button(
                                    onClick = {

                                        Toast.makeText(
                                            context,

                                            "Location: ${alert.latitude}, ${alert.longitude}",

                                            Toast.LENGTH_LONG
                                        ).show()
                                    },

                                    modifier =
                                        Modifier.fillMaxWidth()
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.LocationOn,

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
                                        text =
                                            "View Location"
                                    )
                                }
                            }
                        }
                    }

                    item {

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Text(
                            text =
                                "Connected People",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleLarge,

                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }

                if (connectedPeople.isEmpty()) {

                    item {

                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = 40.dp
                                    ),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Security,

                                contentDescription =
                                    null
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Text(
                                text =
                                    "No connected people yet",

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )
                        }
                    }

                } else {

                    items(
                        connectedPeople,
                        key = {
                            it.connection.id
                        }
                    ) { person ->

                        Card(
                            modifier =
                                Modifier.fillMaxWidth(),

                            elevation =
                                CardDefaults
                                    .cardElevation(
                                        defaultElevation =
                                            4.dp
                                    )
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text =
                                        person.name,

                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleMedium,

                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        person.email,

                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyMedium
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        "Relationship: ${person.connection.relationship}",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyMedium
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )

                                Button(
                                    onClick = {

                                        val connectedUserId =
                                            person.connection
                                                .fromUserId

                                        navController.navigate(
                                            "liveLocationView/${person.connection.fromUserId}/${Uri.encode(person.name)}"
                                        )
                                    },

                                    modifier =
                                        Modifier.fillMaxWidth()
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.LocationOn,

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
                                        text =
                                            "View Live Location"
                                    )
                                }


                                Spacer(
                                    modifier =
                                        Modifier.height(8.dp)
                                )

                                OutlinedButton(
                                    onClick = {

                                        navController.navigate(
                                            "managePermissions/${person.connection.id}"
                                        )
                                    },

                                    modifier =
                                        Modifier.fillMaxWidth()
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Security,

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
                                        text =
                                            "Manage Permissions"
                                    )
                                }


                                Spacer(
                                    modifier =
                                        Modifier.height(8.dp)
                                )

                                OutlinedButton(
                                    onClick = {

                                        connectionViewModel
                                            .removeConnection(
                                                person.connection.id
                                            )
                                    },

                                    modifier =
                                        Modifier.fillMaxWidth()
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Delete,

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
                                        text =
                                            "Remove Connection"
                                    )
                                }
                            }
                        }
                    }
                }

                item {

                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )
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