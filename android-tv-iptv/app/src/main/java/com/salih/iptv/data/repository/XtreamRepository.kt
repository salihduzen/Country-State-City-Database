package com.salih.iptv.data.repository

import com.salih.iptv.data.mock.MockXtreamData
import com.salih.iptv.data.model.CategoryWithChannels
import com.salih.iptv.data.model.LiveChannel
import com.salih.iptv.data.model.XtreamCredentials
import kotlinx.coroutines.delay

/**
 * Xtream Codes veri katmanı.
 *
 * Şu an: mock katalog.
 * Sonra: player_api.php (get_live_categories / get_live_streams) + live/{user}/{pass}/{id}.m3u8
 */
class XtreamRepository(
    private val credentialsStore: CredentialsStore,
    private val useMock: Boolean = true,
) {

    fun hasSavedCredentials(): Boolean = credentialsStore.read() != null

    fun savedCredentials(): XtreamCredentials? = credentialsStore.read()

    suspend fun saveCredentials(credentials: XtreamCredentials) {
        credentialsStore.save(credentials)
    }

    suspend fun clearCredentials() {
        credentialsStore.clear()
    }

    /**
     * Kaydedilmiş kimlik bilgileriyle katalog çeker.
     * Mock modda ağ yok; kısa gecikme ile yükleme durumu simüle edilir.
     */
    suspend fun fetchLiveCatalog(): List<CategoryWithChannels> {
        val credentials = credentialsStore.read()
            ?: error("Abonelik bilgisi bulunamadı. Önce giriş yapın.")

        if (useMock) {
            delay(600)
            return MockXtreamData.groupedCatalog()
        }

        // TODO: Gerçek Xtream Codes API
        // GET {server}/player_api.php?username=...&password=...&action=get_live_categories
        // GET {server}/player_api.php?username=...&password=...&action=get_live_streams
        error("Gerçek API henüz bağlanmadı. useMock=true kullanın. ($credentials)")
    }

    fun resolveStreamUrl(channel: LiveChannel): String {
        if (useMock) return channel.streamUrl
        val credentials = credentialsStore.read()
            ?: return channel.streamUrl
        return MockXtreamData.buildLiveStreamUrl(credentials, channel.streamId)
    }

    fun findChannel(streamId: Int): LiveChannel? =
        MockXtreamData.channels.find { it.streamId == streamId }
}
