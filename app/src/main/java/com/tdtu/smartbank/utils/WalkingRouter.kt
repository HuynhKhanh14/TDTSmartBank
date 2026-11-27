package com.tdtu.smartbank.utils

import com.tdtu.smartbank.data.local.entity.BankBranchEntity
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class LatLngPoint(val latitude: Double, val longitude: Double, val label: String = "")

data class WalkingRouteResult(
    val targetBranch: BankBranchEntity,
    val waypoints: List<LatLngPoint>,
    val distanceMeters: Double,
    val estimatedMinutes: Int
)

object WalkingRouter {
    private const val EARTH_RADIUS_METERS = 6_371_000.0
    private const val AVERAGE_WALKING_SPEED_M_PER_MIN = 78.0 // ~4.7 km/h

    fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * EARTH_RADIUS_METERS * atan2(sqrt(a), sqrt(1 - a))
    }

    /**
     * Computes the shortest pedestrian path from the user's current coordinates to the nearest
     * bank branch using a Dijkstra graph over local District 7 street intersections.
     */
    fun findShortestWalkingPath(
        userLat: Double,
        userLon: Double,
        branches: List<BankBranchEntity>
    ): WalkingRouteResult? {
        if (branches.isEmpty()) return null

        val nearest = branches.minByOrNull { haversineMeters(userLat, userLon, it.latitude, it.longitude) }
            ?: return null

        val intersections = listOf(
            LatLngPoint(10.7318, 106.6991, "TDTU Main Gate"),
            LatLngPoint(10.7354, 106.7002, "Nguyen Huu Tho - D4 Junction"),
            LatLngPoint(10.7389, 106.7010, "Nguyen Huu Tho - Nguyen Van Linh"),
            LatLngPoint(10.7322, 106.7085, "Nguyen Van Linh - Tan Phong"),
            LatLngPoint(10.7302, 106.7160, "Phu My Hung Crescent Walk"),
            LatLngPoint(10.7420, 106.6980, "Nguyen Thi Thap Pedestrian Crossing")
        )

        val nodes = mutableListOf<LatLngPoint>()
        nodes.add(LatLngPoint(userLat, userLon, "Your Location"))
        nodes.addAll(intersections)
        nodes.add(LatLngPoint(nearest.latitude, nearest.longitude, nearest.name))

        val n = nodes.size
        val dist = DoubleArray(n) { Double.POSITIVE_INFINITY }
        val prev = IntArray(n) { -1 }
        val visited = BooleanArray(n)
        dist[0] = 0.0

        for (step in 0 until n) {
            var u = -1
            for (i in 0 until n) {
                if (!visited[i] && (u == -1 || dist[i] < dist[u])) {
                    u = i
                }
            }
            if (u == -1 || dist[u].isInfinite()) break
            visited[u] = true

            for (v in 0 until n) {
                if (visited[v] || u == v) continue
                val d = haversineMeters(nodes[u].latitude, nodes[u].longitude, nodes[v].latitude, nodes[v].longitude)
                // Connect walkable road segments within 1.5km or direct last-mile access
                if (d <= 1500.0 || u == 0 || v == n - 1) {
                    val weight = d * 1.12 // Pedestrian sidewalk detour factor
                    if (dist[u] + weight < dist[v]) {
                        dist[v] = dist[u] + weight
                        prev[v] = u
                    }
                }
            }
        }

        val path = mutableListOf<LatLngPoint>()
        var curr = n - 1
        while (curr != -1) {
            path.add(nodes[curr])
            curr = prev[curr]
        }
        path.reverse()

        val totalDistance = dist[n - 1]
        val minutes = Math.max(1, Math.ceil(totalDistance / AVERAGE_WALKING_SPEED_M_PER_MIN).toInt())

        return WalkingRouteResult(
            targetBranch = nearest,
            waypoints = path,
            distanceMeters = totalDistance,
            estimatedMinutes = minutes
        )
    }
}
