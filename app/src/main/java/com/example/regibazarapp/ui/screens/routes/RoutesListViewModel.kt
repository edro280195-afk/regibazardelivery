package com.example.regibazarapp.ui.screens.routes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.regibazarapp.data.AdminLocationProvider
import com.example.regibazarapp.data.NetworkMonitor
import com.example.regibazarapp.data.SyncManager
import com.example.regibazarapp.data.TokenManager
import com.example.regibazarapp.data.local.AdminRoutesEntity
import com.example.regibazarapp.data.local.RouteDatabase
import com.example.regibazarapp.data.models.CamiAlertDto
import com.example.regibazarapp.data.models.CommonProductDto
import com.example.regibazarapp.data.models.RouteListDto
import com.example.regibazarapp.data.models.RoutesOverviewDto
import com.example.regibazarapp.data.network.NetworkModule
import com.example.regibazarapp.data.repository.AdminRoutesRepository
import com.example.regibazarapp.data.repository.RepositoryResult
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RoutesListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isMutating: Boolean = false,
    val routes: List<RouteListDto> = emptyList(),
    val overview: RoutesOverviewDto? = null,
    val error: String? = null,
    val notice: String? = null,
    val actionMessage: String? = null,
    val isOffline: Boolean = false,
    val camiAlerts: List<CamiAlertDto> = emptyList(),
    val commonProducts: List<CommonProductDto> = emptyList()
)

class RoutesListViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val repository = AdminRoutesRepository()
    private val locationProvider = AdminLocationProvider(application)
    private val routeDao = RouteDatabase.getInstance(application).routeDao()
    private val networkMonitor = NetworkMonitor(application)
    private val gson = Gson()

    private val _uiState = MutableStateFlow(RoutesListUiState())
    val uiState: StateFlow<RoutesListUiState> = _uiState.asStateFlow()

    init {
        ensureAuthToken()
        loadRoutes()
        loadOverview()
        loadCamiAlerts()
        loadCommonProducts()
        monitorNetwork()
        viewModelScope.launch {
            SyncManager.refreshFlow.collect {
                loadRoutes(showLoading = false)
                loadOverview()
            }
        }
    }

    private fun ensureAuthToken() {
        if (NetworkModule.jwtToken.isNullOrBlank()) {
            NetworkModule.jwtToken = tokenManager.getJwtTokenSync()
        }
    }

    fun loadRoutes(showLoading: Boolean = true) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = showLoading && it.routes.isEmpty(),
                    isRefreshing = !showLoading || it.routes.isNotEmpty(),
                    error = null,
                    notice = null
                )
            }

            when (val result = repository.getRoutes()) {
                is RepositoryResult.Success -> {
                    withContext(Dispatchers.IO) {
                        routeDao.upsertAdminRoutes(
                            AdminRoutesEntity(routesJson = gson.toJson(result.value))
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            routes = result.value,
                            error = null,
                            notice = null
                        )
                    }
                    loadOverview()
                }

                is RepositoryResult.Error -> loadCachedRoutes(result.message)
            }
        }
    }

    private fun loadOverview() {
        viewModelScope.launch {
            when (val result = repository.getRoutesOverview()) {
                is RepositoryResult.Success -> {
                    _uiState.update { it.copy(overview = result.value) }
                }
                is RepositoryResult.Error -> {
                    // Fallback silencioso si el API remoto aún no expone /routes/overview
                }
            }
        }
    }

    fun renameRoute(routeId: Int, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            when (val result = repository.renameRoute(routeId, trimmed)) {
                is RepositoryResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isMutating = false,
                            routes = current.routes.map { r ->
                                if (r.id == routeId) r.copy(name = result.value.name) else r
                            },
                            actionMessage = "Nombre actualizado a «${result.value.name}»"
                        )
                    }
                    SyncManager.triggerRefresh()
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            actionMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun optimizeRoute(routeId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            val location = locationProvider.getLastKnownLocation()
            when (
                val result = repository.optimizeRoute(
                    routeId = routeId,
                    latitude = location?.latitude,
                    longitude = location?.longitude
                )
            ) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            actionMessage = "Ruta #$routeId optimizada"
                        )
                    }
                    SyncManager.triggerRefresh()
                    loadRoutes(showLoading = false)
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(isMutating = false, actionMessage = result.message)
                    }
                }
            }
        }
    }

    fun deleteRoute(routeId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            when (val result = repository.deleteRoute(routeId)) {
                is RepositoryResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isMutating = false,
                            routes = current.routes.filterNot { it.id == routeId },
                            actionMessage = "Ruta #$routeId eliminada y pedidos liberados"
                        )
                    }
                    SyncManager.triggerRefresh()
                    loadOverview()
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(isMutating = false, actionMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    private suspend fun loadCachedRoutes(networkError: String) {
        val cached = withContext(Dispatchers.IO) {
            routeDao.getAdminRoutes()
        }

        if (cached == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = networkError
                )
            }
            return
        }

        val listType = object : TypeToken<List<RouteListDto>>() {}.type
        val cachedRoutes = runCatching {
            gson.fromJson<List<RouteListDto>>(cached.routesJson, listType)
        }.getOrDefault(emptyList())

        _uiState.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                routes = cachedRoutes,
                notice = "Modo offline: mostrando la última lista guardada"
            )
        }
    }

    private fun monitorNetwork() {
        viewModelScope.launch {
            var wasOffline = false
            networkMonitor.isOnline.collect { isOnline ->
                _uiState.update { it.copy(isOffline = !isOnline) }
                if (isOnline && wasOffline) {
                    loadRoutes(showLoading = false)
                    loadOverview()
                }
                wasOffline = !isOnline
            }
        }
    }

    private fun loadCamiAlerts() {
        viewModelScope.launch {
            runCatching { NetworkModule.adminApi.getCamiAlerts() }
                .getOrNull()
                ?.takeIf { it.isSuccessful }
                ?.body()
                ?.let { alerts ->
                    _uiState.update { it.copy(camiAlerts = alerts) }
                }
        }
    }

    private fun loadCommonProducts() {
        viewModelScope.launch {
            runCatching { NetworkModule.adminApi.getCommonProducts() }
                .getOrNull()
                ?.takeIf { it.isSuccessful }
                ?.body()
                ?.let { products ->
                    _uiState.update { it.copy(commonProducts = products) }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearJwtToken()
            NetworkModule.jwtToken = null
        }
    }
}
