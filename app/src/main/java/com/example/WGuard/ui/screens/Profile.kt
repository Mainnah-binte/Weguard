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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.WGuard.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Profile(
    navController: NavController,
    onThemeChanged: (Boolean) -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {

    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()
    var isDarkMode by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text(
                        text = "Profile"
                    )
                }
            )
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(
                    rememberScrollState()
                ),

            verticalArrangement =
                Arrangement.Top
        ) {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    MaterialTheme.shapes.large,

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme
                                .colorScheme
                                .surface
                    ),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    val imageUrl =
                        profile?.profileImageUrl

                    if (
                        !imageUrl.isNullOrBlank()
                    ) {

                        AsyncImage(
                            model =
                                ImageRequest
                                    .Builder(context)
                                    .data(imageUrl)

                                    .memoryCacheKey(
                                        imageUrl
                                    )

                                    .diskCacheKey(
                                        imageUrl
                                    )

                                    .memoryCachePolicy(
                                        CachePolicy.ENABLED
                                    )

                                    .diskCachePolicy(
                                        CachePolicy.ENABLED
                                    )

                                    .networkCachePolicy(
                                        CachePolicy.ENABLED
                                    )

                                    .crossfade(true)

                                    .build(),

                            contentDescription =
                                "Profile picture",

                            modifier =
                                Modifier
                                    .size(72.dp)
                                    .clip(
                                        CircleShape
                                    ),

                            contentScale =
                                ContentScale.Crop
                        )

                    } else {

                        Surface(
                            modifier =
                                Modifier
                                    .size(72.dp)
                                    .clip(
                                        CircleShape
                                    ),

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
                                    Modifier.padding(
                                        18.dp
                                    ),

                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .onPrimaryContainer
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.size(16.dp)
                    )

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text =
                                profile
                                    ?.fullName
                                    ?.ifBlank {
                                        "User"
                                    }
                                    ?: "User",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            fontWeight =
                                androidx.compose.ui.text.font
                                    .FontWeight
                                    .Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                profile?.email
                                    ?: "",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium,

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            Text(
                text = "Account",

                style =
                    MaterialTheme
                        .typography
                        .titleSmall,

                fontWeight =
                    androidx.compose.ui.text.font
                        .FontWeight
                        .SemiBold,

                color =
                    MaterialTheme
                        .colorScheme
                        .primary,

                modifier =
                    Modifier.padding(
                        horizontal = 4.dp,
                        vertical = 6.dp
                    )
            )

            ProfileItem(
                icon =
                    Icons.Default.Edit,

                title =
                    "Manage Profile",

                subtitle =
                    "Edit your personal information",

                onClick = {

                    navController.navigate(
                        "editProfile"
                    )
                }
            )

            ProfileItem(
                icon =
                    Icons.Default.Group,

                title =
                    "Connected People",

                subtitle =
                    "Manage connected people",

                onClick = {

                    navController.navigate(
                        "guardianDashboard"
                    )
                }
            )

            ProfileItem(
                icon =
                    Icons.Default.Notifications,

                title =
                    "Notifications",

                subtitle =
                    "View your notifications",

                onClick = {

                    navController.navigate(
                        "notifications"
                    )
                }
            )

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            Text(
                text = "Settings",

                style =
                    MaterialTheme
                        .typography
                        .titleSmall,

                fontWeight =
                    androidx.compose.ui.text.font
                        .FontWeight
                        .SemiBold,

                color =
                    MaterialTheme
                        .colorScheme
                        .primary,

                modifier =
                    Modifier.padding(
                        horizontal = 4.dp,
                        vertical = 6.dp
                    )
            )

            Surface(
                modifier =
                    Modifier.fillMaxWidth(),

                onClick = {

                    isDarkMode =
                        !isDarkMode

                    onThemeChanged(
                        isDarkMode
                    )
                },

                color =
                    MaterialTheme
                        .colorScheme
                        .surface
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 12.dp,
                                vertical = 14.dp
                            ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.DarkMode,

                        contentDescription =
                            "Dark mode"
                    )

                    Spacer(
                        modifier =
                            Modifier.size(16.dp)
                    )

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text =
                                "Dark Mode",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge,

                            fontWeight =
                                androidx.compose.ui.text.font
                                    .FontWeight
                                    .Medium
                        )

                        Text(
                            text =
                                "Use dark theme",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodySmall,

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )
                    }

                    Switch(
                        checked =
                            isDarkMode,

                        onCheckedChange = { enabled ->

                            isDarkMode =
                                enabled

                            onThemeChanged(
                                enabled
                            )
                        }
                    )
                }
            }

            HorizontalDivider(
                modifier =
                    Modifier.padding(
                        vertical = 4.dp
                    )
            )

            ProfileItem(
                icon =
                    Icons.Default.Settings,

                title =
                    "App Settings",

                subtitle =
                    "Manage application preferences",

                onClick = {

                    Toast.makeText(
                        context,
                        "App Settings",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

            ProfileItem(
                icon =
                    Icons.Default.Security,

                title =
                    "Privacy & Security",

                subtitle =
                    "Manage privacy and security",

                onClick = {

                    Toast.makeText(
                        context,
                        "Privacy & Security",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

            ProfileItem(
                icon =
                    Icons.Default.HelpCenter,

                title =
                    "Help & Support",

                subtitle =
                    "Get help with WeGuard",

                onClick = {

                    Toast.makeText(
                        context,
                        "Help & Support",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            ProfileItem(
                icon =
                    Icons.Default.Logout,

                title =
                    "Logout",

                subtitle =
                    "Sign out of your account",

                onClick = {

                    FirebaseAuth
                        .getInstance()
                        .signOut()

                    navController.navigate(
                        "roleSelection"
                    ) {

                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )
        }
    }
}

@Composable
private fun ProfileItem(
    icon:
    androidx.compose.ui.graphics.vector.ImageVector,

    title: String,

    subtitle: String,

    onClick: () -> Unit
) {

    Surface(
        modifier =
            Modifier.fillMaxWidth(),

        onClick =
            onClick,

        color =
            MaterialTheme
                .colorScheme
                .surface
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 14.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                imageVector =
                    icon,

                contentDescription =
                    title,

                tint =
                    MaterialTheme
                        .colorScheme
                        .onSurface
            )

            Spacer(
                modifier =
                    Modifier.size(16.dp)
            )

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        title,

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,

                    fontWeight =
                        androidx.compose.ui.text.font
                            .FontWeight
                            .Medium
                )

                Spacer(
                    modifier =
                        Modifier.height(2.dp)
                )

                Text(
                    text =
                        subtitle,

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            Icon(
                imageVector =
                    Icons.Default.ChevronRight,

                contentDescription =
                    null,

                tint =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )
        }
    }
}