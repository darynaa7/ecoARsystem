package diploma.project.eco_ar.core.ui.components.miscellaneous

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LoadingText(
    modifier: Modifier = Modifier,
    style: TextStyle = robotoTextStyle(24.sp)
) {
    val colorTheme = LocalColorTheme.current

    var text by remember { mutableStateOf("Завантаження") }

    LaunchedEffect(Unit) {
        var counter = 0

        while (isActive) {
            if (counter == 3) {
                text = text.dropLast(counter)
                counter = 0
            } else {
                text = "$text."
                counter++
            }

            delay(200.milliseconds)
        }
    }

    Text(
        modifier = modifier,
        text = text,
        style = style,
        color = colorTheme.colorTextDark,
        textAlign = TextAlign.Center
    )
}