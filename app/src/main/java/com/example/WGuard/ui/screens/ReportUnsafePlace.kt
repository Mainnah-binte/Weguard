package com.example.WGuard.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.BuildConfig
import com.example.WGuard.viewmodel.UnsafePlaceReportViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.viewinterop.AndroidView

private val REPORT_GEOAPIFY_API_KEY = BuildConfig.GEOAPIFY_API_KEY


private suspend fun reportGeocodeSearch(
    query: String
): Pair<Double, Double>? {

    return withContext(Dispatchers.IO) {

        try {

            val encodedQuery =
                URLEncoder.encode(
                    query,
                    "UTF-8"
                )

            val urlString =
                "https://api.geoapify.com/v1/geocode/search" +
                        "?text=$encodedQuery" +
                        "&limit=1" +
                        "&apiKey=$REPORT_GEOAPIFY_API_KEY"

            val connection =
                URL(urlString)
                    .openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode =
                connection.responseCode

            val responseText =
                if (responseCode in 200..299) {

                    connection.inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }

                } else {

                    connection.errorStream
                        ?.bufferedReader()
                        ?.use {
                            it.readText()
                        }
                        ?: ""
                }

            connection.disconnect()

            if (responseCode !in 200..299) {
                return@withContext null
            }

            val json =
                JSONObject(responseText)

            val features =
                json.optJSONArray("features")

            if (
                features == null ||
                features.length() == 0
            ) {
                return@withContext null
            }

            val feature =
                features.getJSONObject(0)

            val geometry =
                feature.getJSONObject("geometry")

            val coordinates =
                geometry.getJSONArray("coordinates")

            val longitude =
                coordinates.getDouble(0)

            val latitude =
                coordinates.getDouble(1)

            Pair(
                latitude,
                longitude
            )

        } catch (e: Exception) {

            null
        }
    }
}


private suspend fun reportReverseGeocode(
    latitude: Double,
    longitude: Double
): String? {

    return withContext(Dispatchers.IO) {

        try {

            val urlString =
                "https://api.geoapify.com/v1/geocode/reverse" +
                        "?lat=$latitude" +
                        "&lon=$longitude" +
                        "&limit=1" +
                        "&apiKey=$REPORT_GEOAPIFY_API_KEY"

            val connection =
                URL(urlString)
                    .openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode =
                connection.responseCode

            val responseText =
                if (responseCode in 200..299) {

                    connection.inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }

                } else {

                    connection.errorStream
                        ?.bufferedReader()
                        ?.use {
                            it.readText()
                        }
                        ?: ""
                }

            connection.disconnect()

            if (responseCode !in 200..299) {
                return@withContext null
            }

            val json =
                JSONObject(responseText)

            val features =
                json.optJSONArray("features")

            if (
                features == null ||
                features.length() == 0
            ) {
                return@withContext null
            }

            val properties =
                features
                    .getJSONObject(0)
                    .getJSONObject("properties")

            val formatted =
                properties.optString("formatted")

            if (formatted.isNotBlank()) {
                return@withContext formatted
            }

            val city =
                properties.optString("city")

            val state =
                properties.optString("state")

            val country =
                properties.optString("country")

            listOf(
                city,
                state,
                country
            )
                .filter {
                    it.isNotBlank()
                }
                .joinToString(", ")
                .ifBlank {
                    null
                }

        } catch (e: Exception) {

            null
        }
    }
}


private fun createReportMapHtml(
    latitude: Double,
    longitude: Double,
    apiKey: String
): String {

    return """
        <!DOCTYPE html>

        <html>

        <head>

            <meta
                name="viewport"
                content="width=device-width,
                initial-scale=1.0,
                maximum-scale=1.0,
                user-scalable=yes"
            />

            <link
                rel="stylesheet"
                href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.css"
            />

            <script
                src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.js">
            </script>

            <style>

                html,
                body {

                    width: 100%;
                    height: 100%;

                    margin: 0;
                    padding: 0;
                }

                #map {

                    width: 100%;
                    height: 100%;

                    min-height: 260px;
                }

                body {

                    overflow: hidden;
                    background: #eeeeee;
                }

                .leaflet-control-attribution {

                    font-size: 9px;
                }

            </style>

        </head>

        <body>

            <div id="map"></div>

            <script>

                var latitude = $latitude;
                var longitude = $longitude;

                var map =
                    L.map(
                        'map',
                        {
                            zoomControl: true,
                            dragging: true,
                            touchZoom: true,
                            doubleClickZoom: true,
                            scrollWheelZoom: true,
                            boxZoom: true,
                            keyboard: true
                        }
                    );

                map.setView(
                    [
                        latitude,
                        longitude
                    ],
                    16
                );

                var tileUrl =
                    "https://maps.geoapify.com/v1/tile/" +
                    "osm-bright/{z}/{x}/{y}.png" +
                    "?apiKey=$apiKey";

                L.tileLayer(
                    tileUrl,
                    {
                        minZoom: 1,
                        maxZoom: 20,

                        attribution:
                            'Powered by ' +
                            '<a href="https://www.geoapify.com/" target="_blank">' +
                            'Geoapify</a>' +
                            ' | © OpenStreetMap contributors' +
                            ' | © OpenMapTiles'
                    }
                ).addTo(map);

                var marker =
                    L.marker(
                        [
                            latitude,
                            longitude
                        ]
                    ).addTo(map);

                marker.bindPopup(
                    "<b>Reported Location</b>"
                );

                marker.openPopup();

                setTimeout(
                    function() {
                        map.invalidateSize();
                    },
                    500
                );

                setTimeout(
                    function() {
                        map.invalidateSize();
                    },
                    1500
                );

            </script>

        </body>

        </html>
    """.trimIndent()
}


