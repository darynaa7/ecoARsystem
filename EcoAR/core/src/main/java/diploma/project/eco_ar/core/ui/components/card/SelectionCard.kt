package diploma.project.eco_ar.core.ui.components.card

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import diploma.project.eco_ar.core.R
import diploma.project.eco_ar.core.domain.model.reports.list.ReportsList
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SelectionCard(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    values: ImmutableList<ReportsList>,
    onSelected: (Int) -> Unit
) {
    val colorTheme = LocalColorTheme.current

    var isExpanded by remember { mutableStateOf(false) }
    var canReopenWithButton by remember { mutableStateOf(true) }

    LaunchedEffect(isExpanded) {
        if (!isExpanded) {
            delay(200.milliseconds)
            canReopenWithButton = true
        }
    }

    BoxWithConstraints(
        modifier = modifier.padding(4.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            paddingValues = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            onClick = {
                if (values.isNotEmpty() && canReopenWithButton) {
                    isExpanded = true
                    canReopenWithButton = false
                }
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (values.isNotEmpty()) {
                    Image(
                        modifier = Modifier.size(24.dp),
                        imageVector = ImageVector.vectorResource(R.drawable.icon_radio_button_checked),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        colorFilter = ColorFilter.tint(colorTheme.colorGreenMain, BlendMode.SrcIn)
                    )
                    Crossfade(
                        modifier = Modifier.weight(1f),
                        targetState = values.getOrNull(selectedIndex)?.name
                    ) { text ->
                        Text(
                            text = text ?: "",
                            style = robotoTextStyle(16.sp),
                            color = colorTheme.colorTextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Image(
                        modifier = Modifier.size(24.dp),
                        imageVector = ImageVector.vectorResource(if (isExpanded) R.drawable.icon_arrow_drop_up else R.drawable.icon_arrow_drop_down),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        colorFilter = ColorFilter.tint(colorTheme.colorGreenMain, BlendMode.SrcIn)
                    )
                } else {
                    Box(
                        modifier = Modifier.height(24.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Немає даних",
                            style = robotoTextStyle(16.sp),
                            color = colorTheme.colorTextDark
                        )
                    }
                }
            }
        }
        DropdownMenu(
            modifier = Modifier.width(maxWidth),
            properties = PopupProperties(usePlatformDefaultWidth = false),
            expanded = isExpanded,
            containerColor = colorTheme.colorBackground,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 4.dp,
            offset = DpOffset(0.dp, (-4).dp),
            onDismissRequest = {
                isExpanded = false
            }
        ) {
            values.forEachIndexed { index, item ->
                DropdownMenuItem(
                    modifier = Modifier.fillMaxWidth(),
                    text = {
                        Crossfade(
                            targetState = selectedIndex == index
                        ) { isSelected ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    modifier = Modifier.size(24.dp),
                                    imageVector = ImageVector.vectorResource(if (isSelected) R.drawable.icon_radio_button_checked else R.drawable.icon_radio_button_unchecked),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    colorFilter = ColorFilter.tint(colorTheme.colorGreenMain, BlendMode.SrcIn)
                                )
                                Text(
                                    text = item.name,
                                    style = robotoTextStyle(16.sp, FontWeight.Bold),
                                    color = colorTheme.colorTextDark
                                )
                                Spacer(1f)
                                Text(
                                    text = "(${item.reportsSize})",
                                    style = robotoTextStyle(16.sp),
                                    color = colorTheme.colorTextDark
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelected(index)
                        isExpanded = false
                    }
                )
            }
        }
    }
}