package com.lukeneedham.bar.voice.models

/** Credentials for one [provider], set up once and shared by every model that uses it. An empty [baseUrl] is the provider's default address. */
data class ModelAccount(
    val id: String,
    val name: String,
    val provider: ProviderKind,
    val baseUrl: String = "",
    val apiKey: String = "",
) {
    /** The address to call, with the default filled in and no trailing slash. */
    val effectiveBaseUrl: String
        get() = baseUrl.trim().ifEmpty { provider.defaultBaseUrl }.trimEnd('/')

    val isKeyMissing: Boolean
        get() = provider.needsKey && apiKey.isBlank()

    val isAddressMissing: Boolean
        get() = provider.needsAddress && baseUrl.isBlank()

    /** Models on this account cannot work yet. */
    val isIncomplete: Boolean
        get() = isKeyMissing || isAddressMissing
}
