package diploma.project.eco_ar.feature_profile.di

import diploma.project.eco_ar.feature_profile.domain.export.CSVReportsExporter
import diploma.project.eco_ar.feature_profile.domain.export.PDFReportsExporter
import diploma.project.eco_ar.feature_profile.ui.viewModel.profile.ProfileViewModel
import diploma.project.eco_ar.feature_profile.ui.viewModel.profileEdit.ProfileEditViewModel
import diploma.project.eco_ar.feature_profile.ui.viewModel.reports.ReportsViewModel
import diploma.project.eco_ar.feature_profile.ui.viewModel.settings.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val ProfileKoinModule = module {
    singleOf(::CSVReportsExporter)
    singleOf(::PDFReportsExporter)

    viewModelOf(::ProfileViewModel)
    viewModelOf(::ProfileEditViewModel)
    viewModelOf(::ReportsViewModel)
    viewModelOf(::SettingsViewModel)
}