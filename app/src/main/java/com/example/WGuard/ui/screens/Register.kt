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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import com.example.WGuard.viewmodel.AuthViewModel

@Composable
fun Register(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {

    val context = LocalContext.current

    var fullName by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    val isLoading by
    authViewModel.isLoading.collectAsState()

    val errorMessage by
    authViewModel.errorMessage.collectAsState()

    val registerSuccess by
    authViewModel.registerSuccess.collectAsState()


    LaunchedEffect(registerSuccess) {

        if (registerSuccess) {

            Toast.makeText(
                context,
                "Registration successful. Please login.",
                Toast.LENGTH_SHORT
            ).show()

            navController.navigate("login") {

                popUpTo("register") {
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
                .align(Alignment.TopStart)
                .padding(
                    start = 12.dp,
                    top = 12.dp
                )
        ) {

            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back"
            )
        }


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 80.dp,
                    bottom = 24.dp
                )
                .verticalScroll(
                    rememberScrollState()
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.weguard_logo
                ),
                contentDescription = "WeGuard Logo",
                modifier = Modifier.size(95.dp)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Create Account",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Join WeGuard and stay connected",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            OutlinedTextField(
                value = fullName,

                onValueChange = {
                    fullName = it
                },

                label = {
                    Text("Full Name")
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null
                    )
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = RoundedCornerShape(14.dp)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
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
                modifier = Modifier.height(12.dp)
            )

            OutlinedTextField(
                value = phone,

                onValueChange = {
                    phone = it
                },

                label = {
                    Text("Phone Number")
                },

                placeholder = {
                    Text("01XXXXXXXXX")
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null
                    )
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = RoundedCornerShape(14.dp)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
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

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            OutlinedTextField(
                value = confirmPassword,

                onValueChange = {
                    confirmPassword = it
                },

                label = {
                    Text("Confirm Password")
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
                    if (confirmPasswordVisible) {

                        VisualTransformation.None

                    } else {

                        PasswordVisualTransformation()
                    },

                trailingIcon = {

                    IconButton(
                        onClick = {
                            confirmPasswordVisible =
                                !confirmPasswordVisible
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (confirmPasswordVisible) {

                                    Icons.Filled.VisibilityOff

                                } else {

                                    Icons.Filled.Visibility
                                },

                            contentDescription =
                                if (confirmPasswordVisible) {

                                    "Hide confirm password"

                                } else {

                                    "Show confirm password"
                                }
                        )
                    }
                }
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp)
                )

            } else {

                Button(
                    onClick = {

                        when {

                            fullName.isBlank() -> {

                                Toast.makeText(
                                    context,
                                    "Please enter your full name",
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

                            phone.isBlank() -> {

                                Toast.makeText(
                                    context,
                                    "Please enter your phone number",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            !isValidBangladeshPhoneNumber(phone) -> {

                                Toast.makeText(
                                    context,
                                    "Please enter a valid phone number",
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

                            confirmPassword.isBlank() -> {

                                Toast.makeText(
                                    context,
                                    "Please confirm your password",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            password != confirmPassword -> {

                                Toast.makeText(
                                    context,
                                    "Passwords do not match",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            else -> {

                                authViewModel.register(
                                    fullName = fullName,
                                    email = email,
                                    phone =
                                        normalizeBangladeshPhoneNumber(
                                            phone
                                        ),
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
                        text = "Create Account",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            TextButton(
                onClick = {
                    navController.popBackStack()
                }
            ) {

                Text(
                    text = "Already have an account? Login"
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }
    }
}

private fun normalizeBangladeshPhoneNumber(
    phone: String
): String {

    val number =
        phone
            .trim()
            .replace(" ", "")
            .replace("-", "")
            .replace("(", "")
            .replace(")", "")

    return when {

        number.startsWith("+880") ->
            number

        number.startsWith("880") ->
            "+$number"

        number.startsWith("01") &&
                number.length == 11 ->
            "+880" + number.substring(1)

        else ->
            number
    }
}

private fun isValidBangladeshPhoneNumber(
    phone: String
): Boolean {

    val number =
        phone
            .trim()
            .replace(" ", "")
            .replace("-", "")
            .replace("(", "")
            .replace(")", "")

    return when {

        number.matches(
            Regex("^01[3-9][0-9]{8}$")
        ) -> true

        number.matches(
            Regex("^8801[3-9][0-9]{8}$")
        ) -> true

        number.matches(
            Regex("^\\+8801[3-9][0-9]{8}$")
        ) -> true

        else ->
            false
    }
}