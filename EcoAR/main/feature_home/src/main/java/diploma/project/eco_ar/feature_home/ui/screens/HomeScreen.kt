package diploma.project.eco_ar.feature_home.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import diploma.project.eco_ar.core.ui.components.buttons.VectorButton
import diploma.project.eco_ar.core.ui.components.miscellaneous.LoadingText
import diploma.project.eco_ar.core.ui.components.miscellaneous.ScrollableColumnScreen
import diploma.project.eco_ar.core.ui.components.miscellaneous.Spacer
import diploma.project.eco_ar.core.ui.components.miscellaneous.SpacerNavigationBar
import diploma.project.eco_ar.core.ui.components.topBar.TopBar
import diploma.project.eco_ar.core.ui.modifier.shadow
import diploma.project.eco_ar.core.ui.permissions.rememberAndroidPermissions
import diploma.project.eco_ar.core.ui.snackbar.LocalSnackbarState
import diploma.project.eco_ar.core.ui.snackbar.SnackbarType
import diploma.project.eco_ar.core.ui.theme.LocalColorTheme
import diploma.project.eco_ar.feature_home.R
import diploma.project.eco_ar.feature_home.ui.components.AirReport
import diploma.project.eco_ar.feature_home.ui.components.SoilReport
import diploma.project.eco_ar.feature_home.ui.components.WaterReport
import diploma.project.eco_ar.feature_home.ui.viewModel.HomeAction
import diploma.project.eco_ar.feature_home.ui.viewModel.HomeUiAction
import diploma.project.eco_ar.feature_home.ui.viewModel.HomeUiState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
    onUiAction: (HomeUiAction) -> Unit
) {
    val context = LocalContext.current
    val colorTheme = LocalColorTheme.current
    val snackbarState = LocalSnackbarState.current

    val coroutineScope = rememberCoroutineScope()

    val pleaseAllowFineLocationText = stringResource(diploma.project.eco_ar.core.R.string.please_allow_fine_location_please)

    val locationPermission = rememberAndroidPermissions(
        names = persistentListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ),
        onGrantedCallback = {
            snackbarState?.dismissAll()

            coroutineScope.launch {
                delay(1.seconds)
                onAction(HomeAction.LoadData)
            }
        },
        onNotGrantedCallback = {
            snackbarState?.showSingle(pleaseAllowFineLocationText, SnackbarType.INFO)
        }
    )

    LaunchedEffect(Unit) {
        if (locationPermission.isGranted) {
            snackbarState?.dismissAll()

            val isFineLocationGranted = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val isCoarseLocationGranted = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!isFineLocationGranted || !isCoarseLocationGranted) {
                locationPermission.askForPermission()
                return@LaunchedEffect
            }

            onAction(HomeAction.LoadData)
        } else {
            locationPermission.askForPermission()
        }
    }

    Box {
        ScrollableColumnScreen(
            padding = PaddingValues(horizontal = 20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            TopBar(
                title = stringResource(R.string.Home)
            )
            Spacer(16.dp)
            if (uiState.airReport == null && uiState.soilReport == null && uiState.waterReport == null) {
                LoadingText(
                    modifier = Modifier.fillMaxWidth()
                )
            }
            AirReport(
                modifier = Modifier.fillMaxWidth(),
                report = uiState.airReport,
                recommendation = uiState.airRecommendation,
                onGetRecommendations = {
                    onAction(HomeAction.GetRecommendations)
                }
            )
            Spacer(16.dp)
            SoilReport(
                modifier = Modifier.fillMaxWidth(),
                report = uiState.soilReport,
                recommendation = uiState.soilRecommendation,
                onGetRecommendations = {
                    onAction(HomeAction.GetRecommendations)
                }
            )
            Spacer(16.dp)
            WaterReport(
                modifier = Modifier.fillMaxWidth(),
                report = uiState.waterReport,
                recommendation = uiState.waterRecommendation,
                onGetRecommendations = {
                    onAction(HomeAction.GetRecommendations)
                }
            )
            Spacer(162.dp)
            SpacerNavigationBar()
        }
        VectorButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 92.dp, end = 20.dp)
                .navigationBarsPadding()
                .size(60.dp)
                .shadow(CircleShape),
            vectorResId = diploma.project.eco_ar.core.R.drawable.icon_view_in_ar,
            tint = colorTheme.colorGreenMain,
            background = colorTheme.colorBackground,
            innerPadding = 8.dp,
            onClick = {
                onUiAction(HomeUiAction.NavigateToAR)
            }
        )
    }
}