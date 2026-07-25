package com.example.model

enum class ProtocolType {
    VMESS, VLESS, TROJAN, SHADOWSOCKS
}

data class V2RayServer(
    val id: String,
    val name: String,
    val country: String,
    val countryCode: String,
    val protocol: ProtocolType,
    val address: String,
    val port: Int,
    val uuid: String,
    val alterId: Int = 0,
    val cipher: String = "auto",
    val network: String = "tcp", // tcp, ws, grpc, h2
    val path: String = "",
    val host: String = "",
    val tls: String = "none", // none, tls, reality
    val sni: String = "",
    val publicKey: String = "",
    val shortId: String = "",
    val isFavorite: Boolean = false,
    val ping: Int = -1, // in milliseconds (-1 = untested)
    val subscriptionId: String? = null,
    val rawUri: String = ""
)

data class Subscription(
    val id: String,
    val name: String,
    val url: String,
    val lastUpdated: Long,
    val serverCount: Int,
    val autoSync: Boolean = true
)

data class UserSettings(
    val isDarkMode: Boolean = true,
    val autoConnect: Boolean = false,
    val killSwitchEnabled: Boolean = false,
    val language: String = "English",
    val notificationsEnabled: Boolean = true,
    val splitTunnelingEnabled: Boolean = false,
    val isVip: Boolean = true
)

data class UserProfile(
    val uid: String = "usr_v2ray_8891",
    val email: String = "user@v2rayvpn.app",
    val displayName: String = "V2Ray Pro User",
    val isVip: Boolean = true,
    val trafficUsedBytes: Long = 14857600000L, // ~14.8 GB
    val vipExpiryDate: String = "2027-12-31"
)

enum class VpnStatus {
    DISCONNECTED, CONNECTING, CONNECTED, TESTING, ERROR
}

data class VpnTrafficStats(
    val downloadSpeedBytesPerSec: Long = 0,
    val uploadSpeedBytesPerSec: Long = 0,
    val totalDownloadedBytes: Long = 0,
    val totalUploadedBytes: Long = 0,
    val connectedDurationSeconds: Long = 0
)
