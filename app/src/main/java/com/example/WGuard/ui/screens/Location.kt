package com.example.WGuard.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location as AndroidLocation
import android.os.Looper
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.core.content.ContextCompat
import com.example.WGuard.BuildConfig
import com.example.WGuard.data.repository.AdminUnsafeZone
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val GEOAPIFY_API_KEY = BuildConfig.GEOAPIFY_API_KEY

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Location(
    navController: androidx.navigation.NavHostController
) {

    val context =
        androidx.compose.ui.platform.LocalContext.current

    val fusedLocationClient =
        remember {
            LocationServices.getFusedLocationProviderClient(
                context
            )
        }

    val firestore =
        remember {
            FirebaseFirestore.getInstance()
        }

    var latitude by remember {
        mutableStateOf<Double?>(null)
    }

    var longitude by remember {
        mutableStateOf<Double?>(null)
    }

    var locationAccuracy by remember {
        mutableStateOf<Float?>(null)
    }

    var address by remember {
        mutableStateOf<String?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var mapWebView by remember {
        mutableStateOf<WebView?>(null)
    }

    var unsafeZones by remember {
        mutableStateOf<List<AdminUnsafeZone>>(
            emptyList()
        )
    }

    LaunchedEffect(Unit) {

        try {

            val result =
                firestore
                    .collection("unsafe_zones")
                    .get()
                    .await()

            unsafeZones =
                result.documents.mapNotNull { document ->

                    val lat =
                        document.getDouble(
                            "latitude"
                        )

                    val lon =
                        document.getDouble(
                            "longitude"
                        )

                    if (
                        lat == null ||
                        lon == null
                    ) {
                        return@mapNotNull null
                    }

                    AdminUnsafeZone(
                        id = document.id,
                        name =
                            document.getString(
                                "name"
                            ) ?: "Unsafe Zone",
                        description =
                            document.getString(
                                "description"
                            ) ?: "",
                        latitude = lat,
                        longitude = lon,
                        createdAt =
                            document.getLong(
                                "createdAt"
                            ) ?: 0L
                    )
                }

        } catch (e: Exception) {

        }
    }

    fun loadCurrentLocation() {

        isLoading = true
        errorMessage = null

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            errorMessage =
                "Location permission is required"

            isLoading = false

            return
        }

        try {

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            )
                .addOnSuccessListener { location ->

                    if (location != null) {

                        latitude =
                            location.latitude

                        longitude =
                            location.longitude

                        locationAccuracy =
                            location.accuracy

                        isLoading = false

                    } else {

                        requestSingleLocationUpdate(
                            fusedLocationClient =
                                fusedLocationClient,

                            onLocationReceived = {
                                    newLocation ->

                                latitude =
                                    newLocation.latitude

                                longitude =
                                    newLocation.longitude

                                locationAccuracy =
                                    newLocation.accuracy

                                isLoading = false
                            },

                            onFailed = {

                                errorMessage =
                                    "Unable to get current location"

                                isLoading = false
                            }
                        )
                    }
                }
                .addOnFailureListener {

                    requestSingleLocationUpdate(
                        fusedLocationClient =
                            fusedLocationClient,

                        onLocationReceived = {
                                newLocation ->

                            latitude =
                                newLocation.latitude

                            longitude =
                                newLocation.longitude

                            locationAccuracy =
                                newLocation.accuracy

                            isLoading = false
                        },

                        onFailed = {

                            errorMessage =
                                "Unable to get current location"

                            isLoading = false
                        }
                    )
                }

        } catch (e: SecurityException) {

            errorMessage =
                "Location permission is required"

            isLoading = false
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineGranted =
                permissions[
                    Manifest.permission.ACCESS_FINE_LOCATION
                ] == true

            val coarseGranted =
                permissions[
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ] == true

            if (
                fineGranted ||
                coarseGranted
            ) {

                loadCurrentLocation()

            } else {

                errorMessage =
                    "Location permission was denied"

                isLoading = false
            }
        }

    LaunchedEffect(Unit) {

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
            fineGranted ||
            coarseGranted
        ) {

            loadCurrentLocation()

        } else {

            isLoading = false

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(
        latitude,
        longitude
    ) {

        val lat = latitude
        val lon = longitude

        if (
            lat != null &&
            lon != null
        ) {

            address =
                reverseGeocode(
                    latitude = lat,
                    longitude = lon
                )

            mapWebView?.evaluateJavascript(
                """
                if (typeof updateLocation === 'function') {
                    updateLocation(
                        $lat,
                        $lon
                    );
                }
                """.trimIndent(),
                null
            )
        }
    }


    LaunchedEffect(
        unsafeZones,
        mapWebView
    ) {

        val webView =
            mapWebView

        if (
            webView != null &&
            unsafeZones.isNotEmpty()
        ) {

            val zonesJson =
                createUnsafeZonesJson(
                    unsafeZones
                )

            webView.evaluateJavascript(
                """
                if (typeof setUnsafeZones === 'function') {
                    setUnsafeZones(
                        $zonesJson
                    );
                }
                """.trimIndent(),
                null
            )
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.background
                )
                .navigationBarsPadding()
                .padding(16.dp)
    ) {

        Text(
            text = "My Location",
            style =
                MaterialTheme.typography.headlineSmall
        )

        Spacer(
            modifier =
                Modifier.height(4.dp)
        )

        Text(
            text =
                "View your current location and nearby unsafe zones",
            fontSize = 14.sp
        )

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(
                        RoundedCornerShape(16.dp)
                    )
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant
                    ),
            contentAlignment =
                Alignment.Center
        ) {

            AndroidView(

                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(
                            RoundedCornerShape(16.dp)
                        ),

                factory = { ctx ->

                    WebView(ctx).apply {

                        mapWebView = this

                        setBackgroundColor(
                            android.graphics.Color.WHITE
                        )

                        settings.apply {

                            javaScriptEnabled = true

                            domStorageEnabled = true

                            allowFileAccess = true

                            allowContentAccess = true

                            builtInZoomControls = false

                            displayZoomControls = false

                            loadWithOverviewMode = false

                            useWideViewPort = true

                            javaScriptCanOpenWindowsAutomatically =
                                true

                            cacheMode =
                                WebSettings.LOAD_DEFAULT
                        }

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

                                    if (
                                        unsafeZones.isNotEmpty()
                                    ) {

                                        val zonesJson =
                                            createUnsafeZonesJson(
                                                unsafeZones
                                            )

                                        view?.evaluateJavascript(
                                            """
                                            if (typeof setUnsafeZones === 'function') {
                                                setUnsafeZones(
                                                    $zonesJson
                                                );
                                            }
                                            """.trimIndent(),
                                            null
                                        )
                                    }
                                }
                            }

                        val initialLatitude =
                            latitude ?: 23.8103

                        val initialLongitude =
                            longitude ?: 90.4125

                        val html =
                            createLeafletHtml(
                                latitude =
                                    initialLatitude,
                                longitude =
                                    initialLongitude,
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
                },

                update = { webView ->

                    mapWebView =
                        webView
                }
            )

            if (isLoading) {

                CircularProgressIndicator()
            }

            if (
                errorMessage != null &&
                latitude == null
            ) {

                Text(
                    text =
                        errorMessage
                            ?: "Location unavailable",

                    modifier =
                        Modifier.padding(16.dp),

                    fontSize = 14.sp
                )
            }
        }

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        if (
            latitude != null &&
            longitude != null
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
                        "Location"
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
                            address
                                ?: "Finding address...",
                        fontSize = 14.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(3.dp)
                    )

                    Text(
                        text =
                            "${latitude!!.formatCoordinate()}, " +
                                    "${longitude!!.formatCoordinate()}",
                        fontSize = 12.sp
                    )

                    locationAccuracy?.let {

                        Spacer(
                            modifier =
                                Modifier.height(2.dp)
                        )

                        Text(
                            text =
                                "Accuracy: ${it.toInt()} meters",
                            fontSize = 12.sp
                        )
                    }

                    if (
                        unsafeZones.isNotEmpty()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(2.dp)
                        )

                        Text(
                            text =
                                "⚠️ ${unsafeZones.size} unsafe zone(s) marked on map",
                            fontSize = 12.sp,
                            color =
                                MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(
                    onClick = {

                        loadCurrentLocation()
                    },
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.MyLocation,
                        contentDescription =
                            "Get location"
                    )

                    Spacer(
                        modifier =
                            Modifier.size(6.dp)
                    )

                    Text(
                        text = "Refresh"
                    )
                }

                Button(
                    onClick = {

                        if (
                            latitude != null &&
                            longitude != null
                        ) {

                            navController.navigate(
                                "shareWithContacts"
                            )

                        } else {

                            Toast.makeText(
                                context,
                                "Current location is not available",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Share,
                        contentDescription =
                            "Share location"
                    )

                    Spacer(
                        modifier =
                            Modifier.size(6.dp)
                    )

                    Text(
                        text = "Share"
                    )
                }
            }
        }
    }
}

