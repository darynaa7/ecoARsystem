package diploma.project.eco_ar.feature_home.ui.viewModel

sealed interface HomeAction {
    data object LoadData : HomeAction
    data object GetRecommendations : HomeAction
}