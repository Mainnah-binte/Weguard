package com.example.WGuard.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.data.model.UnsafePlaceReport
import com.example.WGuard.data.repository.AdminUnsafeZone
import com.example.WGuard.viewmodel.AdminUnsafeZoneViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageUnsafeZones(
    navController: NavController,
    viewModel: AdminUnsafeZoneViewModel = viewModel()
) {

    val zones by viewModel.zones.collectAsState()

    val pendingReports by
    viewModel.pendingReports.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val isReportLoading by
    viewModel.isReportLoading.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()

    var searchQuery by remember {
        mutableStateOf("")
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var zoneToEdit by remember {
        mutableStateOf<AdminUnsafeZone?>(null)
    }

    var zoneToDelete by remember {
        mutableStateOf<AdminUnsafeZone?>(null)
    }


    var reportToApprove by remember {
        mutableStateOf<UnsafePlaceReport?>(null)
    }

    var reportToReject by remember {
        mutableStateOf<UnsafePlaceReport?>(null)
    }


    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }


    val filteredZones =
        zones.filter { zone ->

            val query =
                searchQuery.trim().lowercase()

            query.isEmpty() ||
                    zone.name
                        .lowercase()
                        .contains(query) ||
                    zone.description
                        .lowercase()
                        .contains(query)
        }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Manage Unsafe Zones",
                    style =
                        MaterialTheme.typography.headlineSmall
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text =
                        "${zones.size} unsafe zone(s)",
                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(
                onClick = {
                    viewModel.loadAll()
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Refresh,
                    contentDescription =
                        "Refresh"
                )
            }
        }


        Spacer(
            modifier = Modifier.height(16.dp)
        )

        OutlinedTextField(
            value = searchQuery,

            onValueChange = {
                searchQuery = it
            },

            modifier =
                Modifier.fillMaxWidth(),

            singleLine = true,

            leadingIcon = {

                Icon(
                    imageVector =
                        Icons.Default.Search,
                    contentDescription =
                        "Search"
                )
            },

            trailingIcon = {

                if (searchQuery.isNotEmpty()) {

                    IconButton(
                        onClick = {
                            searchQuery = ""
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Close,
                            contentDescription =
                                "Clear"
                        )
                    }
                }
            },

            label = {
                Text("Search unsafe zones")
            }
        )


        Spacer(
            modifier = Modifier.height(12.dp)
        )

        errorMessage?.let { message ->

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme
                                .colorScheme
                                .errorContainer
                    )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = message,

                        modifier =
                            Modifier.weight(1f),

                        color =
                            MaterialTheme
                                .colorScheme
                                .onErrorContainer
                    )

                    TextButton(
                        onClick = {
                            viewModel.clearError()
                        }
                    ) {
                        Text("Dismiss")
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

        if (
            isLoading &&
            zones.isEmpty() &&
            pendingReports.isEmpty()
        ) {

            Column(
                modifier =
                    Modifier.fillMaxSize(),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                CircularProgressIndicator()

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Text(
                    text =
                        "Loading unsafe zones..."
                )
            }

        } else {

            LazyColumn(
                modifier =
                    Modifier.fillMaxSize(),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                if (pendingReports.isNotEmpty()) {

                    item {

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Warning,

                                contentDescription =
                                    "Pending reports",

                                modifier =
                                    Modifier.size(26.dp),

                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .error
                            )

                            Spacer(
                                modifier =
                                    Modifier.size(8.dp)
                            )

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    text =
                                        "Pending Reports",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleLarge
                                )

                                Text(
                                    text =
                                        "${pendingReports.size} report(s) waiting for review",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodySmall
                                )
                            }
                        }
                    }

                    items(
                        items = pendingReports,
                        key = {
                            "report_${it.id}"
                        }
                    ) { report ->

                        UnsafePlaceReportCard(
                            report = report,

                            isLoading =
                                isReportLoading,

                            onApprove = {
                                reportToApprove =
                                    report
                            },

                            onReject = {
                                reportToReject =
                                    report
                            }
                        )
                    }

                    item {

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                "Unsafe Zones",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleLarge
                        )
                    }
                }

                item {

                    Button(
                        onClick = {
                            showAddDialog = true
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Add,

                            contentDescription =
                                "Add"
                        )

                        Spacer(
                            modifier =
                                Modifier.size(8.dp)
                        )

                        Text(
                            text =
                                "Add Unsafe Zone"
                        )
                    }
                }

                if (filteredZones.isEmpty()) {

                    item {

                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = 24.dp,
                                        bottom = 24.dp
                                    ),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.LocationOn,

                                contentDescription =
                                    null,

                                modifier =
                                    Modifier.size(52.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Text(
                                text =
                                    if (
                                        searchQuery.isEmpty()
                                    ) {
                                        "No unsafe zones found"
                                    } else {
                                        "No matching unsafe zones"
                                    },

                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium
                            )
                        }
                    }

                } else {

                    items(
                        items = filteredZones,
                        key = {
                            "zone_${it.id}"
                        }
                    ) { zone ->

                        UnsafeZoneCard(
                            zone = zone,

                            onEdit = {
                                zoneToEdit = zone
                            },

                            onDelete = {
                                zoneToDelete = zone
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {

        UnsafeZoneDialog(

            title = "Add Unsafe Zone",

            confirmText = "Add",

            onDismiss = {
                showAddDialog = false
            },

            onConfirm = {
                    name,
                    description,
                    latitude,
                    longitude ->

                viewModel.addZone(
                    name = name,
                    description = description,
                    latitude = latitude,
                    longitude = longitude
                )

                showAddDialog = false
            }
        )
    }

    zoneToEdit?.let { zone ->

        UnsafeZoneDialog(

            title = "Edit Unsafe Zone",

            confirmText = "Update",

            existingZone = zone,

            onDismiss = {
                zoneToEdit = null
            },

            onConfirm = {
                    name,
                    description,
                    latitude,
                    longitude ->

                viewModel.updateZone(
                    zoneId = zone.id,
                    name = name,
                    description = description,
                    latitude = latitude,
                    longitude = longitude
                )

                zoneToEdit = null
            }
        )
    }

    zoneToDelete?.let { zone ->

        AlertDialog(

            onDismissRequest = {
                zoneToDelete = null
            },

            title = {
                Text("Delete Unsafe Zone")
            },

            text = {
                Text(
                    "Are you sure you want to delete \"${zone.name}\"?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        viewModel.deleteZone(
                            zone.id
                        )

                        zoneToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        zoneToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    reportToApprove?.let { report ->

        AlertDialog(

            onDismissRequest = {
                reportToApprove = null
            },

            title = {
                Text("Approve Report")
            },

            text = {
                Text(
                    "Approve \"${report.placeName}\" as an unsafe zone?\n\n" +
                            "This location will be added to the unsafe zones list."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        viewModel.approveReport(
                            report.id
                        )

                        reportToApprove = null
                    }
                ) {

                    Text("Approve")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        reportToApprove = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    reportToReject?.let { report ->

        AlertDialog(

            onDismissRequest = {
                reportToReject = null
            },

            title = {
                Text("Reject Report")
            },

            text = {
                Text(
                    "Are you sure you want to reject the report for \"${report.placeName}\"?"
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        viewModel.rejectReport(
                            report.id
                        )

                        reportToReject = null
                    }
                ) {

                    Text("Reject")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        reportToReject = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun UnsafePlaceReportCard(
    report: UnsafePlaceReport,
    isLoading: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
            )
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
        ) {
            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.LocationOn,

                    contentDescription =
                        "Reported location",

                    modifier =
                        Modifier.size(30.dp)
                )

                Spacer(
                    modifier =
                        Modifier.size(10.dp)
                )

                Text(
                    text =
                        report.placeName,

                    modifier =
                        Modifier.weight(1f),

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )
            }


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Text(
                text =
                    "Reported by: ${report.userName}",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )


            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )


            if (report.description.isNotBlank()) {

                Text(
                    text =
                        "Reason:",

                    style =
                        MaterialTheme
                            .typography
                            .labelLarge
                )

                Spacer(
                    modifier =
                        Modifier.height(2.dp)
                )

                Text(
                    text =
                        report.description,

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
            }


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Latitude: ${report.latitude}",

                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )

            Text(
                text =
                    "Longitude: ${report.longitude}",

                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    onClick = onReject,

                    enabled = !isLoading,

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Close,

                        contentDescription =
                            "Reject",

                        modifier =
                            Modifier.size(18.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.size(6.dp)
                    )

                    Text("Reject")
                }


                Button(
                    onClick = onApprove,

                    enabled = !isLoading,

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Check,

                        contentDescription =
                            "Approve",

                        modifier =
                            Modifier.size(18.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.size(6.dp)
                    )

                    Text("Approve")
                }
            }
        }
    }
}

@Composable
private fun UnsafeZoneCard(
    zone: AdminUnsafeZone,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
            )
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.LocationOn,

                    contentDescription =
                        "Unsafe zone",

                    modifier =
                        Modifier.size(32.dp)
                )

                Spacer(
                    modifier =
                        Modifier.size(12.dp)
                )

                Text(
                    text =
                        zone.name,

                    modifier =
                        Modifier.weight(1f),

                    style =
                        MaterialTheme
                            .typography
                            .titleLarge
                )

                IconButton(
                    onClick = onEdit
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Edit,

                        contentDescription =
                            "Edit"
                    )
                }

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Delete,

                        contentDescription =
                            "Delete"
                    )
                }
            }


            if (zone.description.isNotBlank()) {

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    text =
                        zone.description,

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
            }


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            Text(
                text =
                    "Latitude: ${zone.latitude}",

                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )


            Text(
                text =
                    "Longitude: ${zone.longitude}",

                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )
        }
    }
}

