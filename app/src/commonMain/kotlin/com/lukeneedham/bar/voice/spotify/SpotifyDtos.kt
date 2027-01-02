package com.lukeneedham.bar.voice.spotify

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Everything is nullable: the answer of the server is not trusted. */
@Serializable
data class SpotifyTokenDto(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_in") val expiresIn: Long? = null,
)

@Serializable
data class SpotifySearchDto(
    val tracks: SpotifyItemsDto? = null,
    val artists: SpotifyItemsDto? = null,
    val albums: SpotifyItemsDto? = null,
)

@Serializable
data class SpotifyItemsDto(
    val items: List<SpotifyItemDto?>? = null,
)

@Serializable
data class SpotifyItemDto(
    val uri: String? = null,
    val name: String? = null,
    val artists: List<SpotifyArtistDto?>? = null,
)

@Serializable
data class SpotifyArtistDto(
    val name: String? = null,
)

@Serializable
data class SpotifyPlayHistoryDto(
    val items: List<SpotifyPlayedDto?>? = null,
)

@Serializable
data class SpotifyPlayedDto(
    val track: SpotifyItemDto? = null,
)
