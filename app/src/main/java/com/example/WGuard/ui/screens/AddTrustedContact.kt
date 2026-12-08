package com.example.WGuard.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.ConnectionViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTrustedContact(
    navController: NavController,
    connectionViewModel: ConnectionViewModel =
        viewModel()
) {

    val context = androidx.compose.ui.platform.LocalContext.current
    var email by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val relationships = listOf(
        "Mother",
        "Father",
        "Sister",
        "Brother",
        "Friend",
        "Spouse",
        "Other"
    )
    val isLoading by connectionViewModel
        .isLoading
        .collectAsState()

    val errorMessage by connectionViewModel
        .errorMessage
        .collectAsState()

    val connectionAdded by connectionViewModel
        .connectionAdded
        .collectAsState()

    LaunchedEffect(connectionAdded) {

        if (connectionAdded) {
            Toast.makeText(
                context,
                "Trusted contact request sent",
                Toast.LENGTH_SHORT
            ).show()

            connectionViewModel
                .clearConnectionAdded()

            navController.navigate("trustedContacts") {
                popUpTo("trustedContacts") {
                    inclusive = false
                }
            }
        }
    }

    LaunchedEffect(errorMessage) {

        errorMessage?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
            ).show()

            connectionViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Add Trusted Contact"
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = {
                Text(
                    text = "Contact Email"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = relationship,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(
                        text = "Relationship"
                    )
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults
                        .TrailingIcon(
                            expanded = expanded
                        )
                },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                relationships.forEach { item ->
                    DropdownMenuItem(
                        text = {
                            Text(item)
                        },
                        onClick = {
                            relationship = item
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            CircularProgressIndicator()

        } else {
            Button(
                onClick = {
                    if (email.isBlank()) {

                        Toast.makeText(
                            context,
                            "Please enter contact email",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }

                    if (relationship.isBlank()) {

                        Toast.makeText(
                            context,
                            "Please select relationship",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }

                    connectionViewModel.addTrustedContact(
                        email = email,
                        relationship = relationship
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Add Trusted Contact"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Cancel"
            )
        }
    }
}