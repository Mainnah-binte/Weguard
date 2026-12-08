package com.example.WGuard.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.WGuard.BuildConfig
import com.example.WGuard.data.model.SosAlert
import com.example.WGuard.viewmodel.SosDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val GEOAPIFY_API_KEY =
    BuildConfig.GEOAPIFY_API_KEY


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosDetail(
    navController: NavController,
    alertId: String,
    viewModel: SosDetailViewModel =
        viewModel()
) {

    val sosAlert by
    viewModel.sosAlert.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val isResolving by
    viewModel.isResolving.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()

    val resolveSuccess by
    viewModel.resolveSuccess.collectAsState()


    LaunchedEffect(alertId) {

        viewModel.loadSosAlert(
            alertId
        )
    }


    LaunchedEffect(resolveSuccess) {

        if (resolveSuccess) {

            viewModel.clearResolveSuccess()
        }
    }


    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        text = "SOS Alert"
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

                            viewModel.loadSosAlert(
                                alertId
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

        Box(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(
                        horizontal = 16.dp
                    ),

            contentAlignment =
                Alignment.TopCenter
        ) {

            when {

                isLoading -> {

                    Box(
                        modifier =
                            Modifier.fillMaxSize(),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator()
                    }
                }


                errorMessage != null -> {

                    ErrorContent(

                        message =
                            errorMessage
                                ?: "Something went wrong",

                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }


                sosAlert != null -> {

                    SosDetailContent(

                        alert =
                            sosAlert!!,

                        isResolving =
                            isResolving,

                        onResolve = {

                            viewModel.resolveSos(
                                alertId
                            )
                        }
                    )
                }


                else -> {

                    Box(
                        modifier =
                            Modifier.fillMaxSize(),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(
                            text =
                                "SOS alert not found",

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
}

@Composable
private fun SosDetailContent(
    alert: SosAlert,
    isResolving: Boolean,
    onResolve: () -> Unit
) {

    val formattedTime =
        if (alert.createdAt > 0L) {

            SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            ).format(
                Date(alert.createdAt)
            )

        } else {

            "Unknown time"
        }


    Column(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 16.dp
                ),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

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
                    Arrangement.spacedBy(10.dp)
            ) {

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.Warning,

                        contentDescription =
                            "SOS",

                        tint =
                            MaterialTheme
                                .colorScheme
                                .error
                    )


                    Text(

                        text =
                            "Emergency SOS",

                        style =
                            MaterialTheme
                                .typography
                                .titleLarge,

                        fontWeight =
                            FontWeight.Bold
                    )
                }


                Text(

                    text =
                        if (
                            alert.status
                                .equals(
                                    "active",
                                    ignoreCase = true
                                )
                        ) {

                            "This person may need immediate assistance."

                        } else {

                            "This SOS alert has been resolved."
                        },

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
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(

                    text =
                        "Alert Information",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )


                DetailRow(

                    label =
                        "Sent by",

                    value =
                        alert.userName
                            .ifBlank {
                                "Connected Person"
                            }
                )


                DetailRow(

                    label =
                        "Message",

                    value =
                        alert.message
                            .ifBlank {
                                "Emergency assistance needed"
                            }
                )


                DetailRow(

                    label =
                        "Status",

                    value =
                        alert.status
                            .replaceFirstChar {
                                it.uppercase()
                            }
                )


                DetailRow(

                    label =
                        "Time",

                    value =
                        formattedTime
                )
            }
        }

        SosLocationSection(

            latitude =
                alert.latitude,

            longitude =
                alert.longitude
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

            Column(

                modifier =
                    Modifier.padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Text(

                    text =
                        "Emergency Guidance",

                    style =
                        MaterialTheme
                            .typography
                            .titleSmall,

                    fontWeight =
                        FontWeight.Bold
                )


                Text(

                    text =
                        "If the person may be in danger, contact them or provide appropriate assistance.",

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
            }
        }

        if (
            alert.status.equals(
                "active",
                ignoreCase = true
            )
        ) {

            Button(

                onClick =
                    onResolve,

                modifier =
                    Modifier.fillMaxWidth(),

                enabled =
                    !isResolving,

                shape =
                    RoundedCornerShape(14.dp)
            ) {

                if (isResolving) {

                    CircularProgressIndicator(

                        modifier =
                            Modifier.height(20.dp),

                        strokeWidth =
                            2.dp
                    )

                } else {

                    Text(
                        text =
                            "Resolve SOS"
                    )
                }
            }
        }


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )
    }
}

@Composable
private fun SosLocationSection(
    latitude: Double,
    longitude: Double
) {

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
                        "Emergency Location",

                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary
                )


                Text(

                    text =
                        "Emergency Location",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )
            }

            if (
                latitude != 0.0 &&
                longitude != 0.0
            ) {

                SosMap(

                    latitude =
                        latitude,

                    longitude =
                        longitude
                )


                Divider()


                DetailRow(

                    label =
                        "Latitude",

                    value =
                        String.format(
                            Locale.US,
                            "%.6f",
                            latitude
                        )
                )


                DetailRow(

                    label =
                        "Longitude",

                    value =
                        String.format(
                            Locale.US,
                            "%.6f",
                            longitude
                        )
                )

            } else {

                Text(

                    text =
                        "Emergency location is not available.",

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
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SosMap(
    latitude: Double,
    longitude: Double
) {

    val mapHtml =
        remember(
            latitude,
            longitude
        ) {

            """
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

                        font-size: 9px;
                    }

                    .leaflet-popup-content {

                        font-size: 13px;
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

                    var apiKey =
                        "$GEOAPIFY_API_KEY";


                  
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
                        "?apiKey=" +
                        apiKey;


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



                    var marker =
                        L.marker(
                            [
                                latitude,
                                longitude
                            ]
                        ).addTo(map);


                    marker.bindPopup(
                        "<b>🚨 Emergency Location</b><br>" +
                        latitude.toFixed(7) +
                        ", " +
                        longitude.toFixed(7)
                    );


                    marker.openPopup();



                    L.circle(
                        [
                            latitude,
                            longitude
                        ],
                        {
                            radius: 40,

                            color: "#d32f2f",

                            fillColor: "#ef5350",

                            fillOpacity: 0.20,

                            weight: 2
                        }
                    ).addTo(map);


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


                    setTimeout(
                        function() {

                            map.invalidateSize();

                        },
                        2500
                    );

                </script>

            </body>

            </html>

            """.trimIndent()
        }


    AndroidView(

        modifier =
            Modifier
                .fillMaxWidth()
                .height(280.dp),

        factory = { context ->

            WebView(context).apply {

                setBackgroundColor(
                    android.graphics.Color.WHITE
                )

                webViewClient =
                    WebViewClient()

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

                isVerticalScrollBarEnabled =
                    false

                isHorizontalScrollBarEnabled =
                    false

                loadDataWithBaseURL(

                    "https://cdnjs.cloudflare.com/",

                    mapHtml,

                    "text/html",

                    "UTF-8",

                    null
                )
            }
        },

        update = { webView ->

            webView.loadDataWithBaseURL(

                "https://cdnjs.cloudflare.com/",

                mapHtml,

                "text/html",

                "UTF-8",

                null
            )
        }
    )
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
                FontWeight.Medium
        )
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onBack: () -> Unit
) {

    Column(

        modifier =
            Modifier.fillMaxSize(),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Text(

            text =
                message,

            style =
                MaterialTheme
                    .typography
                    .bodyLarge
        )


        Spacer(
            modifier =
                Modifier.height(16.dp)
        )


        OutlinedButton(
            onClick =
                onBack
        ) {

            Text(
                text =
                    "Go Back"
            )
        }
    }
}