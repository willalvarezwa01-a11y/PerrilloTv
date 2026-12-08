package com.perrillostv.app.data.remote

import com.perrillostv.app.core.AppConstants
import com.perrillostv.app.data.model.Session

object XtreamUrls {

    fun normalizeBase(raw: String): String {
        var value = raw.trim()
        if (value.isEmpty()) return value
        if (!value.startsWith("http://", true) && !value.startsWith("https://", true)) {
            value = "http://$value"
        }
        return value.trimEnd('/')
    }

    fun live(session: Session, streamId: String): String =
        "${session.serverUrl}/live/${session.username}/${session.password}/$streamId.${AppConstants.LIVE_FORMAT}"

    fun movie(session: Session, streamId: String, extension: String?): String =
        "${session.serverUrl}/movie/${session.username}/${session.password}/$streamId.${cleanExt(extension)}"

    fun episode(session: Session, episodeId: String, extension: String?): String =
        "${session.serverUrl}/series/${session.username}/${session.password}/$episodeId.${cleanExt(extension)}"

    private fun cleanExt(ext: String?): String {
        val value = ext?.trim()?.removePrefix(".").orEmpty()
        return value.ifBlank { "mp4" }
    }
}
