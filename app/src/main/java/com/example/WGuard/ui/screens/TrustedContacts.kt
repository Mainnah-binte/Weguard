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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.WGuard.viewmodel.ConnectionViewModel

@Composable
fun TrustedContacts(
    navController: NavController,
    connectionViewModel: ConnectionViewModel = viewModel()
) {

    val trustedContacts by connectionViewModel
        .trustedContacts
        .collectAsState()

    val pendingRequests by connectionViewModel
        .pendingRequests
        .collectAsState()

    val isLoading by connectionViewModel
        .isLoading
        .collectAsState()

    LaunchedEffect(Unit) {
        connectionViewModel.loadTrustedContacts()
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
                    Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Trusted Contacts",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        if (pendingRequests.isNotEmpty()) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.PersonSearch,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.padding(
                            horizontal = 8.dp
                        )
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            "Pending Requests",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "${pendingRequests.size} request(s) waiting",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Button(
                        onClick = {
                            navController.navigate("pendingRequests")
                        }
                    ) {
                        Text("View")
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                navController.navigate("addTrustedContact")
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Icon(
                Icons.Default.PersonAdd,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.padding(
                    horizontal = 4.dp
                )
            )

            Text("Add Trusted Contact")
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        if (isLoading) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                CircularProgressIndicator()
            }

        }

        else if (trustedContacts.isEmpty()) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    "No trusted contacts yet",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

        }

        else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(trustedContacts) { contact ->

                    val isPrimary =
                        contact.connection
                            .isPrimaryEmergencyContact

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation =
                            CardDefaults.cardElevation(
                                defaultElevation = 4.dp
                            )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                if (
                                    !contact.profileImageUrl
                                        .isNullOrBlank()
                                ) {

                                    AsyncImage(
                                        model =
                                            contact.profileImageUrl,
                                        contentDescription =
                                            "${contact.name} profile picture",
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape),
                                        contentScale =
                                            ContentScale.Crop
                                    )

                                } else {

                                    Surface(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape),
                                        color =
                                            MaterialTheme
                                                .colorScheme
                                                .primaryContainer
                                    ) {

                                        Icon(
                                            imageVector =
                                                Icons.Default.Person,
                                            contentDescription =
                                                "Profile picture",
                                            modifier =
                                                Modifier.padding(14.dp),
                                            tint =
                                                MaterialTheme
                                                    .colorScheme
                                                    .onPrimaryContainer
                                        )
                                    }
                                }

                                Spacer(
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp)
                                )

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        contact.name,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .titleMedium
                                    )

                                    Spacer(
                                        modifier = Modifier.height(2.dp)
                                    )

                                    Text(
                                        contact.email,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .bodyMedium
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.padding(
                                        horizontal = 4.dp
                                    )
                                )

                                Text(
                                    if (
                                        contact.phone.isNotBlank()
                                    ) {
                                        contact.phone
                                    } else {
                                        "Phone number not available"
                                    },
                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                "Relationship: ${contact.connection.relationship}",
                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyMedium
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            if (isPrimary) {

                                Card(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    colors =
                                        CardDefaults.cardColors(
                                            containerColor =
                                                MaterialTheme
                                                    .colorScheme
                                                    .primaryContainer
                                        )
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null
                                        )

                                        Spacer(
                                            modifier = Modifier.padding(
                                                horizontal = 6.dp
                                            )
                                        )

                                        Text(
                                            "Primary Emergency Contact",
                                            style =
                                                MaterialTheme
                                                    .typography
                                                    .titleSmall
                                        )
                                    }
                                }

                            } else {

                                OutlinedButton(
                                    onClick = {

                                        connectionViewModel
                                            .setPrimaryEmergencyContact(
                                                contact.connection.id
                                            )
                                    },
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    enabled =
                                        contact.phone.isNotBlank()
                                ) {

                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null
                                    )

                                    Spacer(
                                        modifier = Modifier.padding(
                                            horizontal = 4.dp
                                        )
                                    )

                                    Text(
                                        if (
                                            contact.phone.isNotBlank()
                                        ) {
                                            "Set as Primary"
                                        } else {
                                            "Phone Number Required"
                                        }
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            OutlinedButton(
                                onClick = {

                                    connectionViewModel
                                        .removeConnection(
                                            contact.connection.id
                                        )
                                },
                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.padding(
                                        horizontal = 4.dp
                                    )
                                )

                                Text("Remove Connection")
                            }
                        }
                    }
                }
            }
        }
    }
}