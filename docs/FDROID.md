# Resona release notes

Resona (`com.shoushudou.resona`) is distributed through
[GitHub Releases](https://github.com/Shoushudou/Resona/releases).

## Asset licenses

General third-party notices are tracked in `THIRD_PARTY_NOTICES.md`; the short
copy bundled in the app is `app/src/main/assets/licenses/THIRD_PARTY_NOTICES.md`.
Dependency license review lives in `docs/DEPENDENCY_LICENSES.md`.

| Asset | Source | License evidence |
| --- | --- | --- |
| `app/src/main/res/font/gflex_variable.ttf` | Google Sans Flex, `https://fonts.google.com/specimen/Google+Sans+Flex/license?preview.script=Latn` | SIL Open Font License 1.1 |
| `app/src/main/res/font/genre_variable.ttf` | Roboto Flex, `https://github.com/googlefonts/roboto-flex` | SIL Open Font License 1.1 |

## Native and binary Maven artifacts

| Artifact | Native library in APK | License/source evidence |
| --- | --- | --- |
| `org.jellyfin.media3:media3-ffmpeg-decoder:1.9.0+1` | `libffmpegJNI.so` | Maven POM declares GPL-3.0, `https://github.com/jellyfin/jellyfin-androidx-media` |
| `io.github.kyant0:taglib:1.0.6` | `libtaglib.so` | Maven POM declares Apache-2.0, `https://github.com/Kyant0/taglib` |
| `androidx.graphics:graphics-shapes:1.1.0` | `libandroidx.graphics.path.so` | Google Maven, Apache-2.0 |

The FFmpeg decoder bundled in release APKs is GPL-3.0, consistent with the
Resona source license (GPL-3.0).
