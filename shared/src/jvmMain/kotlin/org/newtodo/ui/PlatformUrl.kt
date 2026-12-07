package org.newtodo.ui

import java.awt.Desktop
import java.net.URI

actual fun openExternalUrl(url: String) {
    runCatching {
        val desktop = Desktop.getDesktop()
        if (Desktop.isDesktopSupported() && desktop.isSupported(Desktop.Action.BROWSE)) {
            desktop.browse(URI(url))
        }
    }
}
