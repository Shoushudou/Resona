package com.shoushudou.resona.presentation.jellyfin

import com.shoushudou.resona.R
import com.shoushudou.resona.data.network.jellyfin.JellyfinHttpException
import com.shoushudou.resona.data.stream.ServerUrlException
import com.shoushudou.resona.utils.UserText
import com.shoushudou.resona.utils.userText
import org.json.JSONException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** Explains a failed Jellyfin sign-in or sync. */
fun jellyfinErrorText(error: Throwable, signingIn: Boolean): UserText = when (error) {
    is ServerUrlException -> userText(error.error.messageRes)
    is JellyfinHttpException -> when {
        error.statusCode == 401 && signingIn -> userText(R.string.jellyfin_error_wrong_credentials)
        error.statusCode == 401 -> userText(R.string.jellyfin_error_session_expired)
        error.statusCode == 404 && signingIn -> userText(R.string.jellyfin_error_not_jellyfin)
        else -> userText(R.string.navidrome_error_server_error, error.statusCode)
    }
    is JSONException -> userText(R.string.jellyfin_error_not_jellyfin)
    is SSLException -> userText(R.string.navidrome_error_secure_connection)
    is UnknownHostException, is ConnectException, is NoRouteToHostException, is InterruptedIOException ->
        userText(R.string.navidrome_error_unreachable)
    else -> userText(R.string.error_unknown)
}
