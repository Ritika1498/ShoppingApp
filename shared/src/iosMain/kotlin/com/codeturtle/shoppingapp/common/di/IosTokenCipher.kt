package com.codeturtle.shoppingapp.common.di

import com.codeturtle.shoppingapp.common.utils.TokenCipher
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointed
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CommonCrypto.CCCrypt
import platform.CommonCrypto.CCHmac
import platform.CommonCrypto.kCCAlgorithmAES
import platform.CommonCrypto.kCCBlockSizeAES128
import platform.CommonCrypto.kCCDecrypt
import platform.CommonCrypto.kCCEncrypt
import platform.CommonCrypto.kCCKeySizeAES256
import platform.CommonCrypto.kCCOptionPKCS7Padding
import platform.CommonCrypto.kCCSuccess
import platform.CoreFoundation.CFDataCreate
import platform.CoreFoundation.CFDataGetBytePtr
import platform.CoreFoundation.CFDataGetLength
import platform.CoreFoundation.CFDataRef
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFDictionarySetValue
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringCreateWithCString
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFAllocatorDefault
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFStringEncodingUTF8
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.errSecItemNotFound
import platform.Security.errSecDuplicateItem
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.Security.SecRandomCopyBytes
import platform.Security.kSecRandomDefault
import platform.posix.size_tVar

@OptIn(ExperimentalForeignApi::class, ExperimentalEncodingApi::class)
internal class IosTokenCipher : TokenCipher {
    override fun encrypt(plaintext: String): String {
        return Base64.Default.encode(encryptBytes(plaintext.encodeToByteArray()))
    }

    override fun decrypt(ciphertext: String): String {
        return decryptBytes(Base64.Default.decode(ciphertext)).decodeToString()
    }

    private fun encryptBytes(plaintext: ByteArray): ByteArray {
        require(plaintext.isNotEmpty()) { "Token must not be empty" }
        val key = getOrCreateKey()
        val iv = randomBytes(IV_LENGTH)
        val encrypted = crypt(kCCEncrypt, plaintext, key.copyOfRange(0, AES_KEY_LENGTH), iv)
        val authenticatedData = iv + encrypted
        val mac = hmac(key.copyOfRange(AES_KEY_LENGTH, KEY_LENGTH), authenticatedData)
        return authenticatedData + mac
    }

    private fun decryptBytes(ciphertext: ByteArray): ByteArray {
        require(ciphertext.size > IV_LENGTH + MAC_LENGTH) { "Stored token data is invalid" }
        val encryptedLength = ciphertext.size - IV_LENGTH - MAC_LENGTH
        val iv = ciphertext.copyOfRange(0, IV_LENGTH)
        val encrypted = ciphertext.copyOfRange(IV_LENGTH, IV_LENGTH + encryptedLength)
        val storedMac = ciphertext.copyOfRange(IV_LENGTH + encryptedLength, ciphertext.size)
        val key = getOrCreateKey()
        val expectedMac = hmac(
            key.copyOfRange(AES_KEY_LENGTH, KEY_LENGTH),
            ciphertext.copyOfRange(0, IV_LENGTH + encryptedLength)
        )
        check(constantTimeEquals(storedMac, expectedMac)) { "Stored token authentication failed" }
        return crypt(kCCDecrypt, encrypted, key.copyOfRange(0, AES_KEY_LENGTH), iv)
    }

    private fun crypt(
        operation: UInt,
        input: ByteArray,
        key: ByteArray,
        iv: ByteArray
    ): ByteArray = memScoped {
        val output = ByteArray(input.size + kCCBlockSizeAES128.toInt())
        val outputLength = alloc<size_tVar>()
        val status = input.usePinned { pinnedInput ->
            key.usePinned { pinnedKey ->
                iv.usePinned { pinnedIv ->
                    output.usePinned { pinnedOutput ->
                        CCCrypt(
                            operation,
                            kCCAlgorithmAES,
                            kCCOptionPKCS7Padding,
                            pinnedKey.addressOf(0),
                            kCCKeySizeAES256.convert(),
                            pinnedIv.addressOf(0),
                            pinnedInput.addressOf(0),
                            input.size.convert(),
                            pinnedOutput.addressOf(0),
                            output.size.convert(),
                            outputLength.ptr
                        )
                    }
                }
            }
        }
        check(status == kCCSuccess) { "Token encryption failed (status $status)" }
        output.copyOf(outputLength.value.toInt())
    }

