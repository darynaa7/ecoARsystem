package diploma.project.eco_ar.core.domain.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Condition {
    @SerialName("excellent") EXCELLENT,
    @SerialName("average") AVERAGE,
    @SerialName("degraded") DEGRADED,
    @SerialName("severe") SEVERE,
    @SerialName("unknown") UNKNOWN;

    val backgroundColor get() = when (this) {
        EXCELLENT -> Color(0xFF1EB31E)
        AVERAGE -> Color(0xFFE1DB60)
        DEGRADED -> Color(0xFFDB891F)
        SEVERE -> Color(0xFFB3261E)
        UNKNOWN -> Color(0xFFAAAAAA)
    }

    val contentColor get() = when (this) {
        EXCELLENT -> Color(0xFFFFFFFF)
        AVERAGE -> Color(0xFF000000)
        DEGRADED -> Color(0xFFFFFFFF)
        SEVERE -> Color(0xFFFFFFFF)
        UNKNOWN -> Color(0xFF000000)
    }

    override fun toString(): String {
        return when (this) {
            EXCELLENT -> "Чудовий стан"
            AVERAGE -> "Середній рівень"
            DEGRADED -> "Погіршена якість"
            SEVERE -> "Сильне забруднення"
            UNKNOWN -> "Немає даних"
        }
    }
}