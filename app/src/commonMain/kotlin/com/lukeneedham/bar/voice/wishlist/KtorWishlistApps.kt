package com.lukeneedham.bar.voice.wishlist

import com.lukeneedham.common.logger.Logger
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

/** Reads `apps.json` of ci-workflows (a public file) and keeps the list once it has it: the list of apps hardly ever changes. */
class KtorWishlistApps(
    private val client: HttpClient,
    private val url: String = appsUrl,
) : WishlistApps {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private var cached: List<WishlistApp>? = null

    override suspend fun list(): List<WishlistApp>? {
        cached?.let { return it }
        return try {
            val response = client.get(url)
            if (!response.status.isSuccess()) {
                Logger.w("The list of apps answered ${response.status}", tag = "Wishlist")
                return null
            }
            val apps = json.decodeFromString<List<WishlistAppDto>>(response.bodyAsText()).mapNotNull { it.toDomain() }
            apps.takeIf { it.isNotEmpty() }?.also { cached = it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Could not read the list of apps", e, tag = "Wishlist")
            null
        }
    }

    companion object {
        const val appsUrl = "https://raw.githubusercontent.com/LukeNeedham/ci-workflows/main/apps.json"
    }
}
