package diploma.project.eco_ar.feature_ar.ui.viewModel.info

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import diploma.project.eco_ar.core.data.repository.WeatherDataRepository
import diploma.project.eco_ar.core.domain.string.StringProvider
import diploma.project.eco_ar.feature_ar.R
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class InfoViewModel(
    private val weatherDataRepository: WeatherDataRepository,
    private val stringProvider: StringProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(InfoUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<InfoEvent>()
    val events = _events.receiveAsFlow()

    @SuppressLint("MissingPermission")
    fun fetchReportBundle(context: Context) {
        viewModelScope.launch {
            val client = LocationServices.getFusedLocationProviderClient(context)

            val (latitude, longitude) = try {
                val location = client.lastLocation.await()
                val coordinates = location?.let { it.latitude to it.longitude }

                coordinates ?: let { null to null }
            } catch (e: Exception) {
                e.printStackTrace()

                null to null
            }

            if (latitude == null || longitude == null) {
                _events.send(InfoEvent.FetchReportFailure(stringProvider.provide(R.string.error_fetching_location)))
                return@launch
            }

            weatherDataRepository.getReportBundleForLocation(latitude, longitude)
                .onSuccess { report ->
                    _uiState.update {
                        it.copy(
                            loadedReportBundle = report
                        )
                    }
                }
                .onFailure {
                    _events.send(InfoEvent.FetchReportFailure(it.message))
                }
        }
    }
}