package com.example.WGuard.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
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
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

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
import androidx.compose.ui.unit.dp

import androidx.compose.ui.viewinterop.AndroidView

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavController

import com.example.WGuard.data.model.LiveLocation
import com.example.WGuard.viewmodel.LiveLocationViewModel

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveLocationView(
    navController: NavController,
    userId: String,
    userName: String,
    viewModel: LiveLocationViewModel = viewModel()
) {
    val liveLocation by
    viewModel.liveLocation.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()

    var webViewError by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(userId) {

        viewModel.observeLiveLocation(
            userId = userId
        )
    }

    DisposableEffect(Unit) {

        onDispose {
            viewModel.stopObserving()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 8.dp,
                    vertical = 8.dp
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


            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text =
                        if (userName.isNotBlank())
                            "$userName's Location"
                        else
                            "Live Location",

                    style =
                        MaterialTheme.typography.titleLarge
                )


                Text(
                    text = "Live location tracking",

                    style =
                        MaterialTheme.typography.bodySmall
                )
            }


            IconButton(
                onClick = {

                    webViewError = null

                    viewModel.observeLiveLocation(
                        userId = userId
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {

            AndroidView(

                modifier =
                    Modifier.fillMaxSize(),

                factory = { context ->

                    WebView(context).apply {

                        settings.javaScriptEnabled = true

                        settings.domStorageEnabled = true

                        settings.databaseEnabled = true

                        settings.allowFileAccess = true

                        settings.allowContentAccess = true

                        settings.loadsImagesAutomatically = true

                        settings.loadWithOverviewMode = true

                        settings.useWideViewPort = true

                        settings.cacheMode =
                            android.webkit.WebSettings.LOAD_DEFAULT

                        webViewClient =
                            object : WebViewClient() {

                                override fun onPageFinished(
                                    view: WebView?,
                                    url: String?
                                ) {
                                    super.onPageFinished(
                                        view,
                                        url
                                    )

                                    webViewError = null

                                    liveLocation?.let {

                                        updateLiveLocationMarker(
                                            webView = this@apply,
                                            location = it
                                        )
                                    }
                                }


                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {

                                    super.onReceivedError(
                                        view,
                                        request,
                                        error
                                    )

                                    if (
                                        request?.isForMainFrame == true
                                    ) {

                                        webViewError =
                                            error?.description
                                                ?.toString()
                                                ?: "Unable to load map"
                                    }
                                }
                            }


                        loadDataWithBaseURL(
                            "https://example.com/",
                            createLiveLocationLeafletHtml(),
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                },

                update = { webView ->

                    liveLocation?.let { location ->

                        updateLiveLocationMarker(
                            webView = webView,
                            location = location
                        )
                    }
                }
            )

            if (
                isLoading &&
                liveLocation == null &&
                webViewError == null
            ) {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),

                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            if (webViewError != null) {

                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(24.dp),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.LocationOn,

                            contentDescription =
                                null,

                            modifier =
                                Modifier.size(48.dp)
                        )


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        Text(
                            text =
                                "Map could not be loaded",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium
                        )


                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )


                        Text(
                            text =
                                "Please check your internet connection and try again.",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )
                    }
                }
            }
        }

        LocationInfoCard(
            liveLocation = liveLocation,
            userName = userName,
            errorMessage = errorMessage
        )
    }
}

