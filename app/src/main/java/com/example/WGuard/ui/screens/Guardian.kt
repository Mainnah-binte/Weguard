package com.example.WGuard.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.GuardianViewModel

@Composable
fun Guardian(
    navController: NavController,
    guardianViewModel: GuardianViewModel =
        viewModel()
) {

    val context = LocalContext.current
    val guardians by guardianViewModel.guardians.collectAsState()
    val isLoading by guardianViewModel.isLoading.collectAsState()
    val errorMessage by guardianViewModel.errorMessage.collectAsState()

    LaunchedEffect(Unit) {
        guardianViewModel.loadGuardians()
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
        modifier = Modifier.fillMaxSize().padding(20.dp)
    ) {
        Text(text = "My Guardians")

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                navController.navigate(
                    "addGuardian"
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Add Guardian")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                CircularProgressIndicator()
            }

        } else {

            if (guardians.isEmpty()) {

                Text(
                    text = "No guardians added yet."
                )

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = guardians,
                        key = {
                            it["id"] ?: it["email"].orEmpty()
                        }
                    ) { guardian ->

                        GuardianCard(
                            name =
                                guardian["name"]
                                    ?: "Unknown",

                            email =
                                guardian["email"]
                                    ?: "",

                            onRemove = {

                                guardianViewModel
                                    .removeGuardian(
                                        guardian["email"]
                                            ?: ""
                                    )
                            }
                        )
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = {

                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = "Back"
            )
        }
    }
}


@Composable
private fun GuardianCard(
    name: String,
    email: String,
    onRemove: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = name
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = email
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.End
            ) {

                OutlinedButton(
                    onClick = onRemove
                ) {

                    Text(
                        text = "Remove"
                    )
                }
            }
        }
    }
}