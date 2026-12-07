package diploma.project.eco_ar.feature_ar.domain

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.feature_ar.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

// TODO export texts)))

enum class InfoLayer(val optimalMin: Float?, val optimalMax: Float?) {
    // AIR
    A_TEMPERATURE(18f, 24f),
    A_HUMIDITY(40f, 60f),
    A_PRESSURE(1013f, 1020f),
    A_WIND_SPEED(0f, 5f),
    A_WIND_DEGREE(null, null),
    A_AQI(100f, 200f),
    A_PM2_5(0f, 5f),
    A_PM10(0f, 15f),
    A_NO2(0f, 25f),
    A_O3(0f, 100f),
    A_CO(0f, 40f),

    // SOIL
    S_PH(5.5f, 7.5f),
    S_CLAY(7f, 27f),
    S_NITROGEN(0.2f, 0.4f),
    S_ORGANIC_CARBON(2f, 4f),
    S_SAND(23f, 52f),
    S_SILT(28f, 50f),

    // WATER
    W_RAIN(null, null),
    W_TEMPERATURE(null, null),
    W_RISK_INDEX(null, null);

    companion object {
        @Composable
        fun colorFor(layer: InfoLayer): Color {
            val colorTheme = LocalColorTheme.current

            return remember(colorTheme, layer) {
                when (layer) {
                    // AIR
                    A_TEMPERATURE -> colorTheme.colorTemperatures
                    A_HUMIDITY -> colorTheme.colorHumidities
                    A_PRESSURE -> colorTheme.colorPressures
                    A_WIND_SPEED -> colorTheme.colorWindSpeeds
                    A_WIND_DEGREE -> colorTheme.colorWindDegrees
                    A_AQI -> colorTheme.colorAQIs
                    A_PM2_5 -> colorTheme.colorPM2point5s
                    A_PM10 -> colorTheme.colorPM10s
                    A_NO2 -> colorTheme.colorNO2s
                    A_O3 -> colorTheme.colorO3s
                    A_CO -> colorTheme.colorCOs

                    // SOIL
                    S_PH -> colorTheme.colorPhs
                    S_CLAY -> colorTheme.colorClays
                    S_NITROGEN -> colorTheme.colorNitrogen
                    S_ORGANIC_CARBON -> colorTheme.colorOrganic
                    S_SAND -> colorTheme.colorSands
                    S_SILT -> colorTheme.colorSilts

                    // WATER
                    W_RAIN -> colorTheme.colorRains
                    W_TEMPERATURE -> colorTheme.colorWaterTemps
                    W_RISK_INDEX -> colorTheme.colorRisks
                }
            }
        }

        @Composable
        fun nameFor(layer: InfoLayer): Pair<String, String> {
            val context = LocalContext.current

            return remember(context, layer) {
                layer.let { Pair(it.toString(context), it.getDescription(context)) }
            }
        }

        fun airLayers(): ImmutableList<InfoLayer> {
            return persistentListOf(A_TEMPERATURE, A_HUMIDITY, A_PRESSURE, A_WIND_SPEED, A_WIND_DEGREE, A_AQI, A_PM2_5, A_PM10, A_NO2, A_O3, A_CO)
        }

        fun soilLayers(): ImmutableList<InfoLayer> {
            return persistentListOf(S_PH, S_CLAY, S_NITROGEN, S_ORGANIC_CARBON, S_SAND, S_SILT)
        }

        fun waterLayers(): ImmutableList<InfoLayer> {
            return persistentListOf(W_RAIN, W_TEMPERATURE, W_RISK_INDEX)
        }
    }

    fun toString(context: Context): String {
        return when (this) {
            // AIR
            A_TEMPERATURE -> context.getString(R.string.temperature)
            A_HUMIDITY -> context.getString(R.string.humidity)
            A_PRESSURE -> context.getString(R.string.pressure)
            A_WIND_SPEED -> context.getString(R.string.wind_speed)
            A_WIND_DEGREE -> context.getString(R.string.wind_degree)
            A_AQI -> context.getString(R.string.aqi)
            A_PM2_5 -> context.getString(R.string.pm2_5)
            A_PM10 -> context.getString(R.string.pm10)
            A_NO2 -> context.getString(R.string.no2)
            A_O3 -> context.getString(R.string.ozone)
            A_CO -> context.getString(R.string.co)

            // SOIL
            S_PH -> "pH ґрунту"
            S_CLAY -> "Глина"
            S_NITROGEN -> "Азот"
            S_ORGANIC_CARBON -> "Органічний вуглець"
            S_SAND -> "Пісок"
            S_SILT -> "Мул"

            // WATER
            W_RAIN -> "Опади (3д)"
            W_TEMPERATURE -> "Температура (7д)"
            W_RISK_INDEX -> "Індекс ризику"
        }
    }

    fun getDescription(context: Context): String {
        return when (this) {
            // AIR
            A_TEMPERATURE -> context.getString(R.string.temperature_desc)
            A_HUMIDITY -> context.getString(R.string.humidity_desc)
            A_PRESSURE -> context.getString(R.string.pressure_desc)
            A_WIND_SPEED -> context.getString(R.string.wind_speed_desc)
            A_WIND_DEGREE -> context.getString(R.string.wind_degree_desc)
            A_AQI -> context.getString(R.string.aqi_desc)
            A_PM2_5 -> context.getString(R.string.pm2_5_desc)
            A_PM10 -> context.getString(R.string.pm10_desc)
            A_NO2 -> context.getString(R.string.no2_desc)
            A_O3 -> context.getString(R.string.ozone_desc)
            A_CO -> context.getString(R.string.co_desc)

            // SOIL
            S_PH -> "Рівень кислотності або лужності ґрунту."
            S_CLAY -> "Відсотковий вміст глинистих часток у структурі ґрунту."
            S_NITROGEN -> "Концентрація азоту, важливого елемента живлення рослин."
            S_ORGANIC_CARBON -> "Кількість органічного вуглецю, що характеризує родючість ґрунту."
            S_SAND -> "Відсотковий вміст піщаних часток у механічному складі ґрунту."
            S_SILT -> "Відсотковий вміст мулистих часток у структурі ґрунту."

            // WATER
            W_RAIN -> "Кількість опадів, що випали у прилеглій зоні за останні 3 дні."
            W_TEMPERATURE -> "Середня максимальна температура повітря або води за 7 днів."
            W_RISK_INDEX -> "Комплексний показник екологічних загроз та ризиків для водойми."
        }
    }
}