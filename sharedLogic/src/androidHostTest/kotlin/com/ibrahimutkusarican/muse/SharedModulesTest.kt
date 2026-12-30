package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.domain.AppInfo
import com.ibrahimutkusarican.muse.presentation.detail.DetailViewModel
import kotlin.test.Test
import kotlinx.coroutines.CoroutineScope
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify

// In androidHostTest because verify() reads constructors by reflection, which only the JVM has.
@OptIn(KoinExperimentalAPI::class)
class SharedModulesTest {

    @Test
    fun `every shared definition can be resolved`() {
        module { includes(sharedModules()) }.verify(
            // Each app adds the first two. The scope is made where it is used.
            extraTypes = listOf(AppInfo::class, ArtGuide::class, CoroutineScope::class),
            injections = injectedParameters(definition<DetailViewModel>(Long::class, Boolean::class)),
        )
    }
}
