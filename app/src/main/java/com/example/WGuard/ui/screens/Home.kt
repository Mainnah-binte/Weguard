package com.example.WGuard.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.viewmodel.NotificationViewModel
import com.example.WGuard.viewmodel.SosViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@SuppressLint("UnspecifiedRegisterReceiverFlag")
@Composable
fun Home(
    navController: NavController,
    sosViewModel: SosViewModel = viewModel(),
    notificationViewModel: NotificationViewModel = viewModel()
) {
    val context = LocalContext.current
    var userName by remember { mutableStateOf("User") }
    val notifications by notificationViewModel.notifications.collectAsState()

    LaunchedEffect(Unit) {
        notificationViewModel.loadNotifications()
    }

    val sosCreated by sosViewModel.sosCreated.collectAsState()
    val sosLoading by sosViewModel.isLoading.collectAsState()
    val sosError by sosViewModel.errorMessage.collectAsState()
    val emergencyResult by sosViewModel.emergencyResult.collectAsState()

    val currentUser =
        FirebaseAuth.getInstance().currentUser

    val fusedLocationClient =
        remember {
            LocationServices.getFusedLocationProviderClient(context)
        }

    fun startSos() {

        val fineGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {

            sendSosWithCurrentLocation(
                fusedLocationClient = fusedLocationClient,
                context = context,
                sosViewModel = sosViewModel
            )

        } else {

            Toast.makeText(
                context,
                "Location permission is required to send SOS",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val smsReceiver = remember {

        object : BroadcastReceiver() {

            override fun onReceive(
                receiverContext: Context,
                intent: Intent
            ) {

                if (
                    intent.action !=
                    "com.example.WGuard.SMS_SENT"
                ) {
                    return
                }

                val phone =
                    intent.getStringExtra("phone")
                        ?: "unknown"

                when (resultCode) {

                    Activity.RESULT_OK -> {

                        Toast.makeText(
                            receiverContext,
                            "SOS SMS sent to $phone",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    SmsManager.RESULT_ERROR_GENERIC_FAILURE -> {

                        Toast.makeText(
                            receiverContext,
                            "SMS failed: generic failure ($phone)",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    SmsManager.RESULT_ERROR_NO_SERVICE -> {

                        Toast.makeText(
                            receiverContext,
                            "SMS failed: no mobile service ($phone)",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    SmsManager.RESULT_ERROR_NULL_PDU -> {

                        Toast.makeText(
                            receiverContext,
                            "SMS failed: invalid message ($phone)",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    SmsManager.RESULT_ERROR_RADIO_OFF -> {

                        Toast.makeText(
                            receiverContext,
                            "SMS failed: mobile network is off",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    else -> {

                        Toast.makeText(
                            receiverContext,
                            "SMS failed to $phone. Error code: $resultCode",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {

        val filter =
            IntentFilter(
                "com.example.WGuard.SMS_SENT"
            )

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            context.registerReceiver(
                smsReceiver,
                filter,
                Context.RECEIVER_NOT_EXPORTED
            )

        } else {

            @Suppress("DEPRECATION")
            context.registerReceiver(
                smsReceiver,
                filter
            )
        }

        onDispose {

            try {

                context.unregisterReceiver(
                    smsReceiver
                )

            } catch (_: Exception) {
            }
        }
    }

    val emergencyPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {

            val locationFineGranted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            val locationCoarseGranted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            val callGranted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CALL_PHONE
                ) == PackageManager.PERMISSION_GRANTED

            val smsGranted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.SEND_SMS
                ) == PackageManager.PERMISSION_GRANTED

            if (
                locationFineGranted ||
                locationCoarseGranted
            ) {

                if (
                    callGranted &&
                    smsGranted
                ) {

                    startSos()

                } else {

                    Toast.makeText(
                        context,
                        "Call and SMS permissions are required for emergency assistance",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } else {

                Toast.makeText(
                    context,
                    "Location permission is required to send SOS",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    LaunchedEffect(currentUser?.uid) {

        currentUser?.uid?.let { uid ->

            try {

                val document =
                    FirebaseFirestore
                        .getInstance()
                        .collection("users")
                        .document(uid)
                        .get()
                        .await()

                val fullName =
                    document.getString("fullName")

                if (!fullName.isNullOrBlank()) {

                    userName = fullName
                }

            } catch (_: Exception) {

                userName = "User"
            }
        }
    }

    LaunchedEffect(sosCreated) {

        if (sosCreated) {

            Toast.makeText(
                context,
                "SOS alert sent successfully",
                Toast.LENGTH_LONG
            ).show()

            sosViewModel.clearSosCreated()
        }
    }

    LaunchedEffect(sosError) {

        sosError?.let { message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
            ).show()

            sosViewModel.clearError()
        }
    }

    LaunchedEffect(emergencyResult) {

        val result =
            emergencyResult
                ?: return@LaunchedEffect

        val locationLink =
            "https://www.google.com/maps?q=" +
                    "${result.latitude},${result.longitude}"

        val smsMessage =
            "🚨 SOS ALERT\n" +
                    "${result.userName} may need help.\n" +
                    "Current location:\n" +
                    locationLink

        val smsPermissionGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED

        if (
            smsPermissionGranted &&
            result.contactPhones.isNotEmpty()
        ) {

            try {

                val smsManager: SmsManager =
                    if (
                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.S
                    ) {

                        context.getSystemService(
                            SmsManager::class.java
                        )

                    } else {

                        @Suppress("DEPRECATION")
                        SmsManager.getDefault()
                    }

                val smsParts =
                    smsManager.divideMessage(
                        smsMessage
                    )

                result.contactPhones.forEachIndexed {
                        index,
                        rawPhone ->

                    val phone =
                        normalizeBangladeshPhoneNumber(
                            rawPhone
                        )

                    if (phone.isBlank()) {
                        return@forEachIndexed
                    }

                    try {

                        if (smsParts.size == 1) {

                            val sentIntent =
                                Intent(
                                    "com.example.WGuard.SMS_SENT"
                                ).apply {

                                    setPackage(
                                        context.packageName
                                    )

                                    putExtra(
                                        "phone",
                                        phone
                                    )
                                }

                            val sentPendingIntent =
                                PendingIntent.getBroadcast(
                                    context,
                                    8000 + index,
                                    sentIntent,
                                    PendingIntent.FLAG_UPDATE_CURRENT or
                                            PendingIntent.FLAG_IMMUTABLE
                                )

                            if (
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.SEND_SMS
                                ) ==
                                PackageManager.PERMISSION_GRANTED
                            ) {

                                smsManager.sendTextMessage(
                                    phone,
                                    null,
                                    smsMessage,
                                    sentPendingIntent,
                                    null
                                )
                            }

                        } else {

                            val sentIntents =
                                ArrayList<PendingIntent>()

                            smsParts.forEachIndexed {
                                    partIndex,
                                    _ ->

                                val partIntent =
                                    Intent(
                                        "com.example.WGuard.SMS_SENT"
                                    ).apply {

                                        setPackage(
                                            context.packageName
                                        )

                                        putExtra(
                                            "phone",
                                            phone
                                        )

                                        putExtra(
                                            "part",
                                            partIndex + 1
                                        )

                                        putExtra(
                                            "total",
                                            smsParts.size
                                        )
                                    }

                                sentIntents.add(
                                    PendingIntent.getBroadcast(
                                        context,
                                        9000 +
                                                index * 100 +
                                                partIndex,
                                        partIntent,
                                        PendingIntent.FLAG_UPDATE_CURRENT or
                                                PendingIntent.FLAG_IMMUTABLE
                                    )
                                )
                            }

                            if (
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.SEND_SMS
                                ) ==
                                PackageManager.PERMISSION_GRANTED
                            ) {

                                smsManager.sendMultipartTextMessage(
                                    phone,
                                    null,
                                    smsParts,
                                    sentIntents,
                                    null
                                )
                            }
                        }

                    } catch (_: SecurityException) {

                        Toast.makeText(
                            context,
                            "SMS permission was denied for $phone",
                            Toast.LENGTH_LONG
                        ).show()

                    } catch (_: Exception) {

                        Toast.makeText(
                            context,
                            "Unable to send SMS to $phone",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            } catch (_: SecurityException) {

                Toast.makeText(
                    context,
                    "SMS permission was denied",
                    Toast.LENGTH_LONG
                ).show()

            } catch (_: Exception) {

                Toast.makeText(
                    context,
                    "SOS saved, but SMS could not be sent",
                    Toast.LENGTH_LONG
                ).show()
            }

        } else if (!smsPermissionGranted) {

            Toast.makeText(
                context,
                "SMS permission is not granted",
                Toast.LENGTH_LONG
            ).show()

        } else {

            Toast.makeText(
                context,
                "No SOS contact phone number found",
                Toast.LENGTH_LONG
            ).show()
        }

        val callPermissionGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED

        val primaryPhone =
            result.primaryContactPhone
                ?.trim()
                ?.takeIf {
                    it.isNotBlank()
                }

        if (
            callPermissionGranted &&
            !primaryPhone.isNullOrBlank()
        ) {

            try {

                val normalizedPhone =
                    normalizeBangladeshPhoneNumber(
                        primaryPhone
                    )

                val callIntent =
                    Intent(
                        Intent.ACTION_CALL,
                        Uri.parse(
                            "tel:$normalizedPhone"
                        )
                    )

                if (
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CALL_PHONE
                    ) ==
                    PackageManager.PERMISSION_GRANTED
                ) {

                    context.startActivity(
                        callIntent
                    )
                }

            } catch (_: SecurityException) {

                Toast.makeText(
                    context,
                    "Call permission was denied",
                    Toast.LENGTH_LONG
                ).show()

            } catch (_: Exception) {

                Toast.makeText(
                    context,
                    "Unable to make emergency call",
                    Toast.LENGTH_LONG
                ).show()
            }

        } else if (primaryPhone.isNullOrBlank()) {

            Toast.makeText(
                context,
                "No Primary Emergency Contact is set. Please set one from Trusted Contacts.",
                Toast.LENGTH_LONG
            ).show()
        }

        if (result.contactPhones.isEmpty()) {

            Toast.makeText(
                context,
                "SOS sent, but no SOS contact has a phone number",
                Toast.LENGTH_LONG
            ).show()
        }

        sosViewModel.clearEmergencyResult()
    }

    LazyColumn(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp),

        contentPadding =
            androidx.compose.foundation.layout.PaddingValues(
                top = 16.dp,
                bottom = 16.dp
            )
    ) {

        item {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column {

                    Text(
                        text = "Hello!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = userName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                IconButton(
                    onClick = {

                        navController.navigate(
                            "profile"
                        )
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Person,

                        contentDescription =
                            "Profile",

                        modifier =
                            Modifier.size(30.dp)
                    )
                }
            }
        }

        item {

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(20.dp),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 5.dp
                    )
            ) {

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(20.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Shield,

                            contentDescription =
                                "Emergency",

                            modifier =
                                Modifier.size(32.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(10.dp)
                        )

                        Text(
                            text = "NEED HELP?",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Emergency assistance",

                        fontSize = 15.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Button(
                        onClick = {

                            val fineGranted =
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) ==
                                        PackageManager.PERMISSION_GRANTED

                            val coarseGranted =
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) ==
                                        PackageManager.PERMISSION_GRANTED

                            val callGranted =
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CALL_PHONE
                                ) ==
                                        PackageManager.PERMISSION_GRANTED

                            val smsGranted =
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.SEND_SMS
                                ) ==
                                        PackageManager.PERMISSION_GRANTED

                            if (
                                (fineGranted ||
                                        coarseGranted) &&
                                callGranted &&
                                smsGranted
                            ) {

                                startSos()

                            } else {

                                val permissions =
                                    mutableListOf<String>()

                                if (
                                    !fineGranted &&
                                    !coarseGranted
                                ) {

                                    permissions.add(
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )

                                    permissions.add(
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                }

                                if (!callGranted) {

                                    permissions.add(
                                        Manifest.permission.CALL_PHONE
                                    )
                                }

                                if (!smsGranted) {

                                    permissions.add(
                                        Manifest.permission.SEND_SMS
                                    )
                                }

                                if (
                                    permissions.isNotEmpty()
                                ) {

                                    emergencyPermissionLauncher
                                        .launch(
                                            permissions.toTypedArray()
                                        )

                                } else {

                                    startSos()
                                }
                            }
                        },

                        enabled = !sosLoading,

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(52.dp),

                        shape =
                            RoundedCornerShape(14.dp)
                    ) {

                        Text(
                            text =
                                if (sosLoading)
                                    "Sending..."
                                else
                                    "SOS",

                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                FeatureCard(
                    title = "My\nLocation",

                    icon =
                        Icons.Default.LocationOn,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "location"
                        )
                    }
                )

                FeatureCard(
                    title = "Search\nLocation",

                    icon =
                        Icons.Default.Search,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "searchLocation"
                        )
                    }
                )
            }
        }

        item {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                FeatureCard(
                    title = "Trusted\nContacts",

                    icon =
                        Icons.Default.Group,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "trustedContacts"
                        )
                    }
                )

                FeatureCard(
                    title = "Connected\nContact",

                    icon =
                        Icons.Default.Person,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "guardianDashboard"
                        )
                    }
                )
            }
        }

        item {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                FeatureCard(
                    title = "Fake\nCall",

                    icon =
                        Icons.Default.Phone,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "fakeCall"
                        )
                    }
                )

                FeatureCard(
                    title = "Nearby",

                    icon =
                        Icons.Default.NearMe,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "nearby"
                        )
                    }
                )
            }
        }

        item {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                FeatureCard(
                    title = "Emergency\nHelpline",

                    icon =
                        Icons.Default.Call,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "helpline"
                        )
                    }
                )

                FeatureCard(
                    title = "Report Unsafe\nPlace",

                    icon =
                        Icons.Default.Warning,

                    modifier =
                        Modifier.weight(1f),

                    onClick = {

                        navController.navigate(
                            "reportUnsafePlace"
                        )
                    }
                )
            }
        }

        item {

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(16.dp),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
            ) {

                androidx.compose.material3.OutlinedButton(
                    onClick = {

                        navController.navigate(
                            "mySosAlerts"
                        )
                    },

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(70.dp),

                    shape =
                        RoundedCornerShape(16.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Shield,

                        contentDescription =
                            "My SOS Alerts"
                    )

                    Spacer(
                        modifier =
                            Modifier.width(12.dp)
                    )

                    Column(
                        horizontalAlignment =
                            Alignment.Start
                    ) {

                        Text(
                            text =
                                "My SOS Alerts",

                            fontWeight =
                                FontWeight.Bold,

                            fontSize = 16.sp
                        )

                        Text(
                            text =
                                "Manage active SOS alerts",

                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item {

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(16.dp),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
            ) {

                androidx.compose.material3.OutlinedButton(
                    onClick = {

                        navController.navigate(
                            "sosHistory"
                        )
                    },

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(70.dp),

                    shape =
                        RoundedCornerShape(16.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.History,

                        contentDescription =
                            "SOS History"
                    )

                    Spacer(
                        modifier =
                            Modifier.width(12.dp)
                    )

                    Column(
                        horizontalAlignment =
                            Alignment.Start
                    ) {

                        Text(
                            text =
                                "SOS History",

                            fontWeight =
                                FontWeight.Bold,

                            fontSize = 16.sp
                        )

                        Text(
                            text =
                                "View your resolved SOS alerts",

                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item {

            Spacer(
                modifier =
                    Modifier.height(8.dp)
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

private fun sendSosWithCurrentLocation(
    fusedLocationClient:
    FusedLocationProviderClient,
    context: Context,
    sosViewModel: SosViewModel
) {

    fusedLocationClient.lastLocation
        .addOnSuccessListener { location ->

            if (location != null) {

                sosViewModel.createSosAlert(
                    latitude =
                        location.latitude,

                    longitude =
                        location.longitude
                )

            } else {

                Toast.makeText(
                    context,
                    "Unable to detect current location. Please turn on GPS and try again.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        .addOnFailureListener {

            Toast.makeText(
                context,
                "Failed to get current location",
                Toast.LENGTH_LONG
            ).show()
        }
}

@Composable
private fun FeatureCard(
    title: String,
    icon:
    androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
    ) {
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(105.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}