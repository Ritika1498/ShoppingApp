package com.codeturtle.shoppingapp.common.di

import androidx.compose.runtime.Composable
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.codeturtle.shoppingapp.db.ShoppingDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
actual fun platformDatabaseModule(): Module = module {
    single<SqlDriver> {
        NativeSqliteDriver(
            schema = ShoppingDatabase.Schema,
            name = DATABASE_NAME
        )
    }
}

private const val DATABASE_NAME = "shopping.db"