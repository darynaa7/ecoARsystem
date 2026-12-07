package diploma.project.eco_ar.feature_ar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.components.topBar.TopBar
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.feature_ar.R
import diploma.project.eco_ar.feature_ar.ui.components.reports.AirReportCard
import diploma.project.eco_ar.feature_ar.ui.components.reports.SoilReportCard
import diploma.project.eco_ar.feature_ar.ui.components.reports.WaterReportCard
import diploma.project.eco_ar.feature_ar.ui.viewModel.info.InfoUiAction
import diploma.project.eco_ar.feature_ar.ui.viewModel.info.InfoUiState

@Composable
fun InfoScreen(
    uiState: InfoUiState,
    onUiAction: (InfoUiAction) -> Unit
) {
    val colorTheme = LocalColorTheme.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorTheme.colorBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBar(
            title = stringResource(R.string.information),
            onBackPressed = {
                onUiAction(InfoUiAction.NavigateBack)
            }
        )
        Spacer(20.dp)
        AirReportCard(
            modifier = Modifier.fillMaxWidth(),
            report = uiState.loadedReportBundle?.air,
            onSaveReport = {
                onUiAction(InfoUiAction.NavigateToSaveReport(SuperInfoLayer.AIR))
            }
        )
        Spacer(20.dp)
        SoilReportCard(
            modifier = Modifier.fillMaxWidth(),
            report = uiState.loadedReportBundle?.soil,
            onSaveReport = {
                onUiAction(InfoUiAction.NavigateToSaveReport(SuperInfoLayer.SOIL))
            }
        )
        Spacer(20.dp)
        WaterReportCard(
            modifier = Modifier.fillMaxWidth(),
            report = uiState.loadedReportBundle?.water,
            onSaveReport = {
                onUiAction(InfoUiAction.NavigateToSaveReport(SuperInfoLayer.WATER))
            }
        )
        Spacer(120.dp)
    }
}