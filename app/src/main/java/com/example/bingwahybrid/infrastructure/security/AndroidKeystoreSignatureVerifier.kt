package com.example.bingwahybrid.infrastructure.security

import com.example.bingwahybrid.domain.security.SignatureVerifier
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONObject
import java.security.PublicKey
import java.security.Signature
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidKeystoreSignatureVerifier @Inject constructor() : SignatureVerifier {

    companion object {
        private const val SIGNATURE_ALGORITHM = "SHA256withRSA"
    }

    private val gson = Gson()

    override fun <T> verify(data: T, signature: String, publicKey: ByteArray): Boolean {
        return try {
            val canonicalJson = createCanonicalPayload(data)
            val dataBytes = canonicalJson.toByteArray(Charsets.UTF_8)
            val signatureBytes = android.util.Base64.decode(signature, android.util.Base64.NO_WRAP)
            
            val publicKeyObject = java.security.KeyFactory.getInstance("RSA")
                .generatePublic(java.security.spec.X509EncodedKeySpec(publicKey))

            val signatureInstance = Signature.getInstance(SIGNATURE_ALGORITHM)
            signatureInstance.initVerify(publicKeyObject)
            signatureInstance.update(dataBytes)
            signatureInstance.verify(signatureBytes)
        } catch (e: Exception) {
            false
        }
    }

    private fun <T> createCanonicalPayload(data: T): String {
        return when (data) {
            null -> "null"
            is String -> {
                val escaped = data
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t")
                "\"$escaped\""
            }
            is Number, is Boolean -> data.toString()
            is JSONArray -> createCanonicalArray(data)
            is JSONObject -> createCanonicalObject(data)
            is Map<*, *> -> {
                val jsonMap = data.mapKeys { it.key.toString() }
                    .mapValues { it.value }
                createCanonicalObject(JSONObject(jsonMap))
            }
            is List<*> -> createCanonicalArray(JSONArray(data))
            is Array<*> -> createCanonicalArray(JSONArray(data))
            else -> {
                try {
                    val jsonString = gson.toJson(data)
                    val jsonObject = JSONObject(jsonString)
                    createCanonicalObject(jsonObject)
                } catch (e: Exception) {
                    try {
                        val jsonObject = JSONObject()
                        jsonObject.put("value", data.toString())
                        createCanonicalObject(jsonObject)
                    } catch (e2: Exception) {
                        "\"${data.toString().replace("\"", "\\\"")}\""
                    }
                }
            }
        }
    }

    private fun createCanonicalObject(jsonObject: JSONObject): String {
        val sortedKeys = jsonObject.keys().asSequence().sorted().toList()
        val canonicalPairs = sortedKeys.map { key ->
            val value = jsonObject.get(key)
            val canonicalValue = createCanonicalPayload(value)
            "\"$key\":$canonicalValue"
        }
        return "{${canonicalPairs.joinToString(",")}}"
    }

    private fun createCanonicalArray(jsonArray: JSONArray): String {
        val items = (0 until jsonArray.length()).map { index ->
            createCanonicalPayload(jsonArray.get(index))
        }
        return "[${items.joinToString(",")}]"
    }
}

