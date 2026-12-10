package com.codeturtle.shoppingapp.features.products.getAllProducts.data.repository

import com.codeturtle.shoppingapp.db.ShoppingDatabase
import com.codeturtle.shoppingapp.features.products.getAllProducts.data.network.GetAllProductsApi
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Rating
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.repository.GetAllProductsRepository

class GetAllProductsRepositoryImpl(
    private val getAllProductsApi: GetAllProductsApi,
    private val database: ShoppingDatabase
) : GetAllProductsRepository {
    override suspend fun getAllProducts(): Products =
        database.productsQueries.selectAllProducts().executeAsList().map { row ->
            ProductsItem(
                category = row.category,
                description = row.description,
                id = row.id.toInt(),
                image = row.image,
                price = row.price,
                rating = Rating(count = row.ratingCount.toInt(), rate = row.ratingRate),
                title = row.title
            )
        }

    override suspend fun syncProducts(): Products {
        val products = getAllProductsApi.getAllProducts()
        database.transaction {
            database.productsQueries.deleteAllProducts()
            products.forEach { product ->
                database.productsQueries.insertOrReplaceProduct(
                    id = product.id.toLong(),
                    category = product.category,
                    description = product.description,
                    image = product.image,
                    price = product.price,
                    ratingRate = product.rating.rate,
                    ratingCount = product.rating.count.toLong(),
                    title = product.title
                )
            }
        }
        return products
    }
}