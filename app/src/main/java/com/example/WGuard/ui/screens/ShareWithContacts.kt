package com.example.WGuard.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.data.repository.ConnectionRepository
import com.example.WGuard.data.repository.TrustedContact
import com.example.WGuard.viewmodel.LiveLocationViewModel


@Composable
fun ShareWithContacts(
    navController: NavController,
    liveLocationViewModel: LiveLocationViewModel = viewModel()
) {

    val repository = remember {
        ConnectionRepository()
    }

    var contacts by remember {
        mutableStateOf<List<TrustedContact>>(emptyList())
    }

    var isLoadingContacts by remember {
        mutableStateOf(true)
    }

    var selectedContacts by remember {
        mutableStateOf(setOf<String>())
    }

    val sharingLoading by
    liveLocationViewModel.isLoading.collectAsState()

    val errorMessage by
    liveLocationViewModel.errorMessage.collectAsState()


    LaunchedEffect(Unit) {

        isLoadingContacts = true

        try {

            contacts =
                repository.getLocationSharingContacts()

        } catch (e: Exception) {

            Toast.makeText(
                navController.context,
                e.message ?: "Failed to load contacts",
                Toast.LENGTH_SHORT
            ).show()

        }

        isLoadingContacts = false
    }


    LaunchedEffect(errorMessage) {

        errorMessage?.let { message ->

            Toast.makeText(
                navController.context,
                message,
                Toast.LENGTH_SHORT
            ).show()

            liveLocationViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {
                    if (!sharingLoading) {
                        navController.popBackStack()
                    }
                },
                enabled = !sharingLoading
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Column(
                modifier = Modifier.padding(start = 4.dp)
            ) {

                Text(
                    text = "Share Live Location",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Select connected people",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )


        if (isLoadingContacts) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }


        } else if (contacts.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier =
                            Modifier.size(50.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "No eligible contacts",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Connect with someone and enable\n"
                                    + "location viewing permission first.",
                        style =
                            MaterialTheme.typography.bodyMedium
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = contacts,
                    key = {
                        it.connection.id
                    }
                ) { contact ->

                    val id =
                        contact.connection.toUserId

                    val isSelected =
                        selectedContacts.contains(id)

                    ConnectedContactItem(
                        name = contact.name,
                        email = contact.email,
                        isSelected = isSelected,
                        onClick = {

                            selectedContacts =
                                if (isSelected) {

                                    selectedContacts - id

                                } else {

                                    selectedContacts + id
                                }
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Button(
                onClick = {

                    liveLocationViewModel.startSharing(
                        receiverIds = selectedContacts
                    )

                    navController.navigate(
                        "location"
                    )

                },
                modifier = Modifier.fillMaxWidth(),
                enabled =
                    selectedContacts.isNotEmpty()
                            && !sharingLoading,
                shape = RoundedCornerShape(14.dp)
            ) {

                if (sharingLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )

                } else {

                    Icon(
                        imageVector =
                            Icons.Default.LocationOn,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.size(8.dp)
                    )

                    Text(
                        text = "Start Live Sharing"
                    )
                }
            }
        }
    }
}


@Composable
private fun ConnectedContactItem(
    name: String,
    email: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(18.dp)
            )
            .clickable(
                onClick = onClick
            ),
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme
                            .primaryContainer
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text =
                        name.firstOrNull()
                            ?.uppercase()
                            ?: "?",
                    fontWeight =
                        FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.size(14.dp)
            )

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text = name,
                    fontWeight =
                        FontWeight.SemiBold
                )

                Spacer(
                    modifier =
                        Modifier.height(3.dp)
                )

                Text(
                    text = email,
                    style =
                        MaterialTheme.typography.bodySmall
                )
            }

            if (isSelected) {

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primary
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Check,
                        contentDescription =
                            "Selected",
                        tint =
                            MaterialTheme.colorScheme.onPrimary
                    )
                }

            } else {

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }
    }
}