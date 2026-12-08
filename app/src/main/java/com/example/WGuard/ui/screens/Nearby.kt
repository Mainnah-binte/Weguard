package com.example.WGuard.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast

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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun Nearby(
    navController: NavController
) {

    val context = LocalContext.current

    Scaffold(

        topBar = {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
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

                Text(
                    text = "Nearby",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

    ) { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp),

            verticalArrangement =
                Arrangement.spacedBy(14.dp),

            contentPadding =
                androidx.compose.foundation.layout
                    .PaddingValues(
                        top = 12.dp,
                        bottom = 24.dp
                    )
        ) {

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(18.dp),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation = 3.dp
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

                        Icon(
                            imageVector =
                                Icons.Default.NearMe,

                            contentDescription =
                                "Nearby",

                            modifier =
                                Modifier.size(42.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text =
                                "Find Nearby Places",

                            fontSize = 20.sp,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "Quickly find important places around your current location.",

                            fontSize = 14.sp
                        )
                    }
                }
            }

            item {

                Text(
                    text = "Safety & Emergency",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    NearbyCard(
                        title = "Hospitals",
                        icon =
                            Icons.Default.LocalHospital,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "hospital"
                            )
                        }
                    )

                    NearbyCard(
                        title = "Police",
                        icon =
                            Icons.Default.LocalPolice,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "police station"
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

                    NearbyCard(
                        title = "Pharmacy",
                        icon =
                            Icons.Default.LocalPharmacy,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "pharmacy"
                            )
                        }
                    )

                    NearbyCard(
                        title = "Clinic",
                        icon =
                            Icons.Default.LocalHospital,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "clinic"
                            )
                        }
                    )
                }
            }

            item {

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text = "Other Nearby Places",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    NearbyCard(
                        title = "ATM",
                        icon =
                            Icons.Default.AccountBalance,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "ATM"
                            )
                        }
                    )

                    NearbyCard(
                        title = "Restaurants",
                        icon =
                            Icons.Default.Restaurant,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "restaurant"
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

                    NearbyCard(
                        title = "Shopping",
                        icon =
                            Icons.Default.ShoppingCart,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "shopping mall"
                            )
                        }
                    )

                    NearbyCard(
                        title = "Places",
                        icon =
                            Icons.Default.LocationOn,

                        modifier =
                            Modifier.weight(1f),

                        onClick = {

                            openNearbySearch(
                                context,
                                "places"
                            )
                        }
                    )
                }
            }

            item {

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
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

                    OutlinedButton(

                        onClick = {

                            openNearbySearch(
                                context,
                                "places near me"
                            )
                        },

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(65.dp),

                        shape =
                            RoundedCornerShape(16.dp)
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Search,

                            contentDescription =
                                "Search nearby"
                        )

                        Spacer(
                            modifier =
                                Modifier.width(10.dp)
                        )

                        Text(
                            text =
                                "Search Nearby Places",

                            fontSize = 16.sp,

                            fontWeight =
                                FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NearbyCard(
    title: String,
    icon:
    androidx.compose.ui.graphics.vector.ImageVector,

    modifier: Modifier = Modifier,

    onClick: () -> Unit
) {

    Card(
        modifier = modifier,

        shape =
            RoundedCornerShape(16.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
    ) {

        OutlinedButton(

            onClick = onClick,

            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(105.dp),

            shape =
                RoundedCornerShape(16.dp)
        ) {

            Column(

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                Icon(
                    imageVector = icon,

                    contentDescription =
                        title,

                    modifier =
                        Modifier.size(30.dp)
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    text = title,

                    fontSize = 14.sp,

                    fontWeight =
                        FontWeight.Medium
                )
            }
        }
    }
}

private fun openNearbySearch(
    context: android.content.Context,
    query: String
) {

    try {

        val encodedQuery =
            Uri.encode(query)

        val uri =
            Uri.parse(
                "geo:0,0?q=$encodedQuery"
            )

        val intent =
            Intent(
                Intent.ACTION_VIEW,
                uri
            )

        context.startActivity(intent)

    } catch (_: Exception) {

        Toast.makeText(
            context,
            "No map application is available",
            Toast.LENGTH_LONG
        ).show()
    }
}