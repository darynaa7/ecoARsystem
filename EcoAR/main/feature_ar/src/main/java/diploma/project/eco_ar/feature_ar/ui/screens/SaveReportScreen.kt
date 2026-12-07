package diploma.project.eco_ar.feature_ar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import diploma.project.eco_ar.core.domain.model.SuperInfoLayer
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.components.miscellaneous.SpacerVertical
import diploma.project.eco_ar.core.ui.components.topBar.TopBar
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.core.ui.theme.robotoTextStyle
import diploma.project.eco_ar.feature_ar.ui.components.reports.NewReportsList
import diploma.project.eco_ar.feature_ar.ui.components.reports.ReportsList
import diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport.SaveReportAction
import diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport.SaveReportUiAction
import diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport.SaveReportUiState

@Composable
fun SaveReportScreen(
    uiState: SaveReportUiState,
    onAction: (SaveReportAction) -> Unit,
    onUiAction: (SaveReportUiAction) -> Unit
) {
    val colorTheme = LocalColorTheme.current

    val isLoadingLists = remember(uiState.isLoadingAirReportsLists, uiState.isLoadingSoilReportsLists, uiState.isLoadingWaterReportsLists) {
        when (uiState.toSaveType) {
            SuperInfoLayer.AIR -> uiState.isLoadingAirReportsLists
            SuperInfoLayer.SOIL -> uiState.isLoadingSoilReportsLists
            SuperInfoLayer.WATER -> uiState.isLoadingWaterReportsLists
        }
    }
    val reportsLists = remember(uiState.airReportsLists, uiState.soilReportsLists, uiState.waterReportsLists) {
        when (uiState.toSaveType) {
            SuperInfoLayer.AIR -> uiState.airReportsLists
            SuperInfoLayer.SOIL -> uiState.soilReportsLists
            SuperInfoLayer.WATER -> uiState.waterReportsLists
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colorTheme.colorBackground),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item {
            TopBar(
                modifier = Modifier.padding(horizontal = 20.dp),
                title = "Зберегти звіт",
                onBackPressed = {
                    onUiAction(SaveReportUiAction.NavigateBack)
                }
            )
            SpacerVertical(12.dp)
        }
        if (reportsLists.isNotEmpty()) {
            item {
                Text(
                    modifier = Modifier.padding(start = 20.dp),
                    text = "Списки",
                    style = robotoTextStyle(18.sp, FontWeight.Bold),
                    color = colorTheme.colorTextDark
                )
                SpacerVertical(6.dp)
            }
        } else if (isLoadingLists) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier.padding(start = 20.dp),
                        text = "Завантаження списків",
                        style = robotoTextStyle(18.sp, FontWeight.Bold),
                        color = colorTheme.colorTextDark
                    )
                    Spacer(8.dp)
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        color = colorTheme.colorTextDark,
                        strokeWidth = 1.5.dp
                    )
                }
                SpacerVertical(6.dp)
            }
        } else {
            item {
                Text(
                    modifier = Modifier.padding(start = 20.dp),
                    text = "Немає списків",
                    style = robotoTextStyle(18.sp, FontWeight.Bold),
                    color = colorTheme.colorTextDark
                )
                SpacerVertical(6.dp)
            }
        }
        items(
            items = reportsLists,
            key = { it.id }
        ) { list ->
            ReportsList(
                modifier = Modifier.fillMaxWidth(),
                listName = list.name,
                listSize = list.reportsSize,
                onSelect = {
                    when (uiState.toSaveType) {
                        SuperInfoLayer.AIR -> onAction(SaveReportAction.SaveAirReport(list.id))
                        SuperInfoLayer.SOIL -> onAction(SaveReportAction.SaveSoilReport(list.id))
                        SuperInfoLayer.WATER -> onAction(SaveReportAction.SaveWaterReport(list.id))
                    }
                }
            )
        }
        item {
            SpacerVertical(6.dp)
            Text(
                modifier = Modifier.padding(horizontal = 20.dp),
                text = "Додати список",
                style = robotoTextStyle(18.sp, FontWeight.Bold),
                color = colorTheme.colorTextDark
            )
            SpacerVertical(6.dp)
            NewReportsList(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                onCreate = { name ->
                    when (uiState.toSaveType) {
                        SuperInfoLayer.AIR -> onAction(SaveReportAction.SaveAirReportToNewList(name))
                        SuperInfoLayer.SOIL -> onAction(SaveReportAction.SaveSoilReportToNewList(name))
                        SuperInfoLayer.WATER -> onAction(SaveReportAction.SaveWaterReportToNewList(name))
                    }
                }
            )
        }
    }
}