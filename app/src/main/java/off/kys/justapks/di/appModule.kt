package off.kys.justapks.di

import off.kys.justapks.repository.ApkRepository
import off.kys.justapks.ui.viewmodel.ApkViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    singleOf(::ApkRepository)
    factoryOf(::ApkViewModel)
}