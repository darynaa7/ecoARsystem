package diploma.project.eco_ar.feature_profile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.ui.components.miscellaneous.BoxScreen
import diploma.project.eco_ar.core.ui.components.miscellaneous.LoadingText
import diploma.project.eco_ar.core.ui.components.miscellaneous.SpacerStatusBar
import diploma.project.eco_ar.core.ui.components.miscellaneous.SpacerVertical
import diploma.project.eco_ar.core.ui.components.topBar.TopBar
import diploma.project.eco_ar.core.ui.modifier.shadow
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import diploma.project.eco_ar.feature_profile.R
import diploma.project.eco_ar.feature_profile.ui.components.AirReportsList
import diploma.project.eco_ar.feature_profile.ui.components.SoilReportsList
import diploma.project.eco_ar.feature_profile.ui.components.WaterReportsList
import diploma.project.eco_ar.feature_profile.ui.viewModel.reports.ReportsAction
import diploma.project.eco_ar.feature_profile.ui.viewModel.reports.ReportsUiAction
import diploma.project.eco_ar.feature_profile.ui.viewModel.reports.ReportsUiState

@Composable
fun ReportsScreen(
    uiState: ReportsUiState,
    onAction: (ReportsAction) -> Unit,
    onUiAction: (ReportsUiAction) -> Unit
) {
    val context = LocalContext.current
    val colorTheme = LocalColorTheme.current

    BoxScreen {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 72.dp, bottom = 116.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                SpacerStatusBar()
            }
            when (uiState.reportsType) {
                SuperInfoLayer.AIR -> {
                    if (uiState.loadingAirLists) {
                        item {
                            SpacerVertical(8.dp)
                            LoadingText()
                        }
                    } else {
                        if (uiState.airLists.isEmpty()) {
                            item {
                                SpacerVertical(8.dp)
                                Text(
                                    text = "Немає звітів",
                                    style = robotoTextStyle(24.sp),
                                    color = colorTheme.colorTextDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            items(
                                items = uiState.airLists,
                                key = { it.id }
                            ) { list ->
                                AirReportsList(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 4.dp),
                                    list = list,
                                    onLoadDataRequest = {
                                        onAction(ReportsAction.LoadReportsForList(list.id))
                                    },
                                    onExportToCSV = {
                                        onAction(ReportsAction.ExportToCSV(context, list.id))
                                    },
                                    onExportToPDF = {
                                        onAction(ReportsAction.ExportToPDF(context, list.id))
                                    }
                                )
                            }
                        }
                    }
                }

                SuperInfoLayer.SOIL -> {
                    if (uiState.loadingSoilLists) {
                        item {
                            SpacerVertical(8.dp)
                            LoadingText()
                        }
                    } else {
                        if (uiState.soilLists.isEmpty()) {
                            item {
                                SpacerVertical(8.dp)
                                Text(
                                    text = "Немає звітів",
                                    style = robotoTextStyle(24.sp),
                                    color = colorTheme.colorTextDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            items(
                                items = uiState.soilLists,
                                key = { it.id }
                            ) { list ->
                                SoilReportsList(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 4.dp),
                                    list = list,
                                    onLoadDataRequest = {
                                        onAction(ReportsAction.LoadReportsForList(list.id))
                                    },
                                    onExportToCSV = {
                                        onAction(ReportsAction.ExportToCSV(context, list.id))
                                    },
                                    onExportToPDF = {
                                        onAction(ReportsAction.ExportToPDF(context, list.id))
                                    }
                                )
                            }
                        }
                    }
                }

                SuperInfoLayer.WATER -> {
                    if (uiState.loadingWaterLists) {
                        item {
                            SpacerVertical(8.dp)
                            LoadingText()
                        }
                    } else {
                        if (uiState.waterLists.isEmpty()) {
                            item {
                                SpacerVertical(8.dp)
                                Text(
                                    text = "Немає звітів",
                                    style = robotoTextStyle(24.sp),
                                    color = colorTheme.colorTextDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            items(
                                items = uiState.waterLists,
                                key = { it.id }
                            ) { list ->
                                WaterReportsList(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 4.dp),
                                    list = list,
                                    onLoadDataRequest = {
                                        onAction(ReportsAction.LoadReportsForList(list.id))
                                    },
                                    onExportToCSV = {
                                        onAction(ReportsAction.ExportToCSV(context, list.id))
                                    },
                                    onExportToPDF = {
                                        onAction(ReportsAction.ExportToPDF(context, list.id))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        TopBar(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .shadow(RectangleShape)
                .background(colorTheme.colorBackground)
                .padding(horizontal = 20.dp)
                .padding(bottom = 8.dp),
            title = stringResource(R.string.reports),
            onBackPressed = {
                onUiAction(ReportsUiAction.NavigateBack)
            }
        )
    }
}