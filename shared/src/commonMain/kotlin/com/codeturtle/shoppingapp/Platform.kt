package com.codeturtle.shoppingapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform