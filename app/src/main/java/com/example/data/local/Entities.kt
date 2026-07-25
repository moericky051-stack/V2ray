package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ProtocolType
import com.example.model.Subscription
import com.example.model.V2RayServer

@Entity(tableName = "servers")
data class V2RayServerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val country: String,
    val countryCode: String,
    val protocol: String,
    val address: String,
    val port: Int,
    val uuid: String,
    val alterId: Int,
    val cipher: String,
    val network: String,
    val path: String,
    val host: String,
    val tls: String,
    val sni: String,
    val publicKey: String,
    val shortId: String,
    val isFavorite: Boolean,
    val ping: Int,
    val subscriptionId: String?,
    val rawUri: String
) {
    fun toDomain(): V2RayServer {
        return V2RayServer(
            id = id,
            name = name,
            country = country,
            countryCode = countryCode,
            protocol = try { ProtocolType.valueOf(protocol) } catch (e: Exception) { ProtocolType.VMESS },
            address = address,
            port = port,
            uuid = uuid,
            alterId = alterId,
            cipher = cipher,
            network = network,
            path = path,
            host = host,
            tls = tls,
            sni = sni,
            publicKey = publicKey,
            shortId = shortId,
            isFavorite = isFavorite,
            ping = ping,
            subscriptionId = subscriptionId,
            rawUri = rawUri
        )
    }

    companion object {
        fun fromDomain(server: V2RayServer): V2RayServerEntity {
            return V2RayServerEntity(
                id = server.id,
                name = server.name,
                country = server.country,
                countryCode = server.countryCode,
                protocol = server.protocol.name,
                address = server.address,
                port = server.port,
                uuid = server.uuid,
                alterId = server.alterId,
                cipher = server.cipher,
                network = server.network,
                path = server.path,
                host = server.host,
                tls = server.tls,
                sni = server.sni,
                publicKey = server.publicKey,
                shortId = server.shortId,
                isFavorite = server.isFavorite,
                ping = server.ping,
                subscriptionId = server.subscriptionId,
                rawUri = server.rawUri
            )
        }
    }
}

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    val lastUpdated: Long,
    val serverCount: Int,
    val autoSync: Boolean
) {
    fun toDomain(): Subscription = Subscription(id, name, url, lastUpdated, serverCount, autoSync)

    companion object {
        fun fromDomain(sub: Subscription): SubscriptionEntity =
            SubscriptionEntity(sub.id, sub.name, sub.url, sub.lastUpdated, sub.serverCount, sub.autoSync)
    }
}
