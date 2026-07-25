package com.example.parser

import com.example.model.ProtocolType
import com.example.model.V2RayServer
import org.json.JSONArray
import org.json.JSONObject

object V2RayConfigGenerator {

    fun generateJsonConfig(server: V2RayServer): String {
        val root = JSONObject()

        // Log section
        val log = JSONObject().apply {
            put("loglevel", "warning")
        }
        root.put("log", log)

        // Inbounds section (SOCKS5 / HTTP local proxy)
        val inbounds = JSONArray().apply {
            put(JSONObject().apply {
                put("port", 10808)
                put("protocol", "socks")
                put("listen", "127.0.0.1")
                put("settings", JSONObject().apply {
                    put("auth", "noauth")
                    put("udp", true)
                })
            })
            put(JSONObject().apply {
                put("port", 10809)
                put("protocol", "http")
                put("listen", "127.0.0.1")
            })
        }
        root.put("inbounds", inbounds)

        // Outbound section for proxy server
        val outboundProxy = JSONObject().apply {
            put("tag", "proxy")
            put("protocol", server.protocol.name.lowercase())

            val settings = JSONObject()
            when (server.protocol) {
                ProtocolType.VMESS -> {
                    val vnext = JSONArray().apply {
                        put(JSONObject().apply {
                            put("address", server.address)
                            put("port", server.port)
                            put("users", JSONArray().apply {
                                put(JSONObject().apply {
                                    put("id", server.uuid)
                                    put("alterId", server.alterId)
                                    put("security", server.cipher)
                                })
                            })
                        })
                    }
                    settings.put("vnext", vnext)
                }
                ProtocolType.VLESS -> {
                    val vnext = JSONArray().apply {
                        put(JSONObject().apply {
                            put("address", server.address)
                            put("port", server.port)
                            put("users", JSONArray().apply {
                                put(JSONObject().apply {
                                    put("id", server.uuid)
                                    put("encryption", "none")
                                })
                            })
                        })
                    }
                    settings.put("vnext", vnext)
                }
                ProtocolType.TROJAN -> {
                    val servers = JSONArray().apply {
                        put(JSONObject().apply {
                            put("address", server.address)
                            put("port", server.port)
                            put("password", server.uuid)
                        })
                    }
                    settings.put("servers", servers)
                }
                ProtocolType.SHADOWSOCKS -> {
                    val servers = JSONArray().apply {
                        put(JSONObject().apply {
                            put("address", server.address)
                            put("port", server.port)
                            put("method", server.cipher)
                            put("password", server.uuid)
                        })
                    }
                    settings.put("servers", servers)
                }
            }
            put("settings", settings)

            // StreamSettings (TLS / WS / gRPC)
            val streamSettings = JSONObject().apply {
                put("network", server.network)
                if (server.tls != "none") {
                    put("security", server.tls)
                    put("tlsSettings", JSONObject().apply {
                        put("serverName", if (server.sni.isNotEmpty()) server.sni else server.address)
                        put("allowInsecure", false)
                    })
                }
                if (server.network == "ws" && server.path.isNotEmpty()) {
                    put("wsSettings", JSONObject().apply {
                        put("path", server.path)
                        if (server.host.isNotEmpty()) {
                            put("headers", JSONObject().apply { put("Host", server.host) })
                        }
                    })
                }
            }
            put("streamSettings", streamSettings)
        }

        val outbounds = JSONArray().apply {
            put(outboundProxy)
            put(JSONObject().apply {
                put("tag", "direct")
                put("protocol", "freedom")
            })
            put(JSONObject().apply {
                put("tag", "block")
                put("protocol", "blackhole")
            })
        }
        root.put("outbounds", outbounds)

        return root.toString(2)
    }
}
