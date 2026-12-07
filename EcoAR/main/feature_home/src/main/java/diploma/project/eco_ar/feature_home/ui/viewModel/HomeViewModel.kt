package diploma.project.eco_ar.feature_home.ui.viewModel

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import diploma.project.eco_ar.core.data.repository.WeatherDataRepository
import diploma.project.eco_ar.core.domain.string.StringProvider
import diploma.project.eco_ar.feature_home.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@SuppressLint("MissingPermission")
class HomeViewModel(
    private val applicationContext: Context,
    private val weatherDataRepository: WeatherDataRepository,
    private val stringProvider: StringProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<HomeEvent>()
    val events = _events.receiveAsFlow()

    private var getRecommendationsJob: Job? = null

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.LoadData -> loadData()
            HomeAction.GetRecommendations -> getRecommendations()
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            val client = LocationServices.getFusedLocationProviderClient(applicationContext)

            val (latitude, longitude) = try {
                val location = client.lastLocation.await()
                val coordinates = location?.let { it.latitude to it.longitude }

                coordinates ?: let { null to null }
            } catch (e: Exception) {
                e.printStackTrace()

                null to null
            }

            if (latitude == null || longitude == null) {
                _events.send(HomeEvent.FetchReportFailure(stringProvider.provide(R.string.error_fetching_location)))
                return@launch
            }

            weatherDataRepository.getReportBundleForLocation(latitude, longitude)
                .onSuccess { (air, soil, water) ->
                    _uiState.update {
                        it.copy(
                            airReport = air,
                            soilReport = soil,
                            waterReport = water
                        )
                    }
                }
                .onFailure {
                    _events.send(HomeEvent.FetchReportFailure(it.message))
                }
        }
    }

    private fun getRecommendations() {
        if (getRecommendationsJob?.isActive == true) return

        getRecommendationsJob = viewModelScope.launch {
            val client = LocationServices.getFusedLocationProviderClient(applicationContext)

            val (latitude, longitude) = try {
                val location = client.lastLocation.await()
                val coordinates = location?.let { it.latitude to it.longitude }

                coordinates ?: let { null to null }
            } catch (e: Exception) {
                e.printStackTrace()

                null to null
            }

            if (latitude == null || longitude == null) {
                _events.send(HomeEvent.GetRecommendationsFailure(stringProvider.provide(R.string.error_fetching_location)))
                return@launch
            }

            weatherDataRepository.getRecommendationBundleForLocation(latitude, longitude)
                .onSuccess { (air, soil, water) ->
                    _uiState.update {
                        it.copy(
                            airRecommendation = air,
                            soilRecommendation = soil,
                            waterRecommendation = water
                        )
                    }
                }
                .onFailure {
                    _events.send(HomeEvent.GetRecommendationsFailure(it.message))
                }

            getRecommendationsJob = null
        }
    }
}