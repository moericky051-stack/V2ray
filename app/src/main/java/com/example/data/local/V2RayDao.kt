package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface V2RayDao {
    @Query("SELECT * FROM servers ORDER BY isFavorite DESC, ping ASC, name ASC")
    fun getAllServers(): Flow<List<V2RayServerEntity>>

    @Query("SELECT * FROM servers WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteServers(): Flow<List<V2RayServerEntity>>

    @Query("SELECT * FROM servers WHERE country = :country ORDER BY ping ASC")
    fun getServersByCountry(country: String): Flow<List<V2RayServerEntity>>

    @Query("SELECT * FROM servers WHERE id = :id LIMIT 1")
    suspend fun getServerById(id: String): V2RayServerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: V2RayServerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServers(servers: List<V2RayServerEntity>)

    @Query("UPDATE servers SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE servers SET ping = :pingMs WHERE id = :id")
    suspend fun updatePing(id: String, pingMs: Int)

    @Query("DELETE FROM servers WHERE id = :id")
    suspend fun deleteServer(id: String)

    @Query("DELETE FROM servers WHERE subscriptionId = :subId")
    suspend fun deleteServersBySubscription(subId: String)

    @Query("DELETE FROM servers")
    suspend fun deleteAllServers()

    // Subscriptions
    @Query("SELECT * FROM subscriptions ORDER BY lastUpdated DESC")
    fun getAllSubscriptions(): Flow<List<SubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: SubscriptionEntity)

    @Query("DELETE FROM subscriptions WHERE id = :id")
    suspend fun deleteSubscription(id: String)
}
