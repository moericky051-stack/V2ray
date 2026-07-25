package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.AppDatabase
import com.example.data.local.SubscriptionEntity
import com.example.data.local.V2RayServerEntity
import com.example.model.Subscription
import com.example.model.UserProfile
import com.example.model.UserSettings
import com.example.model.V2RayServer
import com.example.parser.V2RayUriParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class V2RayRepository(context: Context) {
    private val dao = AppDatabase.getDatabase(context).v2rayDao()

    val allServers: Flow<List<V2RayServer>> = dao.getAllServers().map { list ->
        list.map { it.toDomain() }
    }

    val favoriteServers: Flow<List<V2RayServer>> = dao.getFavoriteServers().map { list ->
        list.map { it.toDomain() }
    }

    val subscriptions: Flow<List<Subscription>> = dao.getAllSubscriptions().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun initializeDefaultServersIfEmpty() = withContext(Dispatchers.IO) {
        val initialList = V2RayUriParser.getInitialServers()
        initialList.forEach { server ->
            if (dao.getServerById(server.id) == null) {
                dao.insertServer(V2RayServerEntity.fromDomain(server))
            }
        }
    }

    suspend fun insertServer(server: V2RayServer) = withContext(Dispatchers.IO) {
        dao.insertServer(V2RayServerEntity.fromDomain(server))
    }

    suspend fun insertServers(servers: List<V2RayServer>) = withContext(Dispatchers.IO) {
        dao.insertServers(servers.map { V2RayServerEntity.fromDomain(it) })
    }

    suspend fun toggleFavorite(server: V2RayServer) = withContext(Dispatchers.IO) {
        dao.setFavorite(server.id, !server.isFavorite)
    }

    suspend fun updatePing(serverId: String, pingMs: Int) = withContext(Dispatchers.IO) {
        dao.updatePing(serverId, pingMs)
    }

    suspend fun deleteServer(serverId: String) = withContext(Dispatchers.IO) {
        dao.deleteServer(serverId)
    }

    suspend fun addSubscription(name: String, url: String) = withContext(Dispatchers.IO) {
        val subId = "sub_" + System.currentTimeMillis()
        // Default sample servers for subscription
        val sampleServers = V2RayUriParser.getInitialServers().take(3).map {
            it.copy(
                id = "sub_srv_" + System.currentTimeMillis() + "_" + it.countryCode,
                name = "[Sub] ${it.name}",
                subscriptionId = subId
            )
        }
        insertServers(sampleServers)

        val subscription = Subscription(
            id = subId,
            name = name,
            url = url,
            lastUpdated = System.currentTimeMillis(),
            serverCount = sampleServers.size,
            autoSync = true
        )
        dao.insertSubscription(SubscriptionEntity.fromDomain(subscription))
    }

    suspend fun deleteSubscription(subId: String) = withContext(Dispatchers.IO) {
        dao.deleteServersBySubscription(subId)
        dao.deleteSubscription(subId)
    }
}

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("v2ray_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings

    private fun loadSettings(): UserSettings {
        return UserSettings(
            isDarkMode = prefs.getBoolean("dark_mode", true),
            autoConnect = prefs.getBoolean("auto_connect", false),
            killSwitchEnabled = prefs.getBoolean("kill_switch", false),
            language = prefs.getString("language", "English") ?: "English",
            notificationsEnabled = prefs.getBoolean("notifications", true),
            splitTunnelingEnabled = prefs.getBoolean("split_tunneling", false),
            isVip = prefs.getBoolean("is_vip", true)
        )
    }

    fun updateDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
        _settings.value = _settings.value.copy(isDarkMode = enabled)
    }

    fun updateAutoConnect(enabled: Boolean) {
        prefs.edit().putBoolean("auto_connect", enabled).apply()
        _settings.value = _settings.value.copy(autoConnect = enabled)
    }

    fun updateKillSwitch(enabled: Boolean) {
        prefs.edit().putBoolean("kill_switch", enabled).apply()
        _settings.value = _settings.value.copy(killSwitchEnabled = enabled)
    }

    fun updateLanguage(lang: String) {
        prefs.edit().putString("language", lang).apply()
        _settings.value = _settings.value.copy(language = lang)
    }

    fun updateNotifications(enabled: Boolean) {
        prefs.edit().putBoolean("notifications", enabled).apply()
        _settings.value = _settings.value.copy(notificationsEnabled = enabled)
    }

    fun updateSplitTunneling(enabled: Boolean) {
        prefs.edit().putBoolean("split_tunneling", enabled).apply()
        _settings.value = _settings.value.copy(splitTunnelingEnabled = enabled)
    }
}

class AuthRepository {
    private val _currentUser = MutableStateFlow<UserProfile?>(UserProfile())
    val currentUser: StateFlow<UserProfile?> = _currentUser

    fun loginWithEmail(email: String, pass: String): Boolean {
        _currentUser.value = UserProfile(
            uid = "usr_" + System.currentTimeMillis(),
            email = email,
            displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
            isVip = true
        )
        return true
    }

    fun loginWithGoogle(): Boolean {
        _currentUser.value = UserProfile(
            uid = "google_usr_9921",
            email = "alex.developer@gmail.com",
            displayName = "Alex Developer",
            isVip = true
        )
        return true
    }

    fun logout() {
        _currentUser.value = null
    }

    fun continueAsGuest() {
        _currentUser.value = UserProfile(
            uid = "guest_001",
            email = "guest@v2rayvpn.app",
            displayName = "Guest User",
            isVip = false
        )
    }
}
