package com.example.WGuard.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.R
import com.example.WGuard.viewmodel.AdminViewModel
import com.example.WGuard.viewmodel.AuthViewModel
@Composable
fun AdminLogin(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val isLoading by authViewModel.isLoading.collectAsState()
    val loginSuccess by authViewModel.loginSuccess.collectAsState()
    val authError by authViewModel.errorMessage.collectAsState()
    val isAdmin by adminViewModel.isAdmin.collectAsState()
    val adminLoading by adminViewModel.isLoading.collectAsState()
    val adminError by adminViewModel.errorMessage.collectAsState()

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            adminViewModel.checkAdminRole()
        }
    }

    LaunchedEffect(isAdmin) {

        when (isAdmin) {

            true -> {

                Toast.makeText(
                    context,
                    "Admin login successful",
                    Toast.LENGTH_SHORT
                ).show()

                navController.navigate("adminDashboard") {

                    popUpTo("adminLogin") {
                        inclusive = true
                    }
                }
            }

            false -> {

                Toast.makeText(
                    context,
                    "Access denied. You are not an admin.",
                    Toast.LENGTH_LONG
                ).show()

                authViewModel.logout()
            }
            null -> {

            }
        }
    }
    LaunchedEffect(authError) {

        authError?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
            ).show()

            authViewModel.clearError()
        }
    }

    LaunchedEffect(adminError) {

        adminError?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
            ).show()

            adminViewModel.clearError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {

        IconButton(
            onClick = {
                navController.popBackStack()
            },
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back"
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.weguard_logo),
                contentDescription = "WeGuard Logo",
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Admin Login",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Sign in to the admin dashboard",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Admin Email") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation =
                    if (passwordVisible) {

                        VisualTransformation.None

                    } else {

                        PasswordVisualTransformation()
                    },

                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible =
                                !passwordVisible
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (passwordVisible) {

                                    Icons.Filled.VisibilityOff

                                } else {

                                    Icons.Filled.Visibility
                                },

                            contentDescription =
                                if (passwordVisible) {

                                    "Hide password"

                                } else {

                                    "Show password"
                                }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            if (isLoading || adminLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Button(
                    onClick = {

                        if (email.isBlank()) {

                            Toast.makeText(
                                context,
                                "Please enter your email",
                                Toast.LENGTH_SHORT
                            ).show()

                            return@Button
                        }

                        if (password.isBlank()) {

                            Toast.makeText(
                                context,
                                "Please enter your password",
                                Toast.LENGTH_SHORT
                            ).show()

                            return@Button
                        }

                        authViewModel.login(
                            email = email,
                            password = password
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Login",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}