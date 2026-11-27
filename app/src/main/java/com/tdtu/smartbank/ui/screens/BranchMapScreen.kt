package com.tdtu.smartbank.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.tdtu.smartbank.ui.theme.EmeraldAccent
import com.tdtu.smartbank.ui.theme.NavyPrimary
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.utils.LocalAppStrings
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@SuppressLint("MissingPermission")
@Composable
fun BranchMapScreen(vm: BankViewModel) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val branches by vm.branches.collectAsState()
    val userLat by vm.userLat.collectAsState()
    val userLon by vm.userLon.collectAsState()
    val walkingRoute by vm.walkingRoute.collectAsState()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
    }

    LaunchedEffect(branches) {
        if (branches.isNotEmpty() && walkingRoute == null) {
            vm.computeNearestBranchRoute()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(strings.nearbyBranchesTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    if (!hasLocationPermission) {
                        locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    } else {
                        val fused = LocationServices.getFusedLocationProviderClient(context)
                        fused.lastLocation.addOnSuccessListener { loc ->
                            if (loc != null) {
                                vm.updateLocationAndRoute(loc.latitude, loc.longitude)
                            } else {
                                vm.computeNearestBranchRoute()
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text(strings.locateMe)
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp),
            factory = { ctx ->
                Configuration.getInstance().userAgentValue = ctx.packageName
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(15.2)
                    controller.setCenter(GeoPoint(userLat, userLon))
                }
            },
            update = { mapView ->
                mapView.overlays.clear()
                val userPoint = GeoPoint(userLat, userLon)
                mapView.controller.setCenter(userPoint)

                val userMarker = Marker(mapView).apply {
                    position = userPoint
                    title = strings.yourLocationPin
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(userMarker)

                branches.forEach { branch ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(branch.latitude, branch.longitude)
                        title = branch.name
                        snippet = branch.address
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    mapView.overlays.add(marker)
                }

                walkingRoute?.let { route ->
                    val polyline = Polyline().apply {
                        setPoints(route.waypoints.map { GeoPoint(it.latitude, it.longitude) })
                        outlinePaint.color = android.graphics.Color.parseColor("#0F766E")
                        outlinePaint.strokeWidth = 10f
                    }
                    mapView.overlays.add(polyline)
                }
                mapView.invalidate()
            }
        )

        walkingRoute?.let { route ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${strings.nearestBranchPrefix}: ${route.targetBranch.name}",
                        fontWeight = FontWeight.Bold,
                        color = EmeraldAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${strings.shortestWalkPrefix}: ${"%.0f".format(route.distanceMeters)} m · ~${route.estimatedMinutes} ${strings.minutesUnit}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = route.targetBranch.address,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(branches) { branch ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(branch.name, fontWeight = FontWeight.SemiBold)
                        Text(branch.address, style = MaterialTheme.typography.labelMedium)
                        Text("${strings.hoursPrefix}: ${branch.openHours} · ${strings.telPrefix}: ${branch.phone}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
