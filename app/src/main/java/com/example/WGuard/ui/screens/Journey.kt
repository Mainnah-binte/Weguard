package com.example.WGuard.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.WGuard.JourneyAlarmScheduler
import com.example.WGuard.viewmodel.ActiveJourneyViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@SuppressLint("NonObservableLocale")
@Composable
fun Journey(
    navController: NavController
) {

    val context =
        androidx.compose.ui.platform.LocalContext.current

    val journeyViewModel =
        remember {
            ActiveJourneyViewModel()
        }

    val activeJourney by
    journeyViewModel.activeJourney.collectAsState()

    val isLoading by
    journeyViewModel.isLoading.collectAsState()

    val errorMessage by
    journeyViewModel.errorMessage.collectAsState()

    val fusedLocationClient =
        remember {
            LocationServices
                .getFusedLocationProviderClient(context)
        }

    var fromLocation by remember {
        mutableStateOf("")
    }

    var fromLatitude by remember {
        mutableStateOf<Double?>(null)
    }

    var fromLongitude by remember {
        mutableStateOf<Double?>(null)
    }

    var destination by remember {
        mutableStateOf("")
    }

    var destinationLatitude by remember {
        mutableStateOf<Double?>(null)
    }

    var destinationLongitude by remember {
        mutableStateOf<Double?>(null)
    }

    var selectedArrivalTime by remember {
        mutableLongStateOf(
            System.currentTimeMillis() +
                    45 * 60 * 1000L
        )
    }

    var journeyStarted by remember {
        mutableStateOf(false)
    }

    var journeyOverdue by remember {
        mutableStateOf(false)
    }

    var showSafetyDialog by remember {
        mutableStateOf(false)
    }

    var showNeedHelpDialog by remember {
        mutableStateOf(false)
    }

    var remainingTime by remember {
        mutableLongStateOf(0L)
    }

    var graceRemainingTime by remember {
        mutableLongStateOf(0L)
    }

    var startTime by remember {
        mutableLongStateOf(0L)
    }

    var expectedArrivalTime by remember {
        mutableLongStateOf(0L)
    }

    var gracePeriodEndTime by remember {
        mutableLongStateOf(0L)
    }

    val timeFormatter = remember {
        SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        )
    }

    LaunchedEffect(Unit) {

        journeyViewModel.loadActiveJourney()
    }

    LaunchedEffect(activeJourney) {

        val journey =
            activeJourney ?: return@LaunchedEffect

        fromLocation =
            journey.fromLocation

        fromLatitude =
            journey.fromLatitude

        fromLongitude =
            journey.fromLongitude

        destination =
            journey.destination

        destinationLatitude =
            null

        destinationLongitude =
            null

        selectedArrivalTime =
            journey.expectedArrivalTime

        when (journey.status) {

            "active" -> {

                journeyStarted =
                    true

                journeyOverdue =
                    false

                startTime =
                    journey.startTime

                expectedArrivalTime =
                    journey.expectedArrivalTime

                gracePeriodEndTime =
                    0L

                val remaining =
                    journey.expectedArrivalTime -
                            System.currentTimeMillis()

                remainingTime =
                    remaining.coerceAtLeast(0L)


                if (
                    journey.expectedArrivalTime >
                    System.currentTimeMillis()
                ) {

                    JourneyAlarmScheduler
                        .scheduleOverdueAlarm(
                            context = context,
                            journeyId = journey.id,
                            expectedArrivalTime =
                                journey.expectedArrivalTime
                        )
                }
            }

            "overdue" -> {

                journeyStarted =
                    true

                journeyOverdue =
                    true

                startTime =
                    journey.startTime

                expectedArrivalTime =
                    journey.expectedArrivalTime

                gracePeriodEndTime =
                    journey.gracePeriodEndTime

                val now =
                    System.currentTimeMillis()

                val remaining =
                    journey.gracePeriodEndTime -
                            now

                graceRemainingTime =
                    remaining.coerceAtLeast(0L)


                if (
                    journey.gracePeriodEndTime > 0L &&
                    journey.gracePeriodEndTime <= now
                ) {

                    graceRemainingTime =
                        0L

                    showSafetyDialog =
                        true

                } else if (
                    journey.gracePeriodEndTime > now
                ) {

                    JourneyAlarmScheduler
                        .scheduleGracePeriodAlarm(
                            context = context,
                            journeyId = journey.id,
                            gracePeriodEndTime =
                                journey.gracePeriodEndTime
                        )
                }
            }
        }
    }

    LaunchedEffect(
        journeyOverdue,
        gracePeriodEndTime
    ) {

        if (
            !journeyOverdue ||
            gracePeriodEndTime <= 0L
        ) {

            return@LaunchedEffect
        }

        while (journeyOverdue) {

            val now =
                System.currentTimeMillis()

            val remaining =
                gracePeriodEndTime -
                        now

            if (remaining <= 0L) {

                graceRemainingTime =
                    0L

                showSafetyDialog =
                    true

                break

            } else {

                graceRemainingTime =
                    remaining
            }

            delay(1000L)
        }
    }

    val currentBackStackEntry =
        navController.currentBackStackEntry

    LaunchedEffect(currentBackStackEntry) {

        currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow(
                "selected_location_name",
                ""
            )
            ?.collect { selectedName ->

                if (
                    selectedName.isNotBlank()
                ) {

                    val savedStateHandle =
                        currentBackStackEntry
                            .savedStateHandle

                    destination =
                        selectedName

                    destinationLatitude =
                        savedStateHandle
                            .get<String>(
                                "selected_location_latitude"
                            )
                            ?.toDoubleOrNull()

                    destinationLongitude =
                        savedStateHandle
                            .get<String>(
                                "selected_location_longitude"
                            )
                            ?.toDoubleOrNull()

                    savedStateHandle.remove<String>(
                        "selected_location_name"
                    )

                    savedStateHandle.remove<String>(
                        "selected_location_latitude"
                    )

                    savedStateHandle.remove<String>(
                        "selected_location_longitude"
                    )
                }
            }
    }

    LaunchedEffect(errorMessage) {

        val message =
            errorMessage

        if (!message.isNullOrBlank()) {

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()

            journeyViewModel.clearError()
        }
    }

    LaunchedEffect(
        journeyStarted,
        journeyOverdue,
        expectedArrivalTime,
        gracePeriodEndTime
    ) {

        while (journeyStarted) {

            val now =
                System.currentTimeMillis()

            if (!journeyOverdue) {

                val remaining =
                    (
                            expectedArrivalTime -
                                    now
                            ).coerceAtLeast(0L)

                remainingTime =
                    remaining

                if (
                    expectedArrivalTime > 0L &&
                    now >= expectedArrivalTime
                ) {

                    journeyOverdue =
                        true

                    val graceEnd =
                        now +
                                5 * 60 * 1000L

                    gracePeriodEndTime =
                        graceEnd

                    activeJourney?.id?.let { journeyId ->

                        JourneyAlarmScheduler
                            .scheduleGracePeriodAlarm(
                                context = context,
                                journeyId = journeyId,
                                gracePeriodEndTime =
                                    graceEnd
                            )

                        journeyViewModel.markOverdue(
                            journeyId =
                                journeyId,
                            gracePeriodEndTime =
                                graceEnd
                        )
                    }
                }

            } else {

                val grace =
                    (
                            gracePeriodEndTime -
                                    now
                            ).coerceAtLeast(0L)

                graceRemainingTime =
                    grace

                if (
                    gracePeriodEndTime > 0L &&
                    now >= gracePeriodEndTime
                ) {

                    graceRemainingTime =
                        0L

                    showSafetyDialog =
                        true

                    break
                }
            }

            delay(1000L)
        }
    }
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts
                .RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[
                    Manifest.permission.ACCESS_FINE_LOCATION
                ] == true ||
                        permissions[
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ] == true

            if (granted) {

                getCurrentLocation(
                    fusedLocationClient =
                        fusedLocationClient,

                    onLocationReceived = { location ->

                        fromLatitude =
                            location.latitude

                        fromLongitude =
                            location.longitude

                        fromLocation =
                            "Current Location"

                        Toast.makeText(
                            context,
                            "Starting location updated",
                            Toast.LENGTH_SHORT
                        ).show()
                    },

                    onFailed = {

                        Toast.makeText(
                            context,
                            "Unable to get current location",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )

            } else {

                Toast.makeText(
                    context,
                    "Location permission denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    fun useCurrentLocation() {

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

        if (
            !fineGranted &&
            !coarseGranted
        ) {

            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )

            return
        }

        getCurrentLocation(
            fusedLocationClient =
                fusedLocationClient,

            onLocationReceived = { location ->

                fromLatitude =
                    location.latitude

                fromLongitude =
                    location.longitude

                fromLocation =
                    "Current Location"

                Toast.makeText(
                    context,
                    "Starting location updated",
                    Toast.LENGTH_SHORT
                ).show()
            },

            onFailed = {

                Toast.makeText(
                    context,
                    "Unable to get current location",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
    fun showArrivalTimePicker() {

        val calendar =
            Calendar.getInstance()

        calendar.timeInMillis =
            selectedArrivalTime

        TimePickerDialog(
            context,

            { _, hourOfDay, minute ->

                val selectedCalendar =
                    Calendar.getInstance()

                selectedCalendar.set(
                    Calendar.HOUR_OF_DAY,
                    hourOfDay
                )

                selectedCalendar.set(
                    Calendar.MINUTE,
                    minute
                )

                selectedCalendar.set(
                    Calendar.SECOND,
                    0
                )

                selectedCalendar.set(
                    Calendar.MILLISECOND,
                    0
                )

                selectedArrivalTime =
                    selectedCalendar.timeInMillis
            },

            calendar.get(
                Calendar.HOUR_OF_DAY
            ),

            calendar.get(
                Calendar.MINUTE
            ),

            false
        ).show()
    }

    fun swapLocations() {

        val oldFromLocation =
            fromLocation

        val oldFromLatitude =
            fromLatitude

        val oldFromLongitude =
            fromLongitude

        fromLocation =
            destination

        fromLatitude =
            destinationLatitude

        fromLongitude =
            destinationLongitude

        destination =
            oldFromLocation

        destinationLatitude =
            oldFromLatitude

        destinationLongitude =
            oldFromLongitude
    }

    fun startJourney() {

        if (
            fromLocation.isBlank()
        ) {

            Toast.makeText(
                context,
                "Please enter starting location",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (
            destination.isBlank()
        ) {

            Toast.makeText(
                context,
                "Please choose a destination",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val now =
            System.currentTimeMillis()

        if (
            selectedArrivalTime <= now
        ) {

            Toast.makeText(
                context,
                "Please select a future arrival time",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        startTime =
            now

        expectedArrivalTime =
            selectedArrivalTime

        journeyOverdue =
            false

        journeyStarted =
            true

        journeyViewModel
            .startJourney(
                fromLocation =
                    fromLocation,

                fromLatitude =
                    fromLatitude,

                fromLongitude =
                    fromLongitude,

                destination =
                    destination,

                startTime =
                    now,

                expectedArrivalTime =
                    selectedArrivalTime
            )
    }

    if (journeyStarted) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme
                        .colorScheme
                        .background
                )
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 18.dp
                    ),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.ArrowBack,
                        contentDescription =
                            "Back"
                    )
                }

                Text(
                    text = "Journey",
                    fontSize = 24.sp,
                    fontWeight =
                        FontWeight.Bold
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 20.dp
                    )
            ) {

                item {
                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(20.dp),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    if (journeyOverdue)
                                        MaterialTheme
                                            .colorScheme
                                            .errorContainer
                                    else
                                        MaterialTheme
                                            .colorScheme
                                            .primaryContainer
                            )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.LocationOn,

                                contentDescription =
                                    null,

                                modifier =
                                    Modifier.size(40.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Text(
                                text =
                                    if (journeyOverdue)
                                        "Journey Overdue"
                                    else
                                        "Journey in Progress",

                                fontSize = 20.sp,

                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Text(
                                text =
                                    if (journeyOverdue)
                                        formatDuration(
                                            graceRemainingTime
                                        )
                                    else
                                        formatDuration(
                                            remainingTime
                                        ),

                                fontSize = 42.sp,

                                fontWeight =
                                    FontWeight.Bold
                            )

                            Text(
                                text =
                                    if (journeyOverdue)
                                        "Grace time remaining"
                                    else
                                        "Time remaining"
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )
                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(16.dp)
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {

                            Text(
                                text =
                                    "Journey Details",

                                fontSize = 18.sp,

                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.LocationOn,

                                    contentDescription =
                                        null
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Column {

                                    Text(
                                        text = "From",
                                        fontSize = 12.sp
                                    )

                                    Text(
                                        text =
                                            fromLocation,

                                        fontWeight =
                                            FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.ArrowForward,

                                    contentDescription =
                                        null
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Column {

                                    Text(
                                        text =
                                            "Destination",

                                        fontSize = 12.sp
                                    )

                                    Text(
                                        text =
                                            destination,

                                        fontWeight =
                                            FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Divider()

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Text(
                                text =
                                    "Expected arrival: ${
                                        timeFormatter.format(
                                            Date(
                                                expectedArrivalTime
                                            )
                                        )
                                    }",

                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )
                    Text(
                        text =
                            "Extend Journey",

                        fontSize = 18.sp,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        listOf(
                            10,
                            20,
                            30
                        ).forEach { minutes ->

                            OutlinedButton(
                                onClick = {

                                    val journeyId =
                                        activeJourney?.id
                                            ?: return@OutlinedButton

                                    JourneyAlarmScheduler
                                        .cancelAllJourneyAlarms(
                                            context,
                                            journeyId
                                        )

                                    val newArrival =
                                        expectedArrivalTime +
                                                minutes *
                                                60 *
                                                1000L

                                    expectedArrivalTime =
                                        newArrival

                                    selectedArrivalTime =
                                        newArrival

                                    journeyOverdue =
                                        false

                                    gracePeriodEndTime =
                                        0L

                                    journeyViewModel
                                        .extendJourney(
                                            journeyId =
                                                journeyId,

                                            newExpectedArrivalTime =
                                                newArrival
                                        )

                                    JourneyAlarmScheduler
                                        .scheduleOverdueAlarm(
                                            context =
                                                context,

                                            journeyId =
                                                journeyId,

                                            expectedArrivalTime =
                                                newArrival
                                        )
                                },

                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    "+${minutes}m"
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(24.dp)
                    )

                    Button(
                        onClick = {

                            activeJourney?.id?.let { id ->

                                JourneyAlarmScheduler
                                    .cancelAllJourneyAlarms(
                                        context,
                                        id
                                    )

                                journeyViewModel
                                    .completeJourney(
                                        id
                                    )

                                journeyStarted =
                                    false

                                journeyOverdue =
                                    false

                                showSafetyDialog =
                                    false

                                showNeedHelpDialog =
                                    false
                            }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        shape =
                            RoundedCornerShape(14.dp)
                    ) {

                        Text(
                            text =
                                "End Journey",

                            fontSize = 16.sp
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(30.dp)
                    )
                }
            }
        }

        if (showSafetyDialog) {

            AlertDialog(
                onDismissRequest = {

                },

                title = {

                    Text(
                        "Are you safe?"
                    )
                },

                text = {

                    Text(
                        "Your journey is overdue. Please confirm your safety."
                    )
                },

                confirmButton = {

                    Button(
                        onClick = {

                            showSafetyDialog =
                                false

                            activeJourney?.id?.let { id ->

                                JourneyAlarmScheduler
                                    .cancelAllJourneyAlarms(
                                        context,
                                        id
                                    )

                                journeyViewModel
                                    .completeJourney(
                                        id
                                    )
                            }

                            journeyStarted =
                                false

                            journeyOverdue =
                                false

                            gracePeriodEndTime =
                                0L

                            graceRemainingTime =
                                0L
                        }
                    ) {

                        Text(
                            "I'M SAFE"
                        )
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {

                            showSafetyDialog =
                                false

                            showNeedHelpDialog =
                                true
                        }
                    ) {

                        Text(
                            "NEED HELP"
                        )
                    }
                }
            )
        }

        if (showNeedHelpDialog) {

            AlertDialog(
                onDismissRequest = {

                    showNeedHelpDialog =
                        false
                },

                title = {

                    Text(
                        "Need Help?"
                    )
                },

                text = {

                    Text(
                        "Your connected contacts can be notified that you may need assistance."
                    )
                },

                confirmButton = {

                    Button(
                        onClick = {

                            showNeedHelpDialog =
                                false

                            activeJourney?.id?.let { id ->

                                journeyViewModel
                                    .sendNeedHelp(
                                        journeyId =
                                            id
                                    ) { success ->

                                        if (success) {

                                            Toast.makeText(
                                                context,
                                                "Help request sent",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                        } else {

                                            Toast.makeText(
                                                context,
                                                "Failed to send help request",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                            }
                        }
                    ) {

                        Text(
                            "OK"
                        )
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {

                            showNeedHelpDialog =
                                false
                        }
                    ) {

                        Text(
                            "CANCEL"
                        )
                    }
                }
            )
        }

        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme
                    .colorScheme
                    .background
            )
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 18.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {
                    navController.popBackStack()
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ArrowBack,

                    contentDescription =
                        "Back"
                )
            }

            Text(
                text = "Journey",

                fontSize = 24.sp,

                fontWeight =
                    FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 20.dp
                )
        ) {

            item {

                Text(
                    text =
                        "Start your journey",

                    fontSize = 28.sp,

                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Text(
                    text =
                        "Set your destination and expected arrival time.",

                    fontSize = 14.sp,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                Spacer(
                    modifier =
                        Modifier.height(24.dp)
                )
                Text(
                    text = "From",

                    fontSize = 14.sp,

                    fontWeight =
                        FontWeight.SemiBold
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    OutlinedTextField(
                        value =
                            fromLocation,

                        onValueChange = {

                            fromLocation =
                                it

                            fromLatitude =
                                null

                            fromLongitude =
                                null
                        },

                        modifier =
                            Modifier.weight(1f),

                        placeholder = {

                            Text(
                                "Enter starting location"
                            )
                        },

                        singleLine = true,

                        shape =
                            RoundedCornerShape(12.dp),

                        leadingIcon = {

                            Icon(
                                imageVector =
                                    Icons.Default.LocationOn,

                                contentDescription =
                                    null
                            )
                        }
                    )

                    Spacer(
                        modifier =
                            Modifier.width(4.dp)
                    )

                    IconButton(
                        onClick = {
                            useCurrentLocation()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.MyLocation,

                            contentDescription =
                                "Use current location"
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(18.dp)
                )

                Text(
                    text = "Destination",

                    fontSize = 14.sp,

                    fontWeight =
                        FontWeight.SemiBold
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {

                                navController.navigate(
                                    "searchLocation"
                                )
                            },

                        shape =
                            RoundedCornerShape(12.dp),

                        tonalElevation =
                            2.dp
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 16.dp
                                ),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Search,

                                contentDescription =
                                    null
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )

                            Text(
                                text =
                                    destination.ifBlank {
                                        "Choose destination"
                                    },

                                color =
                                    if (
                                        destination.isBlank()
                                    )
                                        MaterialTheme
                                            .colorScheme
                                            .onSurfaceVariant
                                    else
                                        MaterialTheme
                                            .colorScheme
                                            .onSurface,

                                maxLines = 1
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.width(4.dp)
                    )

                    IconButton(
                        onClick = {
                            swapLocations()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.SwapVert,

                            contentDescription =
                                "Swap locations"
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(22.dp)
                )
                Text(
                    text =
                        "Expected Arrival Time",

                    fontSize = 14.sp,

                    fontWeight =
                        FontWeight.SemiBold
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            showArrivalTimePicker()
                        },

                    shape =
                        RoundedCornerShape(12.dp),

                    tonalElevation =
                        2.dp
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 16.dp
                            ),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.AccessTime,

                            contentDescription =
                                "Select arrival time"
                        )

                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )

                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    "Arrival time",

                                fontSize = 12.sp,

                                color =
                                    MaterialTheme
                                        .colorScheme
                                        .onSurfaceVariant
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(2.dp)
                            )

                            Text(
                                text =
                                    timeFormatter.format(
                                        Date(
                                            selectedArrivalTime
                                        )
                                    ),

                                fontSize = 17.sp,

                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }

                        Icon(
                            imageVector =
                                Icons.Default.AccessTime,

                            contentDescription =
                                null
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(24.dp)
                )

                Button(
                    onClick = {
                        startJourney()
                    },

                    enabled =
                        !isLoading,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    shape =
                        RoundedCornerShape(14.dp)
                ) {

                    if (isLoading) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(22.dp),

                            strokeWidth = 2.dp
                        )

                    } else {

                        Text(
                            text =
                                "Start Journey",

                            fontSize = 16.sp,

                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(30.dp)
                )
            }
        }
    }
}
private fun formatDuration(
    milliseconds: Long
): String {

    val totalSeconds =
        milliseconds / 1000L

    val hours =
        totalSeconds / 3600L

    val minutes =
        (
                totalSeconds % 3600L
                ) / 60L

    val seconds =
        totalSeconds % 60L

    return if (hours > 0) {

        String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            hours,
            minutes,
            seconds
        )

    } else {

        String.format(
            Locale.getDefault(),
            "%02d:%02d",
            minutes,
            seconds
        )
    }
}
@Suppress("MissingPermission")
private fun getCurrentLocation(
    fusedLocationClient:
    com.google.android.gms.location
    .FusedLocationProviderClient,

    onLocationReceived:
        (android.location.Location) -> Unit,

    onFailed:
        () -> Unit
) {

    fusedLocationClient
        .getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        )
        .addOnSuccessListener { location ->

            if (location != null) {

                onLocationReceived(
                    location
                )

            } else {

                onFailed()
            }
        }
        .addOnFailureListener {

            onFailed()
        }
}