# Limitaciones conocidas — Pelis Juanitas Kids

1. **Cloudflare:** el sitio está detrás de Cloudflare. El challenge gestionado puede bloquear
   Android WebView (user-agent no reconocido). Hay que probar en la tablet real. Si falla,
   mitigación posible: usar un user-agent de Chrome desktop (no garantiza pasar).
2. **Player (stellarconductornexus.com):** carga `wvdetect.js` y un captcha propio
   (`cst-captcha`). Puede bloquear o pedir captcha adicional dentro del reproductor en WebView.
3. **Anuncios en embeds:** los hosts de video cargan `adcheck.js` y `disable-devtool.js`.
   Se bloquean los dominios de tracking conocidos, pero el player puede mostrar anuncios
   propios dentro del iframe permitido.
4. **Subtítulos:** dependen de `rest.opensubtitles.org` y del corsproxy de pelisjuanita.com.
   Si alguno falla, no habrá subtítulos.
5. **Contenido:** la allowlist no garantiza que cada película/miniatura/anuncio sea apto
   para una niña. El adulto debe revisar el sitio y el contenido disponible.
6. **Arquitectura:** se asume `arm64-v8a` para la tablet Lenovo Idea Tab 11; confirmar al
   instalar. `minSdk=26`.
7. **Sin modo offline:** la app requiere conexión para todo.
8. **Captcha de entrada:** el sitio exige un captcha de 4 dígitos antes del catálogo; un adulto
   debe verificar la primera vez (y posiblemente cada sesión).