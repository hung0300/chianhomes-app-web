package com.example.data

import com.example.model.WebsiteCheckState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object WebsiteStatusChecker {
    suspend fun checkChianWebsite(urlString: String = ChianCatalog.WEBSITE_URL): WebsiteCheckState {
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(urlString)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    instanceFollowRedirects = true
                }
                try {
                    val code = connection.responseCode
                    val resolved = connection.url.toString()
                    if (code in 200..399) {
                        WebsiteCheckState.Reachable(statusCode = code, finalUrl = resolved)
                    } else {
                        WebsiteCheckState.Unreachable("Máy chủ phản hồi mã HTTP $code")
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrElse { error ->
                WebsiteCheckState.Unreachable(
                    error.localizedMessage ?: "Không thể kết nối tới chianhomes.com lúc này",
                )
            }
        }
    }
}
