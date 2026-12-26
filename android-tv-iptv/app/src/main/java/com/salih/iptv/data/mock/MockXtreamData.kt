package com.salih.iptv.data.mock

import com.salih.iptv.data.model.Category
import com.salih.iptv.data.model.CategoryWithChannels
import com.salih.iptv.data.model.LiveChannel
import com.salih.iptv.data.model.XtreamCredentials

/**
 * Gerçek Xtream Codes API bağlanana kadar kullanılan örnek katalog.
 * Stream URL'leri herkese açık örnek HLS kaynaklarıdır (oynatıcı iskeleti için).
 */
object MockXtreamData {

    val categories: List<Category> = listOf(
        Category(id = "1", name = "Haber"),
        Category(id = "2", name = "Spor"),
        Category(id = "3", name = "Eğlence"),
        Category(id = "4", name = "Belgesel"),
    )

    private fun channel(
        id: Int,
        name: String,
        categoryId: String,
        url: String,
    ) = LiveChannel(
        streamId = id,
        name = name,
        categoryId = categoryId,
        streamIcon = null,
        streamUrl = url,
    )

    // Big Buck Bunny / Sintel / Elephants Dream — güvenilir demo HLS/MP4 kaynakları
    private const val DEMO_BBB =
        "https://storage.googleapis.com/shaka-demo-assets/bbb-dark-truths-hls/hls.m3u8"
    private const val DEMO_SINTEL =
        "https://storage.googleapis.com/shaka-demo-assets/angel-one-hls/hls.m3u8"
    private const val DEMO_TEARS =
        "https://storage.googleapis.com/exoplayer-test-media-1/mp4/android-screens-10s.mp4"

    val channels: List<LiveChannel> = listOf(
        channel(1001, "TR Haber 1 (Demo)", "1", DEMO_BBB),
        channel(1002, "TR Haber 2 (Demo)", "1", DEMO_SINTEL),
        channel(2001, "Spor Arena (Demo)", "2", DEMO_BBB),
        channel(2002, "Futbol Extra (Demo)", "2", DEMO_SINTEL),
        channel(2003, "Basketbol TV (Demo)", "2", DEMO_TEARS),
        channel(3001, "Komedi HD (Demo)", "3", DEMO_BBB),
        channel(3002, "Dizi Box (Demo)", "3", DEMO_SINTEL),
        channel(4001, "Doğa Belgesel (Demo)", "4", DEMO_TEARS),
        channel(4002, "Tarih Kanalı (Demo)", "4", DEMO_BBB),
    )

    fun groupedCatalog(): List<CategoryWithChannels> =
        categories.map { category ->
            CategoryWithChannels(
                category = category,
                channels = channels.filter { it.categoryId == category.id },
            )
        }.filter { it.channels.isNotEmpty() }

    /**
     * Gerçek API'deki canlı yayın URL kalıbı (ileride kullanılacak):
     * {server}/live/{username}/{password}/{streamId}.ts|.m3u8
     */
    fun buildLiveStreamUrl(credentials: XtreamCredentials, streamId: Int): String {
        val base = credentials.serverUrl.trimEnd('/')
        return "$base/live/${credentials.username}/${credentials.password}/$streamId.m3u8"
    }
}
