package diploma.project.eco_ar.feature_profile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import diploma.project.eco_ar.core.ui.components.buttons.TextButton
import diploma.project.eco_ar.core.ui.components.miscellaneous.ColumnScreen
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.components.topBar.TopBar
import diploma.project.eco_ar.core.ui.modifier.shadow
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.feature_profile.R

@Composable
fun SelectReportsTypeScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAirReports: () -> Unit,
    onNavigateToSoilReports: () -> Unit,
    onNavigateToWaterReports: () -> Unit
) {
    val colorTheme = LocalColorTheme.current

    ColumnScreen {
        TopBar(
            modifier = Modifier
                .shadow(RectangleShape)
                .background(colorTheme.colorBackground)
                .padding(horizontal = 20.dp)
                .padding(bottom = 8.dp),
            title = stringResource(R.string.reports),
            onBackPressed = onNavigateBack
        )
        Spacer(12.dp)
        TextButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            text = "Звіти про повітря",
            onClick = onNavigateToAirReports
        )
        Spacer(12.dp)
        TextButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            text = "Звіти про ґрунти",
            onClick = onNavigateToSoilReports
        )
        Spacer(12.dp)
        TextButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            text = "Звіти про водойми",
            onClick = onNavigateToWaterReports
        )
    }
}