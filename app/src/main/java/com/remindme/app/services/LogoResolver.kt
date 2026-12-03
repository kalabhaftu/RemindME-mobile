package com.remindme.app.services

import com.remindme.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class BrandSearchResult(
    val name: String,
    val domain: String,
    val iconUrl: String
)

object LogoResolver {
    private fun clientId(): String = BuildConfig.BRANDFETCH_CLIENT_ID.trim()
    val isConfigured: Boolean get() = clientId().isNotBlank()

    fun logoUrl(domain: String?): String? {
        val cleanDomain = domain
            ?.trim()
            ?.removePrefix("https://")
            ?.removePrefix("http://")
            ?.substringBefore('/')
            ?.removePrefix("www.")
            ?.takeIf { it.contains('.') && !it.contains(' ') }
            ?: return null
        val clientId = clientId().takeIf(String::isNotBlank) ?: return null
        return "https://cdn.brandfetch.io/domain/$cleanDomain/w/128/h/128/icon.webp/fallback/404?c=$clientId"
    }

    fun fallbackUrls(domain: String?): List<String> {
        val cleanDomain = domain
            ?.trim()
            ?.removePrefix("https://")
            ?.removePrefix("http://")
            ?.substringBefore('/')
            ?.removePrefix("www.")
            ?.takeIf { it.contains('.') && !it.contains(' ') }
            ?: return emptyList()
        return listOfNotNull(
            logoUrl(cleanDomain),
            "https://icon.horse/icon/$cleanDomain"
        ).distinct()
    }

    suspend fun search(query: String): List<BrandSearchResult> = withContext(Dispatchers.IO) {
        val trimmedQuery = query.trim()
        val clientId = clientId()
        if (trimmedQuery.length < 2 || clientId.isBlank()) return@withContext emptyList()

        runCatching {
            val encodedQuery = URLEncoder.encode(trimmedQuery, Charsets.UTF_8.name()).replace("+", "%20")
            val encodedClientId = URLEncoder.encode(clientId, Charsets.UTF_8.name())
            val connection = (URL("https://api.brandfetch.io/v2/search/$encodedQuery?c=$encodedClientId&limit=5")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "RemindME Android")
                setRequestProperty("Referer", "${BuildConfig.WEB_API_URL.trimEnd('/')}/")
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching emptyList()
                val matches = JSONArray(connection.inputStream.bufferedReader().use { it.readText() })
                buildList {
                    repeat(matches.length()) { index ->
                        val match = matches.optJSONObject(index) ?: return@repeat
                        val name = match.optString("name").trim()
                        val domain = match.optString("domain").trim().lowercase().removePrefix("www.")
                        val iconUrl = match.optString("icon")
                            .trim()
                            .takeUnless { it.contains("/fallback/lettermark/") }
                            .orEmpty()
                        if (name.isNotBlank() && domain.isNotBlank()) {
                            add(BrandSearchResult(name = name, domain = domain, iconUrl = iconUrl))
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }
        }.getOrElse { emptyList() }
    }
}
