# HybridConnect WebSocket Client Implementation Guide

## Overview

This guide provides detailed instructions for creating a Kotlin WebSocket client using **only Ktor Client** (not server) to connect to a HybridConnect Ktor WebSocket server. The client must scan a QR code, decrypt the connection URL, establish a WebSocket connection, and handle bidirectional communication with the server.

## Requirements

### Dependencies

Use **only Ktor Client dependencies**. Do **not** include any Ktor Server dependencies.

Required dependencies:
```kotlin
dependencies {
    val ktorVersion = "3.3.3"
    
    implementation("io.ktor:ktor-client-core:$ktorVersion")
    implementation("io.ktor:ktor-client-cio:$ktorVersion") // or ktor-client-android for Android
    implementation("io.ktor:ktor-client-websockets:$ktorVersion")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
}
```

## QR Code Decryption

The connection URL is encrypted in the QR code and must be decrypted before connecting.

### Encryption Details

- **Algorithm**: AES/CBC/PKCS5Padding
- **Secret Key**: `"HybridConnect2025SecretKey"`
- **Key Derivation**: SHA-256 hash of the secret key
- **Format**: Base64 encoded (NO_WRAP)
- **Structure**: First 16 bytes are the IV, followed by encrypted data

### Decryption Steps

1. Base64 decode the scanned QR code string
2. Extract first 16 bytes as IV
3. Extract remaining bytes as encrypted data
4. Generate AES key: SHA-256 hash of secret key
5. Decrypt using AES/CBC/PKCS5Padding with the IV
6. Result: Plain text URL in format `"http://{ipAddress}:8080/ws"`

### Example Implementation

```kotlin
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.util.Base64

object QRCodeDecryption {
    private const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
    private const val IV_SIZE = 16
    private const val SECRET_KEY = "HybridConnect2025SecretKey"
    
    fun decrypt(encryptedText: String): String {
        val combined = Base64.getDecoder().decode(encryptedText)
        val iv = ByteArray(IV_SIZE).apply {
            System.arraycopy(combined, 0, this, 0, IV_SIZE)
        }
        val encryptedBytes = ByteArray(combined.size - IV_SIZE).apply {
            System.arraycopy(combined, IV_SIZE, this, 0, size)
        }
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, generateKey(), IvParameterSpec(iv))
        }
        return String(cipher.doFinal(encryptedBytes), Charsets.UTF_8)
    }
    
    private fun generateKey(): SecretKeySpec {
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(SECRET_KEY.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(hash, "AES")
    }
}
```

## Connection Flow

1. Scan QR code to get encrypted string
2. Decrypt using the shared secret key
3. Parse the decrypted URL to extract host, port, and path
4. Establish WebSocket connection using Ktor Client
5. Send initial connection message:
   ```json
   {
     "event": "connect",
     "connectId": "{unique_connect_id}",
     "appName": "{your_app_name}"
   }
   ```
6. Wait for server confirmation:
   ```json
   {
     "event": "connected",
     "connectId": "{your_connect_id}"
   }
   ```

## Message Format

All messages are JSON strings with this structure:

```json
{
  "event": "event_name",
  "connectId": "client_connection_id",
  "data": { /* optional data object or string */ }
}
```

## Events Client Must Handle (Incoming from Server)

The client must implement handlers for these server events:

### `command.app.get_state`

- **Purpose**: Server requests current app state
- **Response**: Send `app_state.changed` event with current state
- **Example Response**:
  ```json
  {
    "event": "app_state.changed",
    "connectId": "{connectId}",
    "data": "{\"state\": \"active\"}"
  }
  ```

### `command.app.set_state`

- **Purpose**: Server sets app state
- **Action**: Update local app state
- **No response required** (acknowledgment optional)

### `offers.sync`

- **Purpose**: Server requests offers synchronization
- **Response**: Send `offers.sync.ack` with offers data
- **Example Response**:
  ```json
  {
    "event": "offers.sync.ack",
    "connectId": "{connectId}",
    "data": "[{/* offer objects */}]"
  }
  ```

### `task.offers.update`

- **Purpose**: Server sends offer update request
- **Action**: Update local offers with provided data
- **Response**: Optional acknowledgment

### `airtime_balance.sync`

- **Purpose**: Server requests or sets airtime balance
- **Behavior**:
  - If `data.balance` exists: Server is setting balance (update local)
  - If no `data.balance`: Server is requesting balance
