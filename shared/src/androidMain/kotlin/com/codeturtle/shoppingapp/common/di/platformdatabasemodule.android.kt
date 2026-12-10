package com.codeturtle.shoppingapp.common.di

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.db.SqlDriver
import com.codeturtle.shoppingapp.db.ShoppingDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
actual fun platformDatabaseModule(): Module {
    val applicationContext = LocalContext.current.applicationContext
    return module {
        single<SqlDriver> {
            AndroidSqliteDriver(
                schema = ShoppingDatabase.Schema,
                context = applicationContext,
                name = DATABASE_NAME
            )
        }
    }
}

private const val DATABASE_NAME = "shopping.db"