private fun createUnsafeZonesJson(
    zones: List<AdminUnsafeZone>
): String {

    val jsonArray =
        JSONArray()

    zones.forEach { zone ->

        val jsonObject =
            JSONObject()

        jsonObject.put(
            "id",
            zone.id
        )

        jsonObject.put(
            "name",
            zone.name
        )

        jsonObject.put(
            "description",
            zone.description
        )

        jsonObject.put(
            "latitude",
            zone.latitude
        )

        jsonObject.put(
            "longitude",
            zone.longitude
        )

        jsonArray.put(
            jsonObject
        )
    }

    return jsonArray.toString()
}

private fun requestSingleLocationUpdate(
    fusedLocationClient:
    FusedLocationProviderClient,

    onLocationReceived:
        (AndroidLocation) -> Unit,

    onFailed:
        () -> Unit
) {

    val locationRequest =
        LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L
        )
            .setMinUpdateIntervalMillis(
                500L
            )
            .setMaxUpdateDelayMillis(
                2000L
            )
            .setWaitForAccurateLocation(
                true
            )
            .setMaxUpdates(
                1
            )
            .build()

    val callback =
        object : LocationCallback() {

            override fun onLocationResult(
                result: LocationResult
            ) {

                val location =
                    result.lastLocation

                if (location != null) {

                    onLocationReceived(
                        location
                    )

                } else {

                    onFailed()
                }

                fusedLocationClient
                    .removeLocationUpdates(
                        this
                    )
            }
        }

    try {

        fusedLocationClient
            .requestLocationUpdates(
                locationRequest,
                callback,
                Looper.getMainLooper()
            )

    } catch (
        e: SecurityException
    ) {

        onFailed()
    }
}

