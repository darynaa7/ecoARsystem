package diploma.project.eco_ar.feature_ar.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import diploma.project.eco_ar.core.R
import diploma.project.eco_ar.core.ui.components.buttons.VectorButton
import diploma.project.eco_ar.core.ui.modifier.shadow
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import diploma.project.eco_ar.feature_ar.domain.InfoLayer
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun BottomButtonsPanel(
    modifier: Modifier = Modifier,
    selectedLayer: InfoLayer,
    showInfoButton: Boolean,
    onLayerSelected: (InfoLayer) -> Unit,
    onInfoDialogOpened: () -> Unit,
    onHelpDialogOpened: () -> Unit
) {
    val colorTheme = LocalColorTheme.current

    val coroutineScope = rememberCoroutineScope()

    var isDropdownExpanded by remember { mutableStateOf(false) }

    val airValues = remember { InfoLayer.airLayers() }
    val soilValues = remember { InfoLayer.soilLayers() }
    val waterValues = remember { InfoLayer.waterLayers() }

    val selectedColor = InfoLayer.colorFor(selectedLayer)
    var selectedValues by remember { mutableStateOf<ImmutableList<InfoLayer>?>(null) }

    BoxWithConstraints(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            VectorButton(
                modifier = Modifier.alpha(if (showInfoButton) 1f else 0f),
                vectorResId = R.drawable.icon_info_circled,
                tint = colorTheme.colorWhite,

                onClick = if (showInfoButton) { { onInfoDialogOpened() } } else { {} }
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SuperInfoLayer.entries.forEach { sil ->
                    val backgroundColor = remember(sil, selectedLayer) {
                        val containsSelectedLayer = when (sil) {
                            SuperInfoLayer.AIR -> airValues.contains(selectedLayer)
                            SuperInfoLayer.SOIL -> soilValues.contains(selectedLayer)
                            SuperInfoLayer.WATER -> waterValues.contains(selectedLayer)
                        }

                        if (containsSelectedLayer) {
                            selectedColor.copy(0.5f).compositeOver(colorTheme.colorWhite)
                        } else {
                            colorTheme.colorWhite
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .shadow(RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .background(backgroundColor)
                            .clickable(
                                interactionSource = null,
                                indication = ripple(color = colorTheme.colorTextDark),
                                onClick = {
                                    val potentialValues = when (sil) {
                                        SuperInfoLayer.AIR -> airValues
                                        SuperInfoLayer.SOIL -> soilValues
                                        SuperInfoLayer.WATER -> waterValues
                                    }

                                    if (selectedValues == potentialValues) {
                                        isDropdownExpanded = false

                                        coroutineScope.launch {
                                            delay(250.milliseconds)
                                            selectedValues = null
                                        }
                                    } else {
                                        selectedValues = potentialValues
                                        isDropdownExpanded = true
                                    }
                                }
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            modifier = Modifier.fillMaxSize(),
                            imageVector = ImageVector.vectorResource(
                                id = when (sil) {
                                    SuperInfoLayer.AIR -> R.drawable.icon_air
                                    SuperInfoLayer.SOIL -> R.drawable.icon_soil
                                    SuperInfoLayer.WATER -> R.drawable.icon_water
                                }
                            ),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            colorFilter = ColorFilter.tint(colorTheme.colorGreenMain, BlendMode.SrcIn)
                        )
                    }
                }
            }
            VectorButton(
                vectorResId = R.drawable.icon_help_circled,
                tint = colorTheme.colorWhite,
                onClick = onHelpDialogOpened
            )
        }
        DropdownMenu(
            modifier = Modifier.width(maxWidth),
            properties = PopupProperties(usePlatformDefaultWidth = false),
            expanded = isDropdownExpanded,
            containerColor = colorTheme.colorBackground,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 4.dp,
            offset = DpOffset(0.dp, (-8).dp),
            onDismissRequest = {
                isDropdownExpanded = false
            }
        ) {
            selectedValues?.forEach { value ->
                val (title, desc) = InfoLayer.nameFor(value)

                DropdownMenuItem(
                    modifier = Modifier.fillMaxWidth(),
                    text = {
                        Crossfade(
                            targetState = selectedLayer == value
                        ) { isSelected ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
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
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = title,
                                        style = robotoTextStyle(16.sp),
                                        color = colorTheme.colorTextDark
                                    )
                                    if (desc.isNotEmpty()) {
                                        Text(
                                            text = desc,
                                            style = robotoTextStyle(12.sp),
                                            color = colorTheme.colorTextDark
                                        )
                                    }
                                }
                            }
                        }
                    },
                    onClick = {
                        selectedValues = null
                        onLayerSelected(value)
                        isDropdownExpanded = false
                    }
                )
            }
        }
    }
}