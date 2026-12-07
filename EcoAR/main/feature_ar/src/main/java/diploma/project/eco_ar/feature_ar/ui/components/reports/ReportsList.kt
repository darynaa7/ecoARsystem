package diploma.project.eco_ar.feature_ar.ui.components.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle

@Composable
fun ReportsList(
    modifier: Modifier = Modifier,
    listName: String,
    listSize: Int,
    onSelect: () -> Unit
) {
    val colorTheme = LocalColorTheme.current

    Row(
        modifier = modifier
            .clickable(
                interactionSource = null,
                indication = ripple(color = colorTheme.colorTextDark),
                onClick = onSelect
            )
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = listName,
            style = robotoTextStyle(20.sp),
            color = colorTheme.colorTextDark
        )
        Text(
            text = if (listSize in 1..4) {
                "$listSize входження"
            } else {
                "$listSize входжень"
            },
            style = robotoTextStyle(16.sp),
            color = colorTheme.colorTextDark
        )
    }
}