package com.example.WGuard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.WGuard.data.model.Notification
import com.example.WGuard.viewmodel.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun Notifications(
    navController: NavController,
    viewModel: NotificationViewModel
) {

    val notifications by
    viewModel.notifications.collectAsState()

    val unreadCount by
    viewModel.unreadCount.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val isOperating by
    viewModel.isOperating.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()


    var notificationToDelete by remember {
        mutableStateOf<Notification?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.loadNotifications()
    }


    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    if (unreadCount > 0) {

                        Spacer(
                            modifier = Modifier.height(2.dp)
                        )

                        Text(
                            text = "$unreadCount unread",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(
                    onClick = {

                        if (
                            !isLoading &&
                            !isOperating
                        ) {
                            viewModel.loadNotifications()
                        }
                    },
                    enabled =
                        !isLoading &&
                                !isOperating
                ) {

                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh"
                    )
                }

                if (unreadCount > 0) {

                    IconButton(
                        onClick = {

                            if (!isOperating) {
                                viewModel.markAllAsRead()
                            }
                        },
                        enabled = !isOperating
                    ) {

                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Mark all as read"
                        )
                    }
                }
            }

            if (errorMessage != null) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 4.dp
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )

                        Spacer(
                            modifier = Modifier.size(8.dp)
                        )

                        Text(
                            text =
                                errorMessage
                                    ?: "Something went wrong",
                            modifier = Modifier.weight(1f),
                            color =
                                MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        TextButton(
                            onClick = {
                                viewModel.clearError()
                            }
                        ) {

                            Text(
                                text = "Dismiss"
                            )
                        }
                    }
                }
            }

            if (isLoading) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }

            } else if (notifications.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "No notifications",
                            style =
                                MaterialTheme.typography.titleMedium,
                            fontWeight =
                                FontWeight.SemiBold
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "You're all caught up.",
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        OutlinedButton(
                            onClick = {
                                viewModel.loadNotifications()
                            }
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Refresh,
                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.size(6.dp)
                            )

                            Text(
                                text = "Refresh"
                            )
                        }
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),

                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(
                        items = notifications,
                        key = { notification ->
                            notification.id
                        }
                    ) { notification ->

                        NotificationCard(
                            notification = notification,

                            onClick = {

                                if (!isOperating) {

                                    if (!notification.isRead) {

                                        viewModel.markAsRead(
                                            notification.id
                                        )
                                    }

                                    handleNotificationClick(
                                        notification = notification,
                                        navController = navController
                                    )
                                }
                            },

                            onDelete = {

                                if (!isOperating) {

                                    notificationToDelete =
                                        notification
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    notificationToDelete?.let { notification ->

        AlertDialog(

            onDismissRequest = {

                if (!isOperating) {
                    notificationToDelete = null
                }
            },

            title = {
                Text(
                    text = "Delete notification?"
                )
            },

            text = {
                Text(
                    text =
                        "Are you sure you want to delete this notification?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        if (!isOperating) {

                            viewModel.deleteNotification(
                                notification.id
                            )

                            notificationToDelete = null
                        }
                    }
                ) {

                    Text(
                        text = "Delete"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        if (!isOperating) {
                            notificationToDelete = null
                        }
                    }
                ) {

                    Text(
                        text = "Cancel"
                    )
                }
            }
        )
    }
}

@Composable
private fun NotificationCard(
    notification: Notification,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {

    val containerColor =
        if (!notification.isRead) {

            MaterialTheme
                .colorScheme
                .primaryContainer

        } else {

            MaterialTheme
                .colorScheme
                .surfaceVariant
        }


    Card(

        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = onClick
                ),

        shape =
            RoundedCornerShape(16.dp),

        colors =
            CardDefaults.cardColors(
                containerColor = containerColor
            )
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

            verticalAlignment =
                Alignment.Top
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = notification.title,

                        modifier =
                            Modifier.weight(1f),

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,

                        fontWeight =
                            if (!notification.isRead) {
                                FontWeight.Bold
                            } else {
                                FontWeight.SemiBold
                            },

                        maxLines = 1,

                        overflow =
                            TextOverflow.Ellipsis
                    )

                    if (!notification.isRead) {

                        Spacer(
                            modifier =
                                Modifier.size(8.dp)
                        )

                        Box(

                            modifier =
                                Modifier
                                    .background(
                                        color =
                                            MaterialTheme
                                                .colorScheme
                                                .primary,

                                        shape =
                                            RoundedCornerShape(50)
                                    )
                                    .padding(
                                        horizontal = 8.dp,
                                        vertical = 3.dp
                                    )
                        ) {

                            Text(
                                text = "NEW",

                                style =
                                    MaterialTheme
                                        .typography
                                        .labelSmall,

                                color =
                                    MaterialTheme
                                        .colorScheme
                                        .onPrimary,

                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }
                }


                Spacer(
                    modifier = Modifier.height(6.dp)
                )


                Text(
                    text = notification.message,

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )


                Spacer(
                    modifier = Modifier.height(8.dp)
                )


                Text(
                    text =
                        formatNotificationTime(
                            notification.createdAt
                        ),

                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            IconButton(
                onClick = onDelete
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Delete,

                    contentDescription =
                        "Delete notification",

                    tint =
                        MaterialTheme
                            .colorScheme
                            .error
                )
            }
        }
    }
}

private fun handleNotificationClick(
    notification: Notification,
    navController: NavController
) {

    when (notification.type) {

        "journey_overdue" -> {

            val journeyId =
                notification.relatedId.trim()

            if (journeyId.isNotBlank()) {

                navController.navigate(
                    "journeyDetail/$journeyId"
                ) {

                    popUpTo("home") {
                        saveState = true
                    }

                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        "journey_need_help" -> {

            val journeyId =
                notification.relatedId.trim()

            if (journeyId.isNotBlank()) {

                navController.navigate(
                    "journeyDetail/$journeyId"
                ) {

                    popUpTo("home") {
                        saveState = true
                    }

                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        "sos" -> {

            val alertId =
                notification.relatedId.trim()

            if (alertId.isNotBlank()) {

                navController.navigate(
                    "sosDetail/$alertId"
                ) {

                    popUpTo("home") {
                        saveState = true
                    }

                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        else -> {

        }
    }
}

private fun formatNotificationTime(
    timestamp: Long
): String {

    if (timestamp <= 0L) {
        return "Unknown time"
    }

    return try {

        val formatter =
            SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            )

        formatter.format(
            Date(timestamp)
        )

    } catch (e: Exception) {

        "Unknown time"
    }
}