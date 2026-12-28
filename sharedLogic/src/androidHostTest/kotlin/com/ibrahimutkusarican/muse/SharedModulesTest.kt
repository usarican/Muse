package com.ibrahimutkusarican.muse

import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test

// In androidHostTest because verify() reads constructors by reflection, which only the JVM has.
@OptIn(KoinExperimentalAPI::class)
class SharedModulesTest {

    @Test
    fun `every shared definition can be resolved`() {
        module { includes(sharedModules()) }.verify()
    }
}
