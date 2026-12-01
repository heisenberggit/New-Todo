package org.newtodo.sync

import android.util.Base64
import java.util.UUID

actual fun basicCredentials(username: String, password: String): String {
    val credentials = "$username:$password"
    return Base64.encodeToString(credentials.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
}

actual fun generateUuid(): String = UUID.randomUUID().toString()