@Composable
private fun LocationInfoCard(
    liveLocation: LiveLocation?,
    userName: String,
    errorMessage: String?
) {

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(
                    color =
                        MaterialTheme
                            .colorScheme
                            .surface,

                    shape =
                        RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
    ) {

        if (liveLocation != null) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.LocationOn,

                    contentDescription =
                        null,

                    modifier =
                        Modifier.size(28.dp),

                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary
                )


                Spacer(
                    modifier =
                        Modifier.size(10.dp)
                )


                Column {

                    Text(
                        text =
                            if (userName.isNotBlank())
                                userName
                            else
                                liveLocation.userName.ifBlank {
                                    "Connected Person"
                                },

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )


                    Text(
                        text =
                            "Live location is active",

                        style =
                            MaterialTheme
                                .typography
                                .bodySmall
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            Text(
                text =
                    "Latitude: ${
                        String.format(
                            "%.6f",
                            liveLocation.latitude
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
                            "%.6f",
                            liveLocation.longitude
                        )
                    }",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )


            Text(
                text =
                    "Accuracy: ${
                        String.format(
                            "%.1f",
                            liveLocation.accuracy
                        )
                    } m",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )

        } else {

            Text(
                text =
                    errorMessage
                        ?: "Live location is not currently available.",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )
        }
    }
}

private fun updateLiveLocationMarker(
    webView: WebView,
    location: LiveLocation
) {

    val latitude =
        location.latitude

    val longitude =
        location.longitude

    val accuracy =
        location.accuracy


    webView.evaluateJavascript(
        """
        if (typeof updateLiveLocation === 'function') {
            updateLiveLocation(
                $latitude,
                $longitude,
                $accuracy
            );
        }
        """.trimIndent(),
        null
    )
}

private fun createLiveLocationLeafletHtml(): String {

    return """
        <!DOCTYPE html>

        <html>

        <head>

            <meta
                name="viewport"
                content="width=device-width,
                initial-scale=1.0,
                maximum-scale=1.0,
                user-scalable=no"
            />

            <link
                rel="stylesheet"
                href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css"
            />

            <script
                src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js">
            </script>


            <style>

                html,
                body,
                #map {

                    width: 100%;
                    height: 100%;

                    margin: 0;
                    padding: 0;
                }


                body {

                    overflow: hidden;
                    background: #e5e5e5;
                }


                #map {

                    min-height: 300px;
                }

            </style>

        </head>


        <body>

            <div id="map"></div>


            <script>

                var map =
                    L.map(
                        'map',
                        {
                            zoomControl: true
                        }
                    ).setView(
                        [23.8103, 90.4125],
                        13
                    );

                L.tileLayer(
                    'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                    {
                        maxZoom: 19,

                        attribution:
                            '&copy; OpenStreetMap contributors'
                    }
                ).addTo(map);

                var liveMarker = null;

                var accuracyCircle = null;

                var firstLocation = true;


                function updateLiveLocation(
                    latitude,
                    longitude,
                    accuracy
                ) {

                    var position = [
                        latitude,
                        longitude
                    ];

                    if (
                        liveMarker === null
                    ) {

                        liveMarker =
                            L.marker(
                                position
                            ).addTo(map);


                        liveMarker.bindPopup(
                            'Live Location'
                        );

                    } else {

                        liveMarker.setLatLng(
                            position
                        );
                    }

                    if (
                        accuracyCircle === null
                    ) {

                        accuracyCircle =
                            L.circle(
                                position,
                                {
                                    radius:
                                        Math.max(
                                            accuracy,
                                            5
                                        ),

                                    color:
                                        '#4285F4',

                                    fillColor:
                                        '#4285F4',

                                    fillOpacity:
                                        0.15
                                }
                            ).addTo(map);

                    } else {

                        accuracyCircle.setLatLng(
                            position
                        );

                        accuracyCircle.setRadius(
                            Math.max(
                                accuracy,
                                5
                            )
                        );
                    }

                    if (
                        firstLocation
                    ) {

                        map.setView(
                            position,
                            17
                        );

                        firstLocation = false;

                    } else {

                        map.panTo(
                            position
                        );
                    }

                    setTimeout(
                        function() {
                            map.invalidateSize();
                        },
                        200
                    );
                }


                setTimeout(
                    function() {

                        map.invalidateSize();

                    },
                    500
                );

            </script>

        </body>

        </html>
    """.trimIndent()
}