    private fun hmac(key: ByteArray, data: ByteArray): ByteArray {
        val result = ByteArray(MAC_LENGTH)
        key.usePinned { pinnedKey ->
            data.usePinned { pinnedData ->
                result.usePinned { pinnedResult ->
                    CCHmac(
                        platform.CommonCrypto.kCCHmacAlgSHA256,
                        pinnedKey.addressOf(0),
                        key.size.convert(),
                        pinnedData.addressOf(0),
                        data.size.convert(),
                        pinnedResult.addressOf(0)
                    )
                }
            }
        }
        return result
    }

    private fun getOrCreateKey(): ByteArray {
        val query = keychainQuery(
            kSecReturnData to kCFBooleanTrue!!,
            kSecMatchLimit to kSecMatchLimitOne
        )
        memScoped {
            val result = alloc<CFTypeRefVar>()
            val status = try {
                SecItemCopyMatching(query, result.ptr)
            } finally {
                CFRelease(query)
            }
            when (status) {
                errSecSuccess -> {
                    val keyData = result.value ?: error("Keychain returned no encryption key")
                    try {
                        val data = keyData as CFDataRef
                        val bytes = CFDataGetBytePtr(data)
                            ?: error("Keychain returned empty encryption key")
                        val length = CFDataGetLength(data).toInt()
                        check(length == KEY_LENGTH) { "Stored encryption key is invalid" }
                        return ByteArray(length) { index -> bytes[index].toByte() }
                    } finally {
                        CFRelease(keyData)
                    }
                }
                errSecItemNotFound -> return createAndStoreKey()
                else -> error("Unable to read encryption key from Keychain (status $status)")
            }
        }
    }

    private fun createAndStoreKey(): ByteArray {
        val key = randomBytes(KEY_LENGTH)
        val keyData = key.toCFData()
        val query = try {
            keychainQuery(
                kSecValueData to keyData,
                kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
            )
        } finally {
            CFRelease(keyData)
        }
        try {
            val status = SecItemAdd(query, null)
            if (status == errSecDuplicateItem) {
                return getOrCreateKey()
            }
            check(status == errSecSuccess) {
                "Unable to save encryption key to Keychain (status $status)"
            }
        } finally {
            CFRelease(query)
        }
        return key
    }

    private fun randomBytes(length: Int): ByteArray {
        val bytes = ByteArray(length)
        val status = bytes.usePinned { SecRandomCopyBytes(kSecRandomDefault, length.convert(), it.addressOf(0)) }
        check(status == errSecSuccess) { "Unable to generate secure random bytes (status $status)" }
        return bytes
    }

    private fun keychainQuery(
        vararg additions: Pair<CPointer<out CPointed>?, CPointer<out CPointed>?>
    ): CFDictionaryRef {
        val query = CFDictionaryCreateMutable(
            kCFAllocatorDefault,
            0,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr
        ) ?: error("Unable to create Keychain query")
        try {
            CFDictionarySetValue(query, kSecClass, kSecClassGenericPassword)
            setStringValue(query, kSecAttrService, KEYCHAIN_SERVICE)
            setStringValue(query, kSecAttrAccount, KEY_ACCOUNT)
            additions.forEach { (key, value) ->
                requireNotNull(key)
                requireNotNull(value)
                CFDictionarySetValue(query, key, value)
            }
        } catch (exception: Exception) {
            CFRelease(query)
            throw exception
        }
        return query
    }

    private fun setStringValue(
        query: CFDictionaryRef,
        key: CPointer<out CPointed>?,
        value: String
    ) {
        val encoded = (value + "\u0000").encodeToByteArray()
        val cfString = encoded.usePinned { bytes ->
            CFStringCreateWithCString(
                kCFAllocatorDefault,
                bytes.addressOf(0),
                kCFStringEncodingUTF8
            )
        } ?: error("Unable to encode Keychain query value")
        try {
            CFDictionarySetValue(query, key, cfString)
        } finally {
            CFRelease(cfString)
        }
    }

    private fun ByteArray.toCFData(): CPointer<out CPointed> {
        return usePinned { pinnedBytes ->
            CFDataCreate(
                kCFAllocatorDefault,
                pinnedBytes.addressOf(0).reinterpret(),
                size.toLong()
            ) ?: error("Unable to encode encryption key for Keychain")
        }
    }

    private fun constantTimeEquals(first: ByteArray, second: ByteArray): Boolean {
        if (first.size != second.size) return false
        var difference = 0
        first.indices.forEach { index ->
            difference = difference or (first[index].toInt() xor second[index].toInt())
        }
        return difference == 0
    }

    private companion object {
        const val KEYCHAIN_SERVICE = "com.codeturtle.shoppingapp"
        const val KEY_ACCOUNT = "token-encryption-key"
        const val AES_KEY_LENGTH = 32
        const val KEY_LENGTH = 64
        const val IV_LENGTH = 16
        const val MAC_LENGTH = 32
    }
}