@Composable
private fun UnsafeZoneDialog(
    title: String,
    confirmText: String,
    existingZone: AdminUnsafeZone? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        String,
        String,
        Double,
        Double
    ) -> Unit
) {

    var name by remember(existingZone) {
        mutableStateOf(
            existingZone?.name ?: ""
        )
    }

    var description by remember(existingZone) {
        mutableStateOf(
            existingZone?.description ?: ""
        )
    }

    var latitude by remember(existingZone) {
        mutableStateOf(
            existingZone?.latitude?.toString() ?: ""
        )
    }

    var longitude by remember(existingZone) {
        mutableStateOf(
            existingZone?.longitude?.toString() ?: ""
        )
    }

    var validationError by remember {
        mutableStateOf<String?>(null)
    }


    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(title)
        },

        text = {

            Column {

                OutlinedTextField(

                    value = name,

                    onValueChange = {
                        name = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    singleLine = true,

                    label = {
                        Text("Zone name")
                    }
                )


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                OutlinedTextField(

                    value = description,

                    onValueChange = {
                        description = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    label = {
                        Text("Description")
                    }
                )


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                OutlinedTextField(

                    value = latitude,

                    onValueChange = {
                        latitude = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    singleLine = true,

                    label = {
                        Text("Latitude")
                    }
                )


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                OutlinedTextField(

                    value = longitude,

                    onValueChange = {
                        longitude = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    singleLine = true,

                    label = {
                        Text("Longitude")
                    }
                )


                validationError?.let { error ->

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text(
                        text = error,

                        color =
                            MaterialTheme
                                .colorScheme
                                .error,

                        style =
                            MaterialTheme
                                .typography
                                .bodySmall
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                onClick = {

                    val lat =
                        latitude.toDoubleOrNull()

                    val lng =
                        longitude.toDoubleOrNull()


                    when {

                        name.trim().isEmpty() -> {

                            validationError =
                                "Please enter zone name"
                        }


                        lat == null ||
                                lat !in -90.0..90.0 -> {

                            validationError =
                                "Please enter a valid latitude"
                        }


                        lng == null ||
                                lng !in -180.0..180.0 -> {

                            validationError =
                                "Please enter a valid longitude"
                        }


                        else -> {

                            onConfirm(
                                name,
                                description,
                                lat,
                                lng
                            )
                        }
                    }
                }
            ) {

                Text(confirmText)
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}