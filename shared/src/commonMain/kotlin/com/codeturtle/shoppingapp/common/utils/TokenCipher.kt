package com.codeturtle.shoppingapp.common.utils

interface TokenCipher {
    fun encrypt(plaintext: String): String
    fun decrypt(ciphertext: String): String
}
