package com.example.WGuard.ui.screens

import android.graphics.Color
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.WGuard.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val GEOAPIFY_API_KEY = BuildConfig.GEOAPIFY_API_KEY


private suspend fun geocodeSearch(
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
                        "&apiKey=$GEOAPIFY_API_KEY"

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


private suspend fun reverseGeocode(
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
                        "&apiKey=$GEOAPIFY_API_KEY"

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


private fun createSearchMapHtml(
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

                    min-height: 300px;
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
                    "<b>Search Result</b><br>" +
                    latitude.toFixed(6) +
                    ", " +
                    longitude.toFixed(6)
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


@Composable
fun SearchLocation(
    navController: NavController
) {

    val scope =
        rememberCoroutineScope()

    var searchQuery by remember {
        mutableStateOf("")
    }

    var latitude by remember {
        mutableStateOf<Double?>(null)
    }

    var longitude by remember {
        mutableStateOf<Double?>(null)
    }

    var address by remember {
        mutableStateOf<String?>(null)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }


    fun searchLocation() {

        val query =
            searchQuery.trim()

        if (query.isEmpty()) {

            errorMessage =
                "Please enter a location"

            return
        }

        scope.launch {

            isLoading = true
            errorMessage = null

            val result =
                geocodeSearch(query)

            if (result == null) {

                isLoading = false

                errorMessage =
                    "Location not found"

                return@launch
            }

            val (
                resultLatitude,
                resultLongitude
            ) = result

            latitude =
                resultLatitude

            longitude =
                resultLongitude

            address =
                reverseGeocode(
                    resultLatitude,
                    resultLongitude
                )

            isLoading = false
        }
    }


    fun selectLocation() {

        val selectedLatitude =
            latitude ?: return

        val selectedLongitude =
            longitude ?: return

        val selectedName =
            address
                ?.takeIf {
                    it.isNotBlank()
                }
                ?: searchQuery.trim()
                    .ifBlank {
                        "Selected location"
                    }

        val previousEntry =
            navController.previousBackStackEntry

        previousEntry
            ?.savedStateHandle
            ?.set(
                "selected_location_name",
                selectedName
            )

        previousEntry
            ?.savedStateHandle
            ?.set(
                "selected_location_latitude",
                selectedLatitude.toString()
            )

        previousEntry
            ?.savedStateHandle
            ?.set(
                "selected_location_longitude",
                selectedLongitude.toString()
            )

        navController.popBackStack()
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
                text = "Search Location",
                style =
                    MaterialTheme.typography.headlineSmall
            )
        }


        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        OutlinedTextField(
            value = searchQuery,

            onValueChange = {

                searchQuery = it
                errorMessage = null
            },

            modifier =
                Modifier.fillMaxWidth(),

            label = {
                Text("Search location")
            },

            placeholder = {
                Text(
                    "e.g. Chawkbazar, Chattogram"
                )
            },

            singleLine = true,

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
                Modifier.height(10.dp)
        )

        Button(
            onClick = {
                searchLocation()
            },

            modifier =
                Modifier.fillMaxWidth(),

            enabled =
                !isLoading
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier =
                        Modifier.size(20.dp),
                    strokeWidth = 2.dp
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

                Text("Search")
            }
        }


        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        if (
            latitude != null &&
            longitude != null
        ) {

            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(320.dp)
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
                                createSearchMapHtml(
                                    latitude =
                                        latitude!!,
                                    longitude =
                                        longitude!!,
                                    apiKey =
                                        GEOAPIFY_API_KEY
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
                    Modifier.height(16.dp)
            )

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

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.LocationOn,
                            contentDescription =
                                "Location"
                        )

                        Spacer(
                            modifier =
                                Modifier.size(8.dp)
                        )

                        Text(
                            text = "Search Result",
                            style =
                                MaterialTheme.typography.titleMedium
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    Text(
                        text =
                            address
                                ?: "Address unavailable"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    Text(
                        text =
                            "Latitude: $latitude"
                    )

                    Text(
                        text =
                            "Longitude: $longitude"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Button(
                        onClick = {
                            selectLocation()
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(12.dp)
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.LocationOn,
                            contentDescription =
                                "Use location"
                        )

                        Spacer(
                            modifier =
                                Modifier.size(8.dp)
                        )

                        Text(
                            text =
                                "Use This Location"
                        )
                    }
                }
            }
        }

        if (
            errorMessage != null
        ) {

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(12.dp)
            ) {

                Text(
                    text =
                        errorMessage!!,

                    modifier =
                        Modifier.padding(16.dp)
                )
            }
        }


        Spacer(
            modifier =
                Modifier.height(16.dp)
        )
    }
}