private suspend fun reverseGeocode(
    latitude: Double,
    longitude: Double
): String? {

    return withContext(
        Dispatchers.IO
    ) {

        try {

            val urlString =
                "https://api.geoapify.com/v1/geocode/reverse" +
                        "?lat=$latitude" +
                        "&lon=$longitude" +
                        "&limit=1" +
                        "&apiKey=$GEOAPIFY_API_KEY"

            val connection =
                URL(urlString)
                    .openConnection()
                        as HttpURLConnection

            connection.requestMethod =
                "GET"

            connection.connectTimeout =
                10000

            connection.readTimeout =
                10000

            val responseCode =
                connection.responseCode

            val responseText =
                if (
                    responseCode in 200..299
                ) {

                    connection
                        .inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }

                } else {

                    connection
                        .errorStream
                        ?.bufferedReader()
                        ?.use {
                            it.readText()
                        }
                        ?: ""
                }

            connection.disconnect()

            if (
                responseCode !in 200..299
            ) {

                return@withContext null
            }

            val json =
                JSONObject(
                    responseText
                )

            val features =
                json.optJSONArray(
                    "features"
                )

            if (
                features == null ||
                features.length() == 0
            ) {

                return@withContext null
            }

            val properties =
                features
                    .getJSONObject(0)
                    .getJSONObject(
                        "properties"
                    )

            val formatted =
                properties.optString(
                    "formatted"
                )

            if (
                formatted.isNotBlank()
            ) {

                return@withContext formatted
            }

            val city =
                properties.optString(
                    "city"
                )

            val state =
                properties.optString(
                    "state"
                )

            val country =
                properties.optString(
                    "country"
                )

            listOf(
                city,
                state,
                country
            )
                .filter {
                    it.isNotBlank()
                }
                .joinToString(
                    ", "
                )
                .ifBlank {
                    null
                }

        } catch (
            e: Exception
        ) {

            null
        }
    }
}

