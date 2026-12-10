package com.codeturtle.shoppingapp.features.products.singleProduct.data.repository

import com.codeturtle.shoppingapp.db.ShoppingDatabase
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.Rating
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.repository.SingleProductsRepository

class SingleProductsRepositoryImpl(
    private val database: ShoppingDatabase
) : SingleProductsRepository {
    override suspend fun getProduct(id: Int): ProductsItem {
        val row = database.productsQueries.selectProductById(id.toLong()).executeAsOneOrNull()
            ?: error("Product $id is not available in the local cache")
        return ProductsItem(
            category = row.category,
            description = row.description,
            id = row.id.toInt(),
            image = row.image,
            price = row.price,
            rating = Rating(count = row.ratingCount.toInt(), rate = row.ratingRate),
            title = row.title
        )
    }
}