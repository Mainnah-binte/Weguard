package com.example.WGuard.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.ConnectionViewModel
@Composable
fun ManagePermissions(
    navController: NavController,
    connectionId: String,
    connectionViewModel: ConnectionViewModel =
        viewModel()
) {

    val context = LocalContext.current

    val connectedPeople by connectionViewModel
        .connectedPeople
        .collectAsState()

    val isLoading by connectionViewModel
        .isLoading
        .collectAsState()

    val person = connectedPeople.firstOrNull {
        it.connection.id == connectionId
    }

    var canViewLocation by remember {
        mutableStateOf(
            person?.connection?.canViewLocation ?: true
        )
    }

    var canViewJourney by remember {
        mutableStateOf(
            person?.connection?.canViewJourney ?: true
        )
    }

    var receiveSOS by remember {
        mutableStateOf(
            person?.connection?.receiveSOS ?: true
        )
    }

    var receiveSafetyAlert by remember {
        mutableStateOf(
            person?.connection?.receiveSafetyAlert ?: true
        )
    }
    LaunchedEffect(Unit) {

        connectionViewModel.loadConnectedPeople()
    }
    LaunchedEffect(person) {

        person?.let {

            canViewLocation =
                it.connection.canViewLocation

            canViewJourney =
                it.connection.canViewJourney

            receiveSOS =
                it.connection.receiveSOS

            receiveSafetyAlert =
                it.connection.receiveSafetyAlert
        }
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
                text = "Manage Permissions",
                style = MaterialTheme.typography.headlineSmall
            )
        }


        Spacer(
            modifier = Modifier.height(20.dp)
        )


        if (isLoading && person == null) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement.Center
            ) {

                CircularProgressIndicator()
            }

        } else if (person == null) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement.Center
            ) {

                Text(
                    text = "Connection not found"
                )
            }

        } else {

            Text(
                text = person.name,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = person.email,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            PermissionRow(
                title = "View Location",
                description =
                    "Allow this person to view your location",

                checked = canViewLocation,

                onCheckedChange = {
                    canViewLocation = it
                }
            )

            PermissionRow(
                title = "View Journey",
                description =
                    "Allow this person to view your journey",

                checked = canViewJourney,

                onCheckedChange = {
                    canViewJourney = it
                }
            )

            PermissionRow(
                title = "Receive SOS",
                description =
                    "Send SOS alerts to this person",

                checked = receiveSOS,

                onCheckedChange = {
                    receiveSOS = it
                }
            )

            PermissionRow(
                title = "Receive Safety Alerts",
                description =
                    "Send safety alerts to this person",

                checked = receiveSafetyAlert,

                onCheckedChange = {
                    receiveSafetyAlert = it
                }
            )


            Spacer(
                modifier = Modifier.height(24.dp)
            )


            Button(
                onClick = {

                    connectionViewModel.updatePermissions(
                        connectionId = connectionId,
                        canViewLocation =
                            canViewLocation,
                        canViewJourney =
                            canViewJourney,
                        receiveSOS =
                            receiveSOS,
                        receiveSafetyAlert =
                            receiveSafetyAlert
                    )

                    Toast.makeText(
                        context,
                        "Permissions updated",
                        Toast.LENGTH_SHORT
                    ).show()

                    navController.popBackStack()
                },

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Save Permissions"
                )
            }
        }
    }
}


@Composable
private fun PermissionRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleMedium
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = description,
                style =
                    MaterialTheme.typography.bodySmall
            )
        }


        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}