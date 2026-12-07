package diploma.project.eco_ar.feature_ar.di

import diploma.project.eco_ar.feature_ar.ui.viewModel.ar.ARViewModel
import diploma.project.eco_ar.feature_ar.ui.viewModel.info.InfoViewModel
import diploma.project.eco_ar.feature_ar.ui.viewModel.saveReport.SaveReportViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val ARKoinModule = module {
    viewModelOf(::ARViewModel)
    viewModelOf(::InfoViewModel)
    viewModelOf(::SaveReportViewModel)
}