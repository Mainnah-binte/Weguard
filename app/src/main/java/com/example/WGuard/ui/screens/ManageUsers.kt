package com.example.WGuard.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.data.repository.AdminUser
import com.example.WGuard.viewmodel.AdminUsersViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ManageUsers(
    navController: NavController,
    viewModel: AdminUsersViewModel = viewModel()
) {
    val users by viewModel.users.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var searchText by remember {
        mutableStateOf("")
    }

    var selectedFilter by remember {
        mutableStateOf("All")
    }

    var selectedSort by remember {
        mutableStateOf("Name A–Z")
    }

    var showFilterMenu by remember {
        mutableStateOf(false)
    }

    var showSortMenu by remember {
        mutableStateOf(false)
    }

    var selectedUser by remember {
        mutableStateOf<AdminUser?>(null)
    }

    val currentAdminUid = FirebaseAuth
        .getInstance()
        .currentUser
        ?.uid

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    val displayedUsers = users
        .filter { user ->

            val matchesSearch =
                user.fullName.contains(
                    searchText,
                    ignoreCase = true
                ) ||
                        user.email.contains(
                            searchText,
                            ignoreCase = true
                        )

            val matchesFilter =
                when (selectedFilter) {

                    "Users" ->
                        user.role.equals(
                            "user",
                            ignoreCase = true
                        )

                    "Admins" ->
                        user.role.equals(
                            "admin",
                            ignoreCase = true
                        )

                    else -> true
                }

            matchesSearch && matchesFilter
        }
        .let { list ->

            when (selectedSort) {

                "Name A–Z" ->
                    list.sortedBy {
                        it.fullName.lowercase()
                    }

                "Name Z–A" ->
                    list.sortedByDescending {
                        it.fullName.lowercase()
                    }

                "Email A–Z" ->
                    list.sortedBy {
                        it.email.lowercase()
                    }

                "Email Z–A" ->
                    list.sortedByDescending {
                        it.email.lowercase()
                    }

                else -> list
            }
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
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Spacer(
                modifier = Modifier.size(4.dp)
            )

            Column {

                Text(
                    text = "Manage Users",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "View and manage registered users",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        OutlinedTextField(

            value = searchText,

            onValueChange = {
                searchText = it
            },

            modifier = Modifier.fillMaxWidth(),

            label = {
                Text("Search users")
            },

            placeholder = {
                Text("Name or email")
            },

            leadingIcon = {

                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },

            singleLine = true,

            shape = RoundedCornerShape(14.dp)
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Box(
                modifier = Modifier.weight(1f)
            ) {

                TextButton(
                    onClick = {
                        showFilterMenu = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(
                        modifier = Modifier.size(6.dp)
                    )

                    Text(
                        text = "Filter: $selectedFilter",
                        fontWeight = FontWeight.Medium
                    )
                }

                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = {
                        showFilterMenu = false
                    }
                ) {

                    DropdownMenuItem(

                        text = {
                            Text("All")
                        },

                        onClick = {

                            selectedFilter = "All"
                            showFilterMenu = false
                        }
                    )

                    DropdownMenuItem(

                        text = {
                            Text("Users")
                        },

                        onClick = {

                            selectedFilter = "Users"
                            showFilterMenu = false
                        }
                    )
                }
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {

                TextButton(
                    onClick = {
                        showSortMenu = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(
                        modifier = Modifier.size(6.dp)
                    )

                    Text(
                        text = "Sort",
                        fontWeight = FontWeight.Medium
                    )
                }

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = {
                        showSortMenu = false
                    }
                ) {

                    DropdownMenuItem(

                        text = {
                            Text("Name A–Z")
                        },

                        onClick = {

                            selectedSort = "Name A–Z"
                            showSortMenu = false
                        }
                    )

                    DropdownMenuItem(

                        text = {
                            Text("Name Z–A")
                        },

                        onClick = {

                            selectedSort = "Name Z–A"
                            showSortMenu = false
                        }
                    )

                    DropdownMenuItem(

                        text = {
                            Text("Email A–Z")
                        },

                        onClick = {

                            selectedSort = "Email A–Z"
                            showSortMenu = false
                        }
                    )

                    DropdownMenuItem(

                        text = {
                            Text("Email Z–A")
                        },

                        onClick = {

                            selectedSort = "Email Z–A"
                            showSortMenu = false
                        }
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        if (isLoading) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 30.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                CircularProgressIndicator()

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = "Loading users...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        } else if (errorMessage != null) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 30.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = errorMessage
                        ?: "Something went wrong",

                    color =
                        MaterialTheme.colorScheme.error
                )
            }

        } else if (displayedUsers.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 30.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = when {

                        searchText.isNotBlank() ->
                            "No matching users found"

                        selectedFilter != "All" ->
                            "No $selectedFilter found"

                        else ->
                            "No users found"
                    },

                    style =
                        MaterialTheme.typography.bodyLarge
                )
            }

        } else {

            Text(
                text = "Showing ${displayedUsers.size} of ${users.size} users",

                fontWeight = FontWeight.Bold,

                style =
                    MaterialTheme.typography.titleMedium
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            LazyColumn(

                modifier =
                    Modifier.fillMaxSize(),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = displayedUsers,

                    key = {
                            user -> user.uid
                    }
                ) { user ->

                    UserCard(
                        user = user,

                        isCurrentAdmin =
                            user.uid == currentAdminUid,

                        onDeleteClick = {
                            selectedUser = user
                        }
                    )
                }
            }
        }
    }

    selectedUser?.let { user ->

        AlertDialog(

            onDismissRequest = {
                selectedUser = null
            },

            title = {

                Text(
                    text = "Delete User?"
                )
            },

            text = {

                Text(
                    text =
                        "Are you sure you want to delete " +
                                "${user.fullName.ifBlank { "this user" }}'s " +
                                "user data?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.deleteUser(
                            user.uid
                        )

                        selectedUser = null
                    }
                ) {

                    Text(
                        text = "Delete",
                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        selectedUser = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun UserCard(
    user: AdminUser,
    isCurrentAdmin: Boolean,
    onDeleteClick: () -> Unit
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
            )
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
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme
                            .colorScheme
                            .primary
                            .copy(alpha = 0.12f)
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(

                    text = user.fullName
                        .trim()
                        .firstOrNull()
                        ?.uppercase()
                        ?: "U",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.size(14.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text =
                        user.fullName.ifBlank {
                            "No Name"
                        },

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                Text(

                    text = user.email,

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall
                )

                Spacer(
                    modifier = Modifier.height(7.dp)
                )

                Box(

                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(20.dp)
                        )
                        .background(
                            MaterialTheme
                                .colorScheme
                                .primaryContainer
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        )
                ) {

                    Text(

                        text =
                            user.role
                                .ifBlank { "user" }
                                .replaceFirstChar {
                                    it.uppercase()
                                },

                        style =
                            MaterialTheme
                                .typography
                                .labelSmall,

                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }

            if (!isCurrentAdmin) {

                IconButton(
                    onClick = onDeleteClick
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.Delete,

                        contentDescription =
                            "Delete User",

                        tint =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }

            } else {

                Text(

                    text = "Admin",

                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,

                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    }
}