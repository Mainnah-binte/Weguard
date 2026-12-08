@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.WGuard.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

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

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavController

import com.example.WGuard.BuildConfig
import com.example.WGuard.data.repository.JourneyDetailData
import com.example.WGuard.viewmodel.JourneyDetailViewModel

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val GEOAPIFY_API_KEY = BuildConfig.GEOAPIFY_API_KEY

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun JourneyDetail(
    navController: NavController,
    journeyId: String,
    viewModel: JourneyDetailViewModel =
        viewModel()
) {
    val journey by
    viewModel.journey.collectAsState()
    val isLoading by
    viewModel.isLoading.collectAsState()
    val errorMessage by
    viewModel.errorMessage.collectAsState()

    LaunchedEffect(journeyId) {

        viewModel.loadJourney(
            journeyId
        )
    }


    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        text = "Journey Alert"
                    )
                },

                navigationIcon = {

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
                },

                actions = {

                    IconButton(
                        onClick = {

                            viewModel.refreshJourney(
                                journeyId
                            )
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
            )
        }

    ) { innerPadding ->

        Column(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            when {

                isLoading -> {

                    LoadingJourney()
                }


                errorMessage != null -> {

                    ErrorJourney(
                        message =
                            errorMessage
                                ?: "Something went wrong"
                    )
                }


                journey != null -> {

                    JourneyDetailContent(
                        journey =
                            journey!!
                    )
                }


                else -> {

                    Text(
                        text =
                            "Journey not found",

                        style =
                            MaterialTheme
                                .typography
                                .bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingJourney() {

    Column(

        modifier =
            Modifier
                .fillMaxWidth()
                .height(400.dp),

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
                "Loading journey..."
        )
    }
}

@Composable
private fun ErrorJourney(
    message: String
) {

    Column(

        modifier =
            Modifier
                .fillMaxWidth()
                .height(400.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector =
                Icons.Default.Warning,

            contentDescription =
                null,

            tint =
                MaterialTheme
                    .colorScheme
                    .error
        )

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        Text(
            text =
                message,

            style =
                MaterialTheme
                    .typography
                    .bodyLarge
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun JourneyDetailContent(
    journey: JourneyDetailData
) {

    val startTime =
        formatJourneyTime(
            journey.startTime
        )

    val expectedArrival =
        formatJourneyTime(
            journey.expectedArrivalTime
        )

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .errorContainer
            )
    ) {

        Column(

            modifier =
                Modifier.padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Warning,

                    contentDescription =
                        "Warning",

                    tint =
                        MaterialTheme
                            .colorScheme
                            .error
                )

                Text(
                    text =
                        "Journey Overdue",

                    style =
                        MaterialTheme
                            .typography
                            .titleLarge,

                    fontWeight =
                        androidx.compose.ui.text.font.FontWeight.Bold
                )
            }


            Text(
                text =
                    "${journey.userName}'s journey is overdue.",

                style =
                    MaterialTheme
                        .typography
                        .bodyLarge
            )


            Text(
                text =
                    "They may need assistance.",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )
        }
    }

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(16.dp)
    ) {

        Column(

            modifier =
                Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text =
                    "Person",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium,

                fontWeight =
                    androidx.compose.ui.text.font.FontWeight.Bold
            )


            DetailRow(
                label =
                    "Name",

                value =
                    journey.userName
            )


            DetailRow(
                label =
                    "Status",

                value =
                    formatJourneyStatus(
                        journey.status
                    )
            )
        }
    }

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(16.dp)
    ) {

        Column(

            modifier =
                Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Icon(
                    imageVector =
                        Icons.Default.LocationOn,

                    contentDescription =
                        "Route",

                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary
                )

                Text(
                    text =
                        "Journey Route",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        androidx.compose.ui.text.font.FontWeight.Bold
                )
            }


            DetailRow(
                label =
                    "From",

                value =
                    journey.fromLocation
                        .ifBlank {
                            "Unknown"
                        }
            )


            DetailRow(
                label =
                    "Destination",

                value =
                    journey.destination
                        .ifBlank {
                            "Unknown"
                        }
            )
        }
    }

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(16.dp)
    ) {

        Column(

            modifier =
                Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text =
                    "Journey Time",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium,

                fontWeight =
                    androidx.compose.ui.text.font.FontWeight.Bold
            )


            DetailRow(
                label =
                    "Started",

                value =
                    startTime
            )


            DetailRow(
                label =
                    "Expected Arrival",

                value =
                    expectedArrival
            )


            if (
                journey.gracePeriodEndTime > 0L
            ) {

                DetailRow(
                    label =
                        "Grace Period Ends",

                    value =
                        formatJourneyTime(
                            journey.gracePeriodEndTime
                        )
                )
            }
        }
    }

    LastKnownLocationSection(
        journey =
            journey
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LastKnownLocationSection(
    journey: JourneyDetailData
) {

    val latitude =
        journey.lastLatitude

    val longitude =
        journey.lastLongitude


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(16.dp)
    ) {

        Column(

            modifier =
                Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Icon(
                    imageVector =
                        Icons.Default.LocationOn,

                    contentDescription =
                        "Last location",

                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary
                )

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text =
                            "Last Known Location",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,

                        fontWeight =
                            androidx.compose.ui.text.font.FontWeight.Bold
                    )


                    Text(
                        text =
                            if (
                                journey.isLocationSharing
                            ) {

                                "Live location sharing is active"

                            } else {

                                "Showing the last saved location"
                            },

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
            }


            if (
                latitude != null &&
                longitude != null
            ) {

                Box(

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(
                                RoundedCornerShape(14.dp)
                            )
                ) {

                    AndroidView(

                        modifier =
                            Modifier.fillMaxSize(),

                        factory = { context ->

                            WebView(context).apply {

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

                                    cacheMode =
                                        WebSettings
                                            .LOAD_DEFAULT
                                }


                                webViewClient =
                                    object :
                                        WebViewClient() {

                                        override fun
                                                onPageFinished(
                                            view: WebView?,
                                            url: String?
                                        ) {

                                            super
                                                .onPageFinished(
                                                    view,
                                                    url
                                                )

                                            view?.evaluateJavascript(
                                                """
                                                if (
                                                    typeof updateJourneyLocation === 'function'
                                                ) {
                                                    updateJourneyLocation(
                                                        $latitude,
                                                        $longitude
                                                    );
                                                }
                                                """.trimIndent(),
                                                null
                                            )
                                        }
                                    }


                                loadDataWithBaseURL(

                                    "https://cdnjs.cloudflare.com/",

                                    createJourneyLocationLeafletHtml(
                                        latitude =
                                            latitude,

                                        longitude =
                                            longitude,

                                        apiKey =
                                            GEOAPIFY_API_KEY
                                    ),

                                    "text/html",

                                    "UTF-8",

                                    null
                                )
                            }
                        }
                    )
                }

                Column {

                    Text(
                        text =
                            "Latitude: ${
                                String.format(
                                    Locale.US,
                                    "%.6f",
                                    latitude
                                )
                            }",

                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium
                    )


                    Text(
                        text =
                            "Longitude: ${
                                String.format(
                                    Locale.US,
                                    "%.6f",
                                    longitude
                                )
                            }",

                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium
                    )


                    journey.lastAccuracy?.let {

                        Text(
                            text =
                                "Accuracy: ${
                                    String.format(
                                        Locale.US,
                                        "%.1f",
                                        it
                                    )
                                } m",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )
                    }


                    if (
                        journey.lastLocationUpdatedAt > 0L
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(3.dp)
                        )

                        Text(
                            text =
                                "Last updated: ${
                                    formatJourneyTime(
                                        journey.lastLocationUpdatedAt
                                    )
                                }",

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
                }

            } else {

                Column(

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = 16.dp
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
                            Modifier.size(42.dp),

                        tint =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    Text(
                        text =
                            "Location is not available",

                        style =
                            MaterialTheme
                                .typography
                                .titleSmall
                    )


                    Text(
                        text =
                            "No location has been shared by this person.",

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
            }
        }
    }
}


@Composable
private fun DetailRow(
    label: String,
    value: String
) {

    Column(

        verticalArrangement =
            Arrangement.spacedBy(3.dp)
    ) {

        Text(
            text =
                label,

            style =
                MaterialTheme
                    .typography
                    .labelMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )


        Text(
            text =
                value,

            style =
                MaterialTheme
                    .typography
                    .bodyLarge,

            fontWeight =
                androidx.compose.ui.text.font.FontWeight.Medium
        )
    }
}


private fun formatJourneyStatus(
    status: String
): String {

    if (status.isBlank()) {
        return "Unknown"
    }

    return status
        .replace("_", " ")
        .trim()
        .split(" ")
        .joinToString(" ") { word ->

            word.replaceFirstChar {
                it.uppercase()
            }
        }
}

private fun formatJourneyTime(
    timestamp: Long
): String {

    if (timestamp <= 0L) {
        return "Unknown"
    }


    return try {

        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(
            Date(timestamp)
        )

    } catch (
        e: Exception
    ) {

        "Unknown"
    }
}

private fun createJourneyLocationLeafletHtml(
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

                    min-height: 280px;
                }

                body {

                    overflow: hidden;

                    background: #eeeeee;
                }

                .leaflet-control-attribution {

                    font-size: 8px;
                }

                .location-marker {

                    background: #1976d2;

                    border: 3px solid white;

                    border-radius: 50%;

                    width: 20px;

                    height: 20px;

                    box-shadow:
                        0 2px 6px
                        rgba(0, 0, 0, 0.35);
                }

            </style>

        </head>

        <body>

            <div id="map"></div>

            <script>

                var latitude =
                    $latitude;

                var longitude =
                    $longitude;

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
                    "osm-bright-smooth/{z}/{x}/{y}.png" +
                    "?apiKey=$apiKey";


                L.tileLayer(
                    tileUrl,
                    {
                        minZoom: 1,

                        maxZoom: 20,

                        tileSize: 256,

                        attribution:
                            'Powered by ' +
                            '<a href="https://www.geoapify.com/" target="_blank">' +
                            'Geoapify</a>' +
                            ' | © OpenStreetMap contributors' +
                            ' | © OpenMapTiles'
                    }
                ).addTo(map);

                var locationIcon =
                    L.divIcon(
                        {
                            className: '',

                            html:
                                '<div class="location-marker"></div>',

                            iconSize:
                                [20, 20],

                            iconAnchor:
                                [10, 10],

                            popupAnchor:
                                [0, -10]
                        }
                    );

                var locationMarker =
                    L.marker(
                        [
                            latitude,
                            longitude
                        ],
                        {
                            icon:
                                locationIcon
                        }
                    ).addTo(map);


                locationMarker.bindPopup(
                    "<b>Last Known Location</b><br>" +
                    latitude.toFixed(6) +
                    ", " +
                    longitude.toFixed(6)
                );


                locationMarker.openPopup();

                var locationCircle =
                    L.circle(
                        [
                            latitude,
                            longitude
                        ],
                        {
                            radius: 20,

                            color: '#1976d2',

                            fillColor: '#1976d2',

                            fillOpacity: 0.12
                        }
                    ).addTo(map);

                function updateJourneyLocation(
                    newLatitude,
                    newLongitude
                ) {

                    latitude =
                        newLatitude;

                    longitude =
                        newLongitude;


                    var position =
                        [
                            latitude,
                            longitude
                        ];


                    locationMarker.setLatLng(
                        position
                    );


                    locationMarker.bindPopup(
                        "<b>Last Known Location</b><br>" +
                        latitude.toFixed(6) +
                        ", " +
                        longitude.toFixed(6)
                    );


                    locationCircle.setLatLng(
                        position
                    );


                    map.setView(
                        position,
                        map.getZoom(),
                        {
                            animate: true
                        }
                    );


                    setTimeout(
                        function() {

                            map.invalidateSize();

                        },
                        300
                    );
                }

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