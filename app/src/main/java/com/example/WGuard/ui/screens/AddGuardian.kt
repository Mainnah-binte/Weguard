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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.GuardianViewModel

@Composable
fun AddGuardian(
    navController: NavController,
    guardianViewModel: GuardianViewModel =
        viewModel()
) {

    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val isLoading by guardianViewModel.isLoading.collectAsState()
    val errorMessage by guardianViewModel.errorMessage.collectAsState()
    val guardianAdded by guardianViewModel.guardianAdded.collectAsState()

    LaunchedEffect(guardianAdded) {

        if (guardianAdded) {

            Toast.makeText(
                context,
                "Guardian added successfully",
                Toast.LENGTH_SHORT
            ).show()

            guardianViewModel
                .clearGuardianAdded()

            navController.navigate("guardian") {

                popUpTo("guardian") {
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

            guardianViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Add Guardian"
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = {
                Text(
                    text = "Guardian Name"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = {
                Text(
                    text = "Guardian Email"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {

            CircularProgressIndicator()

        } else {

            Button(
                onClick = {

                    if (name.isBlank()) {

                        Toast.makeText(
                            context,
                            "Please enter guardian name",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }

                    if (email.isBlank()) {

                        Toast.makeText(
                            context,
                            "Please enter guardian email",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@Button
                    }

                    guardianViewModel.addGuardian(
                        name = name,
                        email = email
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Add Guardian"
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