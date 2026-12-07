package com.codeturtle.shoppingapp.common.di

import com.codeturtle.shoppingapp.common.utils.CartSessionStore
import org.koin.dsl.module

val cartSessionModule = module {
    single { CartSessionStore() }
}
