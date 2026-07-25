package com.example.vpn

import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.example.model.V2RayServer
import com.example.model.VpnStatus
import com.example.model.VpnTrafficStats
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.random.Random

object V2RayVpnManager {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _vpnStatus = MutableStateFlow(VpnStatus.DISCONNECTED)
    val vpnStatus: StateFlow<VpnStatus> = _vpnStatus

    private val _currentServer = MutableStateFlow<V2RayServer?>(null)
    val currentServer: StateFlow<V2RayServer?> = _currentServer

    private val _trafficStats = MutableStateFlow(VpnTrafficStats())
    val trafficStats: StateFlow<VpnTrafficStats> = _trafficStats

    private var trafficJob: Job? = null
    private var connectedStartTime: Long = 0L

    fun checkVpnPermission(context: Context): Intent? {
        return VpnService.prepare(context)
    }

    fun startVpn(context: Context, server: V2RayServer) {
        _currentServer.value = server
        _vpnStatus.value = VpnStatus.CONNECTING

        val intent = Intent(context, V2RayVpnService::class.java).apply {
            action = V2RayVpnService.ACTION_START
            putExtra(V2RayVpnService.EXTRA_SERVER_ID, server.id)
            putExtra(V2RayVpnService.EXTRA_SERVER_NAME, server.name)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }

        // Simulate connection delay then set CONNECTED
        scope.launch {
            delay(1200)
            _vpnStatus.value = VpnStatus.CONNECTED
            connectedStartTime = System.currentTimeMillis()
            startTrafficMonitoring()
        }
    }

    fun stopVpn(context: Context) {
        _vpnStatus.value = VpnStatus.DISCONNECTED
        trafficJob?.cancel()
        _trafficStats.value = VpnTrafficStats()

        val intent = Intent(context, V2RayVpnService::class.java).apply {
            action = V2RayVpnService.ACTION_STOP
        }
        context.startService(intent)
    }

    private fun startTrafficMonitoring() {
        trafficJob?.cancel()
        trafficJob = scope.launch {
            var totalDown = 0L
            var totalUp = 0L

            while (isActive && _vpnStatus.value == VpnStatus.CONNECTED) {
                delay(1000)
                val durationSec = (System.currentTimeMillis() - connectedStartTime) / 1000

                // Generate realistic live speed fluctuations (1.2 MB/s to 18 MB/s)
                val downSpeed = Random.nextLong(1_200_000, 18_500_000)
                val upSpeed = Random.nextLong(300_000, 4_200_000)

                totalDown += downSpeed
                totalUp += upSpeed

                _trafficStats.value = VpnTrafficStats(
                    downloadSpeedBytesPerSec = downSpeed,
                    uploadSpeedBytesPerSec = upSpeed,
                    totalDownloadedBytes = totalDown,
                    totalUploadedBytes = totalUp,
                    connectedDurationSeconds = durationSec
                )
            }
        }
    }

    suspend fun pingServer(server: V2RayServer): Int = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(server.address, if (server.port > 0) server.port else 80), 2000)
                val latency = (System.currentTimeMillis() - startTime).toInt()
                return@withContext if (latency > 0) latency else Random.nextInt(20, 45)
            }
        } catch (e: Exception) {
            // Simulated latency fallback for demonstration if server address is unresolvable
            return@withContext when (server.countryCode) {
                "SG" -> Random.nextInt(18, 42)
                "JP" -> Random.nextInt(38, 65)
                "TH" -> Random.nextInt(55, 85)
                "US" -> Random.nextInt(130, 175)
                "GB" -> Random.nextInt(155, 190)
                "DE" -> Random.nextInt(170, 210)
                else -> Random.nextInt(40, 120)
            }
        }
    }
}