- **Response** (when requested):
  ```json
  {
    "event": "airtime_balance.sync",
    "connectId": "{connectId}",
    "data": "{\"balance\": 100.0}"
  }
  ```

### `airtime_used.sync`

- **Purpose**: Server requests or sets airtime used
- **Behavior**:
  - If `data.used` exists: Server is setting used amount (update local)
  - If no `data.used`: Server is requesting used amount
- **Response** (when requested):
  ```json
  {
    "event": "airtime_used.sync",
    "connectId": "{connectId}",
    "data": "{\"used\": 50.0}"
  }
  ```

### `EVENT_SEND_MESSAGE`

- **Purpose**: Server sends a transaction message to process
- **Action**: Process the message (e.g., M-Pesa transaction)
- **Response**: Send `EVENT_MESSAGE_SENT` when message is sent
- **Response**: Send `EVENT_ACK_MESSAGE` when message is acknowledged
- **Example Responses**:
  ```json
  {
    "event": "EVENT_MESSAGE_SENT",
    "connectId": "{connectId}",
    "data": "{\"mpesaCode\": \"ABC123\"}"
  }
  ```
  ```json
  {
    "event": "EVENT_ACK_MESSAGE",
    "connectId": "{connectId}",
    "data": "{\"mpesaCode\": \"ABC123\"}"
  }
  ```

### `connected`

- **Purpose**: Server confirms successful connection
- **Action**: Mark connection as established

### `error`

- **Purpose**: Server sends error message
- **Action**: Handle error appropriately

## Events Client Can Send (Outgoing to Server)

The client can emit these events:

- `connect` - Initial connection
- `app_state.changed` - Notify state change
- `offers.sync.ack` - Send offers data
- `airtime_balance.sync` - Send balance data
- `airtime_used.sync` - Send used amount
- `EVENT_MESSAGE_SENT` - Notify message sent
- `EVENT_ACK_MESSAGE` - Acknowledge message

## Data Extraction Helper

The server may send `data` as a JSON string that needs to be parsed again:

```kotlin
// Example: data might be a string containing JSON
val dataString = json.get("data")?.asString
val dataObject = JsonParser.parseString(dataString).asJsonObject
val balance = dataObject.get("balance")?.asDouble
```

## Implementation Requirements

1. Create a WebSocket client class using Ktor Client
2. Implement QR code decryption functionality
3. Handle connection lifecycle (connect, disconnect, reconnect)
4. Implement all event handlers listed above
5. Provide methods to query local data (app state, offers, airtime balance, etc.)
6. Support bidirectional communication (send and receive messages)
7. Handle connection errors and reconnection logic
8. Use coroutines for async operations
9. Parse and construct JSON messages using Gson

## Connection Details

- **Default Port**: 8080
- **WebSocket Path**: `/ws`
- **Protocol**: WebSocket over HTTP
- **Ping Period**: 15 seconds (server-side)
- **Timeout**: 30 seconds (server-side)

## Important Notes

- ⚠️ **Do not use Ktor Server dependencies** - only Ktor Client
- The `connectId` must be unique per client connection
- All messages must include `connectId` in the JSON payload
- The `data` field can be a JSON object, JSON string, or null
- Handle malformed messages gracefully
- Implement proper error handling and logging

## Example Client Structure

```kotlin
class HybridConnectClient {
    private val client = HttpClient(CIO) {
        install(WebSockets)
    }
    
    suspend fun connect(encryptedQrCode: String, connectId: String, appName: String) {
        // 1. Decrypt QR code
        val decryptedUrl = QRCodeDecryption.decrypt(encryptedQrCode)
        
        // 2. Parse URL
        val url = URL(decryptedUrl)
        val host = url.host
        val port = url.port
        val path = url.path
        
        // 3. Connect WebSocket
        client.webSocket(method = HttpMethod.Get, host = host, port = port, path = path) {
            // 4. Send connection message
            send(buildMessage(
                "event" to "connect",
                "connectId" to connectId,
                "appName" to appName
            ))
            
            // 5. Listen for messages
            for (frame in incoming) {
                when (frame) {
                    is Frame.Text -> handleMessage(frame.readText())
                    is Frame.Close -> break
                    else -> {}
                }
            }
        }
    }
    
    private suspend fun handleMessage(message: String) {
        // Parse and handle server events
    }
}
```

## License

This implementation guide is part of the HybridConnect project.

