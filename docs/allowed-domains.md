# Dominios autorizados — Pelis Juanitas Kids

Fuente: análisis de tráfico real (HAR) de `https://pelisjuanita.com/`.

## Permitidos (núcleo)

| Dominio | Motivo |
|---|---|
| pelisjuanita.com | Página, catálogo, CSS/JS, imágenes, API, corsproxy de subtítulos |
| image.tmdb.org | Posters/thumbnails del catálogo |
| flagcdn.com | Banderas (cosmético) |
| cdnjs.cloudflare.com | Font Awesome (iconos UI) |
| fonts.googleapis.com | Google Fonts |
| fonts.gstatic.com | Google Fonts (archivos) |
| rest.opensubtitles.org | Búsqueda de subtítulos |
| data.vidsrc.sh | API + wasm del reproductor |
| cdn.jsdelivr.net | hls.js (reproducción HLS) |
| unpkg.com | lottie-player (animaciones) |
| www.gstatic.com | Firebase SDK + Cast SDK |
| s-gke-usc1-nssi3-61.firebaseio.com | Firebase Realtime DB (reacciones) |
| vidapi.cloud | Thumbnails VTT del video |

## Permitidos (reproductor / video) — aprobados por el usuario

| Dominio | Motivo / riesgo |
|---|---|
| vsembed.su | Embed player (iframe). Carga adcheck.js, disable-devtool.js. |
| stellarconductornexus.com | Embed player (iframe). Carga captcha propio, wvdetect.js, disable-devtool.js. |
| bluebellandbramble.space | API + entrega HLS del video (segmentos). |
| bysesukior.com | Embed player (iframe) usado por el sitio para reproducir películas. |
| vimeus.net | Embed player (iframe) usado por el sitio para reproducir películas. |
| voe.sx | Embed player (iframe) usado por el sitio para reproducir películas. |
| ssl.p.jwpcdn.com | CDN de JW Player (entrega de video). |
| entitlements.jwplayer.com | Licencias JW Player (necesario para JW embeds). |
| www.youtube.com | API de YouTube (trailers). |

## Bloqueados (publicidad, rastreo, pop-ups)

| Dominio | Motivo |
|---|---|
| static.cloudflareinsights.com | Beacon de analítica Cloudflare |
| s10.histats.com | Histats (analytics) |
| acscdn.com | aclib.js (librería de anuncios) |
| vidsrc.sh | adcheck.js (verificación de anuncios) |
| weekendwoodworkingprojects.com | Tracking gif |

## No necesario en allowlist (proxeados por pelisjuanita.com)

- subtitlecat.com (subtítulos vía corsproxy.php).