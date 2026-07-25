package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ProtocolType
import com.example.model.V2RayServer
import com.example.model.VpnStatus
import com.example.model.VpnTrafficStats
import com.example.ui.V2RayViewModel
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: V2RayViewModel,
    onNavigateToServerList: () -> Unit,
    onNavigateToImport: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val vpnStatus by viewModel.vpnStatus.collectAsStateWithLifecycle()
    val currentServer by viewModel.selectedServer.collectAsStateWithLifecycle()
    val trafficStats by viewModel.trafficStats.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Pulse animation for the connect button
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (vpnStatus == VpnStatus.CONNECTED) 1.15f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "V2RAY VPN PRO",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (vpnStatus == VpnStatus.CONNECTED) "Secured • Anti-Censorship" else "Protection Disabled",
                    fontSize = 12.sp,
                    color = if (vpnStatus == VpnStatus.CONNECTED) ConnectedGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Power Connect Button Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentAlignment = Alignment.Center
        ) {
            // Animated outer glowing aura ring
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                when (vpnStatus) {
                                    VpnStatus.CONNECTED -> ConnectedGreen.copy(alpha = 0.35f)
                                    VpnStatus.CONNECTING -> WarningYellow.copy(alpha = 0.35f)
                                    else -> NeonCyan.copy(alpha = 0.15f)
                                },
                                Color.Transparent
                            )
                        )
                    )
            )

            // Main Clickable Power Button
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = when (vpnStatus) {
                                VpnStatus.CONNECTED -> listOf(ConnectedGreen, Color(0xFF00B0FF))
                                VpnStatus.CONNECTING -> listOf(WarningYellow, Color(0xFFFF9100))
                                else -> listOf(Color(0xFF21262D), Color(0xFF161B22))
                            }
                        )
                    )
                    .border(
                        width = 3.dp,
                        brush = Brush.verticalGradient(
                            colors = when (vpnStatus) {
                                VpnStatus.CONNECTED -> listOf(ConnectedGreen, NeonCyan)
                                VpnStatus.CONNECTING -> listOf(WarningYellow, Color.White)
                                else -> listOf(Color(0xFF30363D), Color(0xFF484F58))
                            }
                        ),
                        shape = CircleShape
                    )
                    .clickable {
                        viewModel.toggleVpn()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Connect Button",
                        tint = if (vpnStatus == VpnStatus.CONNECTED || vpnStatus == VpnStatus.CONNECTING) Color(0xFF0D1117) else NeonCyan,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (vpnStatus) {
                            VpnStatus.CONNECTED -> "STOP"
                            VpnStatus.CONNECTING -> "WAIT"
                            else -> "CONNECT"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (vpnStatus == VpnStatus.CONNECTED || vpnStatus == VpnStatus.CONNECTING) Color(0xFF0D1117) else Color.White
                    )
                }
            }
        }

        // Connection Timer & Status Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        when (vpnStatus) {
                            VpnStatus.CONNECTED -> ConnectedGreen.copy(alpha = 0.15f)
                            VpnStatus.CONNECTING -> WarningYellow.copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                when (vpnStatus) {
                                    VpnStatus.CONNECTED -> ConnectedGreen
                                    VpnStatus.CONNECTING -> WarningYellow
                                    else -> DisconnectedRed
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (vpnStatus) {
                            VpnStatus.CONNECTED -> "CONNECTED • ${formatDuration(trafficStats.connectedDurationSeconds)}"
                            VpnStatus.CONNECTING -> "CONNECTING..."
                            else -> "DISCONNECTED"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (vpnStatus) {
                            VpnStatus.CONNECTED -> ConnectedGreen
                            VpnStatus.CONNECTING -> WarningYellow
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Speed Meters (Download & Upload)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SpeedCard(
                title = "DOWNLOAD",
                speedText = formatSpeed(trafficStats.downloadSpeedBytesPerSec),
                totalText = "Total: ${formatDataSize(trafficStats.totalDownloadedBytes)}",
                icon = Icons.Default.ArrowDownward,
                accentColor = NeonCyan,
                modifier = Modifier.weight(1f)
            )

            SpeedCard(
                title = "UPLOAD",
                speedText = formatSpeed(trafficStats.uploadSpeedBytesPerSec),
                totalText = "Total: ${formatDataSize(trafficStats.totalUploadedBytes)}",
                icon = Icons.Default.ArrowUpward,
                accentColor = ConnectedGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Server Card
        currentServer?.let { server ->
            ServerSelectorCard(
                server = server,
                onSelectServer = onNavigateToServerList,
                onPingTest = { viewModel.testServerPing(server) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Traffic Graph Canvas
        TrafficGraphCard(stats = trafficStats, vpnStatus = vpnStatus)

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionButton(
                title = "Import Config",
                icon = Icons.Default.QrCodeScanner,
                onClick = onNavigateToImport,
                modifier = Modifier.weight(1f)
            )

            QuickActionButton(
                title = "Ping All Nodes",
                icon = Icons.Default.NetworkCheck,
                onClick = { viewModel.testAllPings() },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AdMob Banner Placeholder Card
        AdMobCard()
    }
}

@Composable
fun SpeedCard(
    title: String,
    speedText: String,
    totalText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = speedText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = totalText,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun ServerSelectorCard(
    server: V2RayServer,
    onSelectServer: () -> Unit,
    onPingTest: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectServer() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Flag badge
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getFlagEmoji(server.countryCode),
                        fontSize = 22.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = server.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = NeonCyan.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = server.protocol.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (server.ping > 0) "${server.ping} ms" else "Test Ping",
                            fontSize = 12.sp,
                            color = when {
                                server.ping in 1..100 -> ConnectedGreen
                                server.ping > 200 -> DisconnectedRed
                                server.ping > 100 -> WarningYellow
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.clickable { onPingTest() }
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Select Server",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TrafficGraphCard(
    stats: VpnTrafficStats,
    vpnStatus: VpnStatus
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "REAL-TIME TRAFFIC MONITOR",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            ) {
                val path = Path()
                val width = size.width
                val height = size.height

                path.moveTo(0f, height * 0.7f)
                val points = if (vpnStatus == VpnStatus.CONNECTED) {
                    listOf(0.7f, 0.4f, 0.65f, 0.2f, 0.5f, 0.3f, 0.8f, 0.45f, 0.25f, 0.6f)
                } else {
                    listOf(0.85f, 0.85f, 0.85f, 0.85f, 0.85f, 0.85f, 0.85f, 0.85f)
                }

                val step = width / (points.size - 1)
                points.forEachIndexed { i, factor ->
                    path.lineTo(i * step, height * factor)
                }

                drawPath(
                    path = path,
                    color = if (vpnStatus == VpnStatus.CONNECTED) NeonCyan else Color.Gray,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = Brush.horizontalGradient(listOf(NeonCyan, CyanGlow))
        )
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = NeonCyan, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AdMobCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161B22)),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(Color(0xFF30363D), Color(0xFF21262D))))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = WarningYellow.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "AD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarningYellow,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Upgrade to V2Ray VIP",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Remove ads & unlock 10Gbps dedicated nodes",
                        fontSize = 11.sp,
                        color = Color(0xFF8B949E)
                    )
                }
            }
        }
    }
}

fun formatSpeed(bytesPerSec: Long): String {
    val mbps = bytesPerSec / (1024.0 * 1024.0)
    return if (mbps >= 1.0) {
        String.format("%.1f MB/s", mbps)
    } else {
        val kbps = bytesPerSec / 1024.0
        String.format("%.0f KB/s", kbps)
    }
}

fun formatDataSize(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) {
        String.format("%.2f GB", mb / 1024.0)
    } else {
        String.format("%.1f MB", mb)
    }
}

fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}

fun getFlagEmoji(countryCode: String): String {
    return when (countryCode.uppercase()) {
        "JP" -> "🇯🇵"
        "SG" -> "🇸🇬"
        "US" -> "🇺🇸"
        "TH" -> "🇹🇭"
        "DE" -> "🇩🇪"
        "GB" -> "🇬🇧"
        else -> "🌐"
    }
}
