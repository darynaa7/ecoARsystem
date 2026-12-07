package diploma.project.eco_ar.core.ui.components.card

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import diploma.project.eco_ar.core.ui.modifier.shadow
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme

@Composable
fun Card(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    backgroundColor: Color = LocalColorTheme.current.colorBackground,
    shape: Shape = RoundedCornerShape(16.dp),
    paddingValues: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colorTheme = LocalColorTheme.current

    Column(
        modifier = modifier
            .shadow(shape)
            .clip(shape)
            .background(backgroundColor)
            .clickable(
                interactionSource = null,
                indication = ripple(color = colorTheme.colorTextDark),
                enabled = onClick != null,
                onClick = {
                    onClick?.invoke()
                }
            )
            .padding(paddingValues)
            .animateContentSize(alignment = Alignment.TopCenter),
        horizontalAlignment = horizontalAlignment,
        content = content
    )
}