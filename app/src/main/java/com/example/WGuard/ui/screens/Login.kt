package com.example.WGuard.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import com.example.WGuard.R
import com.example.WGuard.viewmodel.AuthViewModel
@Composable
fun Login(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {

    val context = LocalContext.current

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var showForgotPasswordDialog by remember {
        mutableStateOf(false)
    }

    var resetEmail by remember {
        mutableStateOf("")
    }

    val isLoading by
    authViewModel.isLoading.collectAsState()

    val errorMessage by
    authViewModel.errorMessage.collectAsState()

    val loginSuccess by
    authViewModel.loginSuccess.collectAsState()

    val resetPasswordSuccess by
    authViewModel.resetPasswordSuccess.collectAsState()

    LaunchedEffect(loginSuccess) {

        if (loginSuccess) {

            Toast.makeText(
                context,
                "Login successful",
                Toast.LENGTH_SHORT
            ).show()

            navController.navigate("home") {

                popUpTo("login") {
                    inclusive = true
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

            authViewModel.clearError()
        }
    }

    LaunchedEffect(resetPasswordSuccess) {

        if (resetPasswordSuccess) {

            Toast.makeText(
                context,
                "Password reset email sent successfully",
                Toast.LENGTH_LONG
            ).show()

            showForgotPasswordDialog = false

            authViewModel.clearResetPasswordSuccess()
        }
    }

    if (showForgotPasswordDialog) {

        AlertDialog(

            onDismissRequest = {
                showForgotPasswordDialog = false
            },

            title = {
                Text(
                    text = "Reset Password",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text = "Enter your registered email address. We will send you a password reset link."
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = {
                            resetEmail = it
                        },
                        label = {
                            Text("Email")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        if (resetEmail.isBlank()) {

                            Toast.makeText(
                                context,
                                "Please enter your email",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {

                            authViewModel.resetPassword(
                                resetEmail
                            )
                        }
                    }
                ) {
                    Text("Send")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showForgotPasswordDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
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
            modifier = Modifier
                .padding(
                    start = 12.dp,
                    top = 12.dp
                )
                .align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back"
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 24.dp
                )
                .align(Alignment.Center),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.weguard_logo
                ),
                contentDescription = "WeGuard Logo",
                modifier = Modifier.size(110.dp)
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Text(
                text = "Welcome Back!",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Login to your WeGuard account",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(30.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                },
                label = {
                    Text("Email")
                },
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

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                },
                label = {
                    Text("Password")
                },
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
                            passwordVisible = !passwordVisible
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

            TextButton(
                onClick = {

                    resetEmail = email

                    showForgotPasswordDialog = true
                },
                modifier = Modifier.align(
                    Alignment.End
                )
            ) {

                Text(
                    text = "Forgot Password?"
                )
            }


            Spacer(
                modifier = Modifier.height(8.dp)
            )

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp)
                )

            } else {

                Button(
                    onClick = {

                        when {

                            email.isBlank() &&
                                    password.isBlank() -> {

                                Toast.makeText(
                                    context,
                                    "Please enter email and password",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            email.isBlank() -> {

                                Toast.makeText(
                                    context,
                                    "Please enter your email",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            password.isBlank() -> {

                                Toast.makeText(
                                    context,
                                    "Please enter your password",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            else -> {

                                authViewModel.login(
                                    email = email,
                                    password = password
                                )
                            }
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),

                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(
                        text = "Login",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )

            TextButton(
                onClick = {
                    navController.navigate("register")
                }
            ) {

                Text(
                    text = "Don't have an account? Register"
                )
            }
        }
    }
}