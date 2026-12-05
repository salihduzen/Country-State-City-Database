# Xtream IPTV — Android TV iskeleti

Xiaomi Android TV Box (ve diğer Android TV cihazlar) için Kotlin + Jetpack Compose TV iskeleti.

## Uygulama akışı

1. **Giriş** — Sunucu URL, kullanıcı adı, şifre → `SharedPreferences` (`CredentialsStore`)
2. **Katalog** — Kayıttan sonra `XtreamRepository.fetchLiveCatalog()` (şimdilik mock)
3. **Kanal listesi** — Sol kategori rayı + sağ kanal listesi, DPAD / odak yönetimi
4. **Oynatıcı** — Seçilen kanal Media3 / ExoPlayer ile tam ekran

Gerçek Xtream Codes API (`player_api.php`) henüz bağlı değil; `useMock = true`.

## Modüller

| Yol | Rol |
|-----|-----|
| `data/model` | `XtreamCredentials`, `Category`, `LiveChannel`, … |
| `data/mock` | Örnek kategori/kanal + demo HLS URL’leri |
| `data/repository` | SharedPreferences + katalog sözleşmesi |
| `ui/login` | Giriş ekranı |
| `ui/channels` | Kategori gruplu kanal listesi |
| `ui/player` | Tam ekran Media3 oynatıcı |
| `player/StreamPlayer` | ExoPlayer sarmalayıcı |

## Çalıştırma

Android Studio’da `android-tv-iptv/` klasörünü açın (SDK 35, minSdk 24). Emülatör veya Xiaomi Box’a deploy edin.

```bash
cd android-tv-iptv
./gradlew :app:assembleDebug
```

> Not: Bu ortamda Gradle wrapper JAR’ı yoksa Android Studio sync ile oluşur.

## Sonraki adım (API)

`XtreamRepository` içinde:

- `get_live_categories` / `get_live_streams`
- Stream: `{server}/live/{user}/{pass}/{streamId}.m3u8`
