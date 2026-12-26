package com.salih.iptv.data.model

/**
 * Xtream Codes abonelik kimlik bilgileri.
 * Gerçek API: {serverUrl}/player_api.php?username=...&password=...
 */
data class XtreamCredentials(
    val serverUrl: String,
    val username: String,
    val password: String,
) {
    val isComplete: Boolean
        get() = serverUrl.isNotBlank() && username.isNotBlank() && password.isNotBlank()
}

data class Category(
    val id: String,
    val name: String,
    val parentId: Int = 0,
)

data class LiveChannel(
    val streamId: Int,
    val name: String,
    val categoryId: String,
    val streamIcon: String? = null,
    val epgChannelId: String? = null,
    /** Ham stream yolu veya tam URL; player katmanı çözümler. */
    val streamUrl: String,
)

data class CategoryWithChannels(
    val category: Category,
    val channels: List<LiveChannel>,
)

sealed interface CatalogLoadState {
    data object Idle : CatalogLoadState
    data object Loading : CatalogLoadState
    data class Ready(val groups: List<CategoryWithChannels>) : CatalogLoadState
    data class Error(val message: String) : CatalogLoadState
}
