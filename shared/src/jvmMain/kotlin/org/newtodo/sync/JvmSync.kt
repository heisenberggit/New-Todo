package org.newtodo.sync

import java.util.Base64
import java.util.UUID

actual fun basicCredentials(username: String, password: String): String {
    val credentials = "$username:$password"
    return Base64.getEncoder().encodeToString(credentials.toByteArray(Charsets.UTF_8))
}

actual fun generateUuid(): String = UUID.randomUUID().toString()