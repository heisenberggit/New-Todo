package org.newtodo.ui

import android.content.Intent
import android.net.Uri
import org.newtodo.AppContext

actual fun openExternalUrl(url: String) {
    val context = AppContext.application ?: return
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
