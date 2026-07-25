package com.example.parser

import android.util.Base64
import com.example.model.ProtocolType
import com.example.model.V2RayServer
import org.json.JSONObject
import java.net.URI
import java.net.URLDecoder
import java.util.UUID

object V2RayUriParser {

    fun parseUri(uriString: String): V2RayServer? {
        val trimmed = uriString.trim()
        return when {
            trimmed.startsWith("vmess://", ignoreCase = true) -> parseVMess(trimmed)
            trimmed.startsWith("vless://", ignoreCase = true) -> parseVLess(trimmed)
            trimmed.startsWith("trojan://", ignoreCase = true) -> parseTrojan(trimmed)
            trimmed.startsWith("ss://", ignoreCase = true) -> parseShadowsocks(trimmed)
            else -> null
        }
    }

    private fun parseVMess(uri: String): V2RayServer? {
        return try {
            val base64Part = uri.substring(8)
            val decodedJson = String(Base64.decode(base64Part, Base64.NO_WRAP or Base64.URL_SAFE))
            val json = JSONObject(decodedJson)

            val address = json.optString("add", "127.0.0.1")
            val port = json.optInt("port", 443)
            val uuid = json.optString("id", UUID.randomUUID().toString())
            val ps = json.optString("ps", "VMess Server")
            val net = json.optString("net", "tcp")
            val path = json.optString("path", "")
            val host = json.optString("host", "")
            val tls = json.optString("tls", "none")

            V2RayServer(
                id = UUID.randomUUID().toString(),
                name = ps,
                country = detectCountryFromName(ps),
                countryCode = detectCountryCodeFromName(ps),
                protocol = ProtocolType.VMESS,
                address = address,
                port = port,
                uuid = uuid,
                alterId = json.optInt("aid", 0),
                cipher = json.optString("scy", "auto"),
                network = net,
                path = path,
                host = host,
                tls = tls,
                rawUri = uri
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun parseVLess(uriString: String): V2RayServer? {
        return try {
            val uri = URI(uriString)
            val uuid = uri.userInfo ?: UUID.randomUUID().toString()
            val host = uri.host ?: "127.0.0.1"
            val port = if (uri.port != -1) uri.port else 443
            val fragment = if (!uri.fragment.isNullOrEmpty()) URLDecoder.decode(uri.fragment, "UTF-8") else "VLESS Server"

            val queryParams = parseQueryParams(uri.query ?: "")

            V2RayServer(
                id = UUID.randomUUID().toString(),
                name = fragment,
                country = detectCountryFromName(fragment),
                countryCode = detectCountryCodeFromName(fragment),
                protocol = ProtocolType.VLESS,
                address = host,
                port = port,
                uuid = uuid,
                network = queryParams["type"] ?: "tcp",
                path = queryParams["path"] ?: "",
                host = queryParams["host"] ?: "",
                tls = queryParams["security"] ?: "none",
                sni = queryParams["sni"] ?: "",
                publicKey = queryParams["pbk"] ?: "",
                shortId = queryParams["sid"] ?: "",
                rawUri = uriString
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun parseTrojan(uriString: String): V2RayServer? {
        return try {
            val uri = URI(uriString)
            val password = uri.userInfo ?: ""
            val host = uri.host ?: "127.0.0.1"
            val port = if (uri.port != -1) uri.port else 443
            val fragment = if (!uri.fragment.isNullOrEmpty()) URLDecoder.decode(uri.fragment, "UTF-8") else "Trojan Server"

            val queryParams = parseQueryParams(uri.query ?: "")

            V2RayServer(
                id = UUID.randomUUID().toString(),
                name = fragment,
                country = detectCountryFromName(fragment),
                countryCode = detectCountryCodeFromName(fragment),
                protocol = ProtocolType.TROJAN,
                address = host,
                port = port,
                uuid = password,
                network = queryParams["type"] ?: "tcp",
                path = queryParams["path"] ?: "",
                sni = queryParams["sni"] ?: host,
                tls = "tls",
                rawUri = uriString
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun parseShadowsocks(uriString: String): V2RayServer? {
        return try {
            val uri = URI(uriString)
            val fragment = if (!uri.fragment.isNullOrEmpty()) URLDecoder.decode(uri.fragment, "UTF-8") else "Shadowsocks Server"
            val host = uri.host ?: "127.0.0.1"
            val port = if (uri.port != -1) uri.port else 8388

            V2RayServer(
                id = UUID.randomUUID().toString(),
                name = fragment,
                country = detectCountryFromName(fragment),
                countryCode = detectCountryCodeFromName(fragment),
                protocol = ProtocolType.SHADOWSOCKS,
                address = host,
                port = port,
                uuid = uri.userInfo ?: "password",
                cipher = "aes-256-gcm",
                rawUri = uriString
            )
        } catch (e: Exception) {
            null
        }
    }

    fun parseSubscriptionContent(content: String): List<V2RayServer> {
        val servers = mutableListOf<V2RayServer>()
        val decoded = try {
            String(Base64.decode(content.trim(), Base64.NO_WRAP or Base64.DEFAULT))
        } catch (e: Exception) {
            content
        }

        decoded.lineSequence().forEach { line ->
            val parsed = parseUri(line.trim())
            if (parsed != null) {
                servers.add(parsed)
            }
        }
        return servers
    }

    private fun parseQueryParams(query: String): Map<String, String> {
        if (query.isEmpty()) return emptyMap()
        return query.split("&").mapNotNull {
            val parts = it.split("=")
            if (parts.size == 2) parts[0] to URLDecoder.decode(parts[1], "UTF-8") else null
        }.toMap()
    }

    private fun detectCountryFromName(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("jp") || lower.contains("japan") || lower.contains("tokyo") || lower.contains("osaka") -> "Japan"
            lower.contains("sg") || lower.contains("singapore") -> "Singapore"
            lower.contains("us") || lower.contains("united states") || lower.contains("america") || lower.contains("california") -> "United States"
            lower.contains("th") || lower.contains("thailand") || lower.contains("bangkok") -> "Thailand"
            lower.contains("de") || lower.contains("germany") || lower.contains("frankfurt") -> "Germany"
            lower.contains("uk") || lower.contains("united kingdom") || lower.contains("london") -> "United Kingdom"
            else -> "Global"
        }
    }

    private fun detectCountryCodeFromName(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("jp") || lower.contains("japan") || lower.contains("tokyo") || lower.contains("osaka") -> "JP"
            lower.contains("sg") || lower.contains("singapore") -> "SG"
            lower.contains("us") || lower.contains("united states") || lower.contains("america") || lower.contains("california") -> "US"
            lower.contains("th") || lower.contains("thailand") || lower.contains("bangkok") -> "TH"
            lower.contains("de") || lower.contains("germany") || lower.contains("frankfurt") -> "DE"
            lower.contains("uk") || lower.contains("united kingdom") || lower.contains("london") -> "GB"
            else -> "UN"
        }
    }

    fun getInitialServers(): List<V2RayServer> {
        return listOf(
            V2RayServer(
                id = "srv_jp_01",
                name = "Tokyo #1 [High-Speed VIP]",
                country = "Japan",
                countryCode = "JP",
                protocol = ProtocolType.VMESS,
                address = "jp-tokyo-01.v2rayvpn.net",
                port = 443,
                uuid = "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
                alterId = 0,
                cipher = "auto",
                network = "ws",
                path = "/v2ray-jp",
                tls = "tls",
                sni = "jp-tokyo-01.v2rayvpn.net",
                isFavorite = true,
                ping = 45
            ),
            V2RayServer(
                id = "srv_jp_02",
                name = "Osaka #2 [Gaming Route]",
                country = "Japan",
                countryCode = "JP",
                protocol = ProtocolType.VLESS,
                address = "jp-osaka-02.v2rayvpn.net",
                port = 443,
                uuid = "b2c3d4e5-f6a7-8b9c-0d1e-2f3a4b5c6d7e",
                network = "grpc",
                tls = "reality",
                sni = "jp-osaka-02.v2rayvpn.net",
                publicKey = "q1w2e3r4t5y6u7i8o9p0a1s2d3f4g5h6",
                ping = 52
            ),
            V2RayServer(
                id = "srv_sg_01",
                name = "Singapore #1 [Ultra Low Ping]",
                country = "Singapore",
                countryCode = "SG",
                protocol = ProtocolType.TROJAN,
                address = "sg-singapore-01.v2rayvpn.net",
                port = 443,
                uuid = "sg_secret_pass_2026",
                network = "tcp",
                tls = "tls",
                sni = "sg-singapore-01.v2rayvpn.net",
                isFavorite = true,
                ping = 28
            ),
            V2RayServer(
                id = "srv_us_01",
                name = "Los Angeles #1 [Streaming Unblock]",
                country = "United States",
                countryCode = "US",
                protocol = ProtocolType.VMESS,
                address = "us-la-01.v2rayvpn.net",
                port = 8443,
                uuid = "c3d4e5f6-a7b8-9c0d-1e2f-3a4b5c6d7e8f",
                network = "ws",
                path = "/stream-us",
                tls = "tls",
                ping = 142
            ),
            V2RayServer(
                id = "srv_th_01",
                name = "Bangkok #1 [Fast Local]",
                country = "Thailand",
                countryCode = "TH",
                protocol = ProtocolType.VLESS,
                address = "th-bangkok-01.v2rayvpn.net",
                port = 443,
                uuid = "d4e5f6a7-b89c-0d1e-2f3a-4b5c6d7e8f9a",
                network = "tcp",
                tls = "tls",
                ping = 68
            ),
            V2RayServer(
                id = "srv_de_01",
                name = "Frankfurt #1 [EU Privacy Node]",
                country = "Germany",
                countryCode = "DE",
                protocol = ProtocolType.SHADOWSOCKS,
                address = "de-frankfurt-01.v2rayvpn.net",
                port = 8388,
                uuid = "ss_pass_frankfurt_2026",
                cipher = "aes-256-gcm",
                ping = 185
            ),
            V2RayServer(
                id = "srv_uk_01",
                name = "London #1 [BBC & Premier League]",
                country = "United Kingdom",
                countryCode = "GB",
                protocol = ProtocolType.TROJAN,
                address = "uk-london-01.v2rayvpn.net",
                port = 443,
                uuid = "uk_trojan_pass_998",
                network = "ws",
                tls = "tls",
                ping = 165
            )
        )
    }
}
