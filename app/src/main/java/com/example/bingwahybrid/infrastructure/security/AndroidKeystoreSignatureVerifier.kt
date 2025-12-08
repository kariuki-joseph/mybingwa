package com.example.bingwahybrid.infrastructure.security

import com.example.bingwahybrid.domain.security.SignatureVerifier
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

    override fun verify(data: ByteArray, signature: ByteArray, publicKey: ByteArray): Boolean {
        return try {
            val publicKeyObject = java.security.KeyFactory.getInstance("RSA")
                .generatePublic(java.security.spec.X509EncodedKeySpec(publicKey))

            val signatureInstance = Signature.getInstance(SIGNATURE_ALGORITHM)
            signatureInstance.initVerify(publicKeyObject)
            signatureInstance.update(data)
            signatureInstance.verify(signature)
        } catch (e: Exception) {
            false
        }
    }

    fun createCanonicalPayload(data: Any?): String {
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
                    val jsonObject = JSONObject()
                    jsonObject.put("value", data.toString())
                    createCanonicalObject(jsonObject)
                } catch (e: Exception) {
                    val tempObject = JSONObject()
                    tempObject.put("temp", data.toString())
                    val jsonString = tempObject.toString()
                    jsonString.substringAfter("\"temp\":").substringBefore("}").trim()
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