private fun createLeafletHtml(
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

                .leaflet-popup-content {

                    font-size: 13px;
                }

              

                .unsafe-zone-marker {

                    background: #d32f2f;

                    border: 3px solid white;

                    border-radius: 50%;

                    width: 20px;

                    height: 20px;

                    box-shadow:
                        0 2px 6px
                        rgba(0, 0, 0, 0.35);
                }

                .unsafe-zone-title {

                    font-weight: bold;

                    color: #d32f2f;

                    font-size: 15px;

                    margin-bottom: 5px;
                }

                .unsafe-zone-warning {

                    font-weight: bold;

                    margin-top: 5px;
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
                    [latitude, longitude],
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


                var marker =
                    L.marker(
                        [latitude, longitude]
                    ).addTo(map);

                marker.bindPopup(
                    "<b>My Location</b><br>" +
                    latitude.toFixed(7) +
                    ", " +
                    longitude.toFixed(7)
                );

                marker.openPopup();


                var unsafeZoneLayer =
                    L.layerGroup().addTo(map);

                var unsafeZoneIcon =
                    L.divIcon(
                        {
                            className: '',

                            html:
                                '<div class="unsafe-zone-marker"></div>',

                            iconSize:
                                [20, 20],

                            iconAnchor:
                                [10, 10],

                            popupAnchor:
                                [0, -10]
                        }
                    );

                function setUnsafeZones(
                    zones
                ) {

                    unsafeZoneLayer.clearLayers();

                    if (
                        !zones ||
                        zones.length === 0
                    ) {

                        return;
                    }

                    zones.forEach(
                        function(zone) {

                            if (
                                zone.latitude === undefined ||
                                zone.longitude === undefined
                            ) {

                                return;
                            }

                            var unsafeMarker =
                                L.marker(
                                    [
                                        zone.latitude,
                                        zone.longitude
                                    ],
                                    {
                                        icon:
                                            unsafeZoneIcon
                                    }
                                );

                            var popupHtml =
                                '<div>' +

                                '<div class="unsafe-zone-title">' +
                                '⚠️ ' +
                                escapeHtml(zone.name) +
                                '</div>' +

                                (
                                    zone.description
                                        ? '<div>' +
                                          escapeHtml(
                                              zone.description
                                          ) +
                                          '</div>'
                                        : ''
                                ) +

                                '<div class="unsafe-zone-warning">' +
                                'Unsafe Area' +
                                '</div>' +

                                '<div style="margin-top:5px;">' +
                                'Lat: ' +
                                Number(
                                    zone.latitude
                                ).toFixed(6) +
                                '<br>' +
                                'Lng: ' +
                                Number(
                                    zone.longitude
                                ).toFixed(6) +
                                '</div>' +

                                '</div>';

                            unsafeMarker.bindPopup(
                                popupHtml
                            );

                            unsafeZoneLayer.addLayer(
                                unsafeMarker
                            );
                        }
                    );
                }

                function escapeHtml(
                    text
                ) {

                    if (
                        text === null ||
                        text === undefined
                    ) {

                        return '';
                    }

                    return String(text)
                        .replace(
                            /&/g,
                            '&amp;'
                        )
                        .replace(
                            /</g,
                            '&lt;'
                        )
                        .replace(
                            />/g,
                            '&gt;'
                        )
                        .replace(
                            /"/g,
                            '&quot;'
                        )
                        .replace(
                            /'/g,
                            '&#039;'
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

                setTimeout(
                    function() {

                        map.invalidateSize();

                    },
                    2500
                );

                function updateLocation(
                    newLatitude,
                    newLongitude
                ) {

                    latitude =
                        newLatitude;

                    longitude =
                        newLongitude;

                    marker.setLatLng(
                        [
                            latitude,
                            longitude
                        ]
                    );

                    marker.bindPopup(
                        "<b>My Location</b><br>" +
                        latitude.toFixed(7) +
                        ", " +
                        longitude.toFixed(7)
                    );

                    map.setView(
                        [
                            latitude,
                            longitude
                        ],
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

            </script>

        </body>

        </html>

    """.trimIndent()
}
private fun Double.formatCoordinate():
        String {

    return String.format(
        java.util.Locale.US,
        "%.7f",
        this
    )
}