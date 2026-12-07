package diploma.project.eco_ar.feature_map.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberUpdatedMarkerState
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle

@Composable
@GoogleMapComposable
fun GoogleMapPointLoader(
    latitude: Double,
    longitude: Double
) {
    val colorTheme = LocalColorTheme.current

    val state = rememberUpdatedMarkerState(LatLng(latitude, longitude))

    MarkerComposable(
        latitude, longitude,
        state = state
    ) {
        Text(
            text = "Завантаження",
            style = robotoTextStyle(16.sp, FontWeight.Bold),
            color = colorTheme.colorWhite
        )
    }
}