package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AuthRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.V2RayRepository
import com.example.model.*
import com.example.parser.V2RayUriParser
import com.example.vpn.V2RayVpnManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class V2RayViewModel(application: Application) : AndroidViewModel(application) {

    val v2rayRepository = V2RayRepository(application)
    val settingsRepository = SettingsRepository(application)
    val authRepository = AuthRepository()

    val vpnStatus: StateFlow<VpnStatus> = V2RayVpnManager.vpnStatus
    val trafficStats: StateFlow<VpnTrafficStats> = V2RayVpnManager.trafficStats
    val userSettings: StateFlow<UserSettings> = settingsRepository.settings
    val currentUser: StateFlow<UserProfile?> = authRepository.currentUser

    val servers: StateFlow<List<V2RayServer>> = v2rayRepository.allServers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val favoriteServers: StateFlow<List<V2RayServer>> = v2rayRepository.favoriteServers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val subscriptions: StateFlow<List<Subscription>> = v2rayRepository.subscriptions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _selectedServer = MutableStateFlow<V2RayServer?>(null)
    val selectedServer: StateFlow<V2RayServer?> = _selectedServer

    val searchQuery = MutableStateFlow("")
    val selectedCountryFilter = MutableStateFlow("All")

    val filteredServers: StateFlow<List<V2RayServer>> = combine(
        servers,
        searchQuery,
        selectedCountryFilter
    ) { serverList, query, country ->
        serverList.filter { server ->
            val matchesQuery = query.isBlank() ||
                    server.name.contains(query, ignoreCase = true) ||
                    server.country.contains(query, ignoreCase = true) ||
                    server.address.contains(query, ignoreCase = true) ||
                    server.protocol.name.contains(query, ignoreCase = true)

            val matchesCountry = when (country) {
                "All" -> true
                "Favorites" -> server.isFavorite
                else -> server.country.equals(country, ignoreCase = true)
            }

            matchesQuery && matchesCountry
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            v2rayRepository.initializeDefaultServersIfEmpty()
            servers.collect { list ->
                if (_selectedServer.value == null && list.isNotEmpty()) {
                    _selectedServer.value = list.first()
                }
            }
        }
    }

    fun selectServer(server: V2RayServer) {
        _selectedServer.value = server
    }

    fun toggleVpn() {
        val current = _selectedServer.value ?: return
        if (vpnStatus.value == VpnStatus.CONNECTED || vpnStatus.value == VpnStatus.CONNECTING) {
            V2RayVpnManager.stopVpn(getApplication())
        } else {
            V2RayVpnManager.startVpn(getApplication(), current)
        }
    }

    fun toggleFavorite(server: V2RayServer) {
        viewModelScope.launch {
            v2rayRepository.toggleFavorite(server)
        }
    }

    fun testServerPing(server: V2RayServer) {
        viewModelScope.launch {
            val pingMs = V2RayVpnManager.pingServer(server)
            v2rayRepository.updatePing(server.id, pingMs)
            if (_selectedServer.value?.id == server.id) {
                _selectedServer.value = _selectedServer.value?.copy(ping = pingMs)
            }
        }
    }

    fun testAllPings() {
        viewModelScope.launch {
            servers.value.forEach { server ->
                val pingMs = V2RayVpnManager.pingServer(server)
                v2rayRepository.updatePing(server.id, pingMs)
            }
        }
    }

    fun importConfigUri(uriString: String): Boolean {
        val parsed = V2RayUriParser.parseUri(uriString)
        return if (parsed != null) {
            viewModelScope.launch {
                v2rayRepository.insertServer(parsed)
                _selectedServer.value = parsed
            }
            true
        } else {
            false
        }
    }

    fun importSubscriptionContent(content: String): Int {
        val list = V2RayUriParser.parseSubscriptionContent(content)
        if (list.isNotEmpty()) {
            viewModelScope.launch {
                v2rayRepository.insertServers(list)
            }
        }
        return list.size
    }

    fun addSubscription(name: String, url: String) {
        viewModelScope.launch {
            v2rayRepository.addSubscription(name, url)
        }
    }

    fun deleteSubscription(subId: String) {
        viewModelScope.launch {
            v2rayRepository.deleteSubscription(subId)
        }
    }

    fun deleteServer(serverId: String) {
        viewModelScope.launch {
            v2rayRepository.deleteServer(serverId)
            if (_selectedServer.value?.id == serverId) {
                _selectedServer.value = servers.value.firstOrNull { it.id != serverId }
            }
        }
    }
}
