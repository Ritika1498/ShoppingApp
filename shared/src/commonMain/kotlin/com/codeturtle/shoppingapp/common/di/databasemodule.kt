package com.codeturtle.shoppingapp.common.di

import com.codeturtle.shoppingapp.db.ShoppingDatabase
import org.koin.dsl.module

val databaseModule = module {
    single { ShoppingDatabase(get()) }
}