@SuppressLint("MissingPermission")
@Composable
fun ReportUnsafePlace(
    navController: NavController,
    viewModel: UnsafePlaceReportViewModel = viewModel()
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val fusedLocationClient =
        remember {
            LocationServices
                .getFusedLocationProviderClient(context)
        }

    var placeName by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var latitude by remember {
        mutableStateOf<Double?>(null)
    }

    var longitude by remember {
        mutableStateOf<Double?>(null)
    }

    var selectedAddress by remember {
        mutableStateOf<String?>(null)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    var isSearching by remember {
        mutableStateOf(false)
    }

    var isGettingLocation by remember {
        mutableStateOf(false)
    }

    var locationError by remember {
        mutableStateOf<String?>(null)
    }

    var validationError by remember {
        mutableStateOf<String?>(null)
    }

    val isSubmitting by viewModel.isSubmitting.collectAsState()

    val reportSubmitted by
    viewModel.reportSubmitted.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()


    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                isGettingLocation = true
                locationError = null

                fusedLocationClient
                    .getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        CancellationTokenSource()
                            .token
                    )
                    .addOnSuccessListener { location ->

                        if (location != null) {

                            scope.launch {

                                latitude =
                                    location.latitude

                                longitude =
                                    location.longitude

                                val address =
                                    reportReverseGeocode(
                                        location.latitude,
                                        location.longitude
                                    )

                                selectedAddress =
                                    address

                                placeName =
                                    address
                                        ?: "Current Location"

                                isGettingLocation =
                                    false
                            }

                        } else {

                            isGettingLocation =
                                false

                            locationError =
                                "Unable to get current location"
                        }
                    }
                    .addOnFailureListener {

                        isGettingLocation =
                            false

                        locationError =
                            "Unable to get current location"
                    }

            } else {

                locationError =
                    "Location permission is required"
            }
        }


    fun useCurrentLocation() {

        if (
            androidx.core.content.ContextCompat
                .checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) ==
            PackageManager.PERMISSION_GRANTED
        ) {

            isGettingLocation = true
            locationError = null

            fusedLocationClient
                .getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    CancellationTokenSource()
                        .token
                )
                .addOnSuccessListener { location ->

                    if (location != null) {

                        scope.launch {

                            latitude =
                                location.latitude

                            longitude =
                                location.longitude

                            val address =
                                reportReverseGeocode(
                                    location.latitude,
                                    location.longitude
                                )

                            selectedAddress =
                                address

                            placeName =
                                address
                                    ?: "Current Location"

                            isGettingLocation =
                                false
                        }

                    } else {

                        isGettingLocation =
                            false

                        locationError =
                            "Unable to get current location"
                    }
                }
                .addOnFailureListener {

                    isGettingLocation =
                        false

                    locationError =
                        "Unable to get current location"
                }

        } else {

            locationPermissionLauncher.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }


    fun searchLocation() {

        val query =
            searchQuery.trim()

        if (query.isEmpty()) {

            locationError =
                "Please enter a location"

            return
        }

        scope.launch {

            isSearching = true
            locationError = null

            val result =
                reportGeocodeSearch(query)

            if (result == null) {

                isSearching = false

                locationError =
                    "Location not found"

                return@launch
            }

            val (
                resultLatitude,
                resultLongitude
            ) = result

            val address =
                reportReverseGeocode(
                    resultLatitude,
                    resultLongitude
                )

            latitude =
                resultLatitude

            longitude =
                resultLongitude

            selectedAddress =
                address

            placeName =
                address
                    ?: query

            isSearching = false
        }
    }


    fun submitReport() {

        validationError = null

        val selectedLatitude =
            latitude

        val selectedLongitude =
            longitude

        when {

            selectedLatitude == null ||
                    selectedLongitude == null -> {

                validationError =
                    "Please select a location first"
            }

            description.trim().isEmpty() -> {

                validationError =
                    "Please describe why this place is unsafe"
            }

            else -> {

                viewModel.submitReport(
                    placeName =
                        placeName
                            .trim()
                            .ifBlank {
                                selectedAddress
                                    ?: "Reported Location"
                            },
                    description =
                        description.trim(),
                    latitude =
                        selectedLatitude,
                    longitude =
                        selectedLongitude
                )
            }
        }
    }


    LaunchedEffect(reportSubmitted) {

        if (reportSubmitted) {

            Toast.makeText(
                context,
                "Unsafe place report submitted",
                Toast.LENGTH_SHORT
            ).show()

            viewModel.clearSubmitted()

            navController.popBackStack()
        }
    }


    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(16.dp)
    ) {

        Row(
            modifier =
                Modifier.fillMaxWidth(),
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
                text =
                    "Report Unsafe Place",
                style =
                    MaterialTheme.typography.headlineSmall
            )
        }


        Spacer(
            modifier =
                Modifier.height(12.dp)
        )


        Card(
            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(16.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surfaceVariant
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

                Icon(
                    imageVector =
                        Icons.Default.Warning,
                    contentDescription =
                        "Warning",

                    modifier =
                        Modifier.size(30.dp),

                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary
                )

                Spacer(
                    modifier =
                        Modifier.size(12.dp)
                )

                Column {

                    Text(
                        text =
                            "Help keep others safe",
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "Report a place where you experienced or observed a safety concern.",
                        style =
                            MaterialTheme
                                .typography
                                .bodySmall
                    )
                }
            }
        }


        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Text(
            text =
                "Select Location",
            style =
                MaterialTheme.typography.titleMedium,
            fontWeight =
                FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        OutlinedTextField(
            value =
                searchQuery,

            onValueChange = {
                searchQuery = it
                locationError = null
            },

            modifier =
                Modifier.fillMaxWidth(),

            singleLine = true,

            label = {
                Text("Search a place")
            },

            placeholder = {
                Text(
                    "e.g. GEC Circle, Chattogram"
                )
            },

            leadingIcon = {

                Icon(
                    imageVector =
                        Icons.Default.Search,
                    contentDescription =
                        "Search"
                )
            }
        )


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Button(
            onClick = {
                searchLocation()
            },

            modifier =
                Modifier.fillMaxWidth(),

            enabled =
                !isSearching &&
                        !isGettingLocation
        ) {

            if (isSearching) {

                CircularProgressIndicator(
                    modifier =
                        Modifier.size(20.dp),

                    strokeWidth =
                        2.dp
                )

            } else {

                Icon(
                    imageVector =
                        Icons.Default.Search,
                    contentDescription =
                        "Search"
                )

                Spacer(
                    modifier =
                        Modifier.size(8.dp)
                )

                Text("Search Location")
            }
        }


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )

        OutlinedButton(
            onClick = {
                useCurrentLocation()
            },

            modifier =
                Modifier.fillMaxWidth(),

            enabled =
                !isSearching &&
                        !isGettingLocation,

            shape =
                RoundedCornerShape(12.dp)
        ) {

            if (isGettingLocation) {

                CircularProgressIndicator(
                    modifier =
                        Modifier.size(20.dp),

                    strokeWidth =
                        2.dp
                )

            } else {

                Icon(
                    imageVector =
                        Icons.Default.LocationOn,
                    contentDescription =
                        "Current location"
                )
            }

            Spacer(
                modifier =
                    Modifier.size(8.dp)
            )

            Text(
                text =
                    if (isGettingLocation) {
                        "Getting Current Location..."
                    } else {
                        "Use My Current Location"
                    }
            )
        }

        locationError?.let { message ->

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    message,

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

        if (
            latitude != null &&
            longitude != null
        ) {

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(
                            RoundedCornerShape(16.dp)
                        ),

                shape =
                    RoundedCornerShape(16.dp),

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
            ) {

                AndroidView(

                    modifier =
                        Modifier.fillMaxSize(),

                    factory = { ctx ->

                        WebView(ctx).apply {

                            setBackgroundColor(
                                Color.WHITE
                            )

                            settings.apply {

                                javaScriptEnabled =
                                    true

                                domStorageEnabled =
                                    true

                                allowFileAccess =
                                    true

                                allowContentAccess =
                                    true

                                builtInZoomControls =
                                    false

                                displayZoomControls =
                                    false

                                loadWithOverviewMode =
                                    false

                                useWideViewPort =
                                    true

                                javaScriptCanOpenWindowsAutomatically =
                                    true

                                cacheMode =
                                    WebSettings.LOAD_DEFAULT
                            }

                            webViewClient =
                                object :
                                    WebViewClient() {

                                    override fun
                                            onPageFinished(
                                        view: WebView?,
                                        url: String?
                                    ) {

                                        super.onPageFinished(
                                            view,
                                            url
                                        )

                                        view?.evaluateJavascript(
                                            """
                                            if (typeof map !== 'undefined') {
                                                setTimeout(
                                                    function() {
                                                        map.invalidateSize();
                                                    },
                                                    500
                                                );
                                            }
                                            """.trimIndent(),
                                            null
                                        )
                                    }
                                }

                            val html =
                                createReportMapHtml(
                                    latitude =
                                        latitude!!,
                                    longitude =
                                        longitude!!,
                                    apiKey =
                                        REPORT_GEOAPIFY_API_KEY
                                )

                            loadDataWithBaseURL(
                                "https://cdnjs.cloudflare.com/",
                                html,
                                "text/html",
                                "UTF-8",
                                null
                            )
                        }
                    }
                )
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(14.dp)
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(14.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.LocationOn,
                        contentDescription =
                            "Selected location"
                    )

                    Spacer(
                        modifier =
                            Modifier.size(10.dp)
                    )

                    Column {

                        Text(
                            text =
                                "Selected Location",
                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(3.dp)
                        )

                        Text(
                            text =
                                selectedAddress
                                    ?: placeName.ifBlank {
                                        "Location selected"
                                    },

                            style =
                                MaterialTheme
                                    .typography
                                    .bodySmall
                        )
                    }
                }
            }
        }


        Spacer(
            modifier =
                Modifier.height(18.dp)
        )

        Text(
            text =
                "Why is this place unsafe?",
            style =
                MaterialTheme.typography.titleMedium,
            fontWeight =
                FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        OutlinedTextField(
            value =
                description,

            onValueChange = {
                description = it
                validationError = null
            },

            modifier =
                Modifier.fillMaxWidth(),

            minLines = 4,

            label = {
                Text("Describe your experience")
            },

            placeholder = {
                Text(
                    "Example: Poor lighting and frequent harassment at night..."
                )
            }
        )


        validationError?.let { message ->

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    message,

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


        errorMessage?.let { message ->

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    message,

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


        Spacer(
            modifier =
                Modifier.height(18.dp)
        )

        Button(
            onClick = {
                submitReport()
            },

            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(52.dp),

            enabled =
                !isSubmitting,

            shape =
                RoundedCornerShape(14.dp)
        ) {

            if (isSubmitting) {

                CircularProgressIndicator(
                    modifier =
                        Modifier.size(22.dp),

                    strokeWidth =
                        2.dp
                )

            } else {

                Icon(
                    imageVector =
                        Icons.Default.Warning,
                    contentDescription =
                        "Submit report"
                )

                Spacer(
                    modifier =
                        Modifier.size(8.dp)
                )

                Text(
                    text =
                        "Submit Report"
                )
            }
        }


        Spacer(
            modifier =
                Modifier.height(24.dp)
        )
    }
}