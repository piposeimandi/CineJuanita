# Instrucciones para el agente: Pelis Juanitas Kids

## Objetivo

Construir una aplicación Android llamada **Pelis Juanitas Kids** para
instalar en una tablet Lenovo con Android, utilizada por una niña de 10
años.

La aplicación debe ofrecer acceso controlado al sitio web de Pelis
Juanitas para navegar por su catálogo y reproducir los videos, sin
habilitar Chrome ni ofrecer navegación web general.

El proyecto debe ser mantenible, sencillo de compilar y entregar tanto
el código fuente como un APK de prueba.

## Contexto de desarrollo

-   El entorno de desarrollo del usuario es Fedora Linux.
-   El agente de programación disponible es OpenCode (si el ejecutable o
    entorno tiene otro nombre, no asumirlo: verificarlo).
-   La aplicación debe ser Android nativa, preferentemente Kotlin +
    Android Studio/Gradle.
-   Usar Android WebView como primera alternativa para mostrar el sitio,
    siempre que las pruebas demuestren que el sitio y sus reproductores
    funcionan correctamente.
-   No asumir una versión de Android, modelo exacto de tablet ni
    arquitectura del dispositivo: solicitar o detectar esos datos antes
    de fijar `minSdk` o tomar decisiones de compatibilidad.
-   La URL exacta de Pelis Juanitas todavía debe ser proporcionada por
    el usuario. No inventarla ni buscar dominios parecidos y asumir que
    son el sitio correcto.

## Requisitos funcionales

1.  Al iniciar, mostrar directamente el sitio de Pelis Juanitas en una
    vista integrada.
2.  Permitir navegar por las secciones internas necesarias para explorar
    el catálogo y elegir una película.
3.  Permitir la reproducción de videos dentro de la aplicación, si el
    sitio lo soporta.
4.  No mostrar una barra de direcciones ni permitir que la niña escriba
    URLs.
5.  No ofrecer una búsqueda web general ni acceso a Google u otros
    buscadores.
6.  Bloquear navegación a dominios no autorizados.
7.  Bloquear ventanas emergentes, nuevas ventanas y aperturas externas,
    salvo que una dependencia técnica legítima del reproductor requiera
    un tratamiento explícito y seguro.
8.  No permitir descargas de archivos desde la página.
9.  No abrir automáticamente enlaces externos en Chrome ni en otro
    navegador.
10. Incluir una pantalla de error sencilla y comprensible cuando no haya
    conexión o el sitio no esté disponible.
11. Permitir volver a la pantalla anterior dentro del sitio, sin salir
    del entorno controlado.
12. La aplicación debe poder cerrarse normalmente por el adulto; no
    implementar mecanismos para ocultarla, impedir su desinstalación o
    evadir los controles del dispositivo.

## Seguridad y privacidad: requisitos obligatorios

La aplicación está destinada a una menor. La seguridad debe formar parte
del diseño desde el comienzo.

-   Aplicar una **lista permitida (allowlist)** de dominios y esquemas.
    Denegar por defecto todo dominio no aprobado.
-   Antes de definir la allowlist, inspeccionar el sitio real y
    documentar los dominios que utiliza para:
    -   página principal y catálogo;
    -   recursos estáticos indispensables;
    -   reproductor y entrega de video;
    -   subtítulos, si existen.
-   No permitir dominios de publicidad, rastreo o ventanas emergentes
    por el mero hecho de que aparezcan en la página. Si un recurso
    externo resulta indispensable, explicar por qué y pedir aprobación
    al usuario antes de incorporarlo.
-   Permitir únicamente HTTPS, salvo que se demuestre una necesidad
    técnica concreta y el usuario la apruebe. No desactivar la
    validación de certificados TLS.
-   No usar `addJavascriptInterface` salvo que sea estrictamente
    necesario; preferir no exponer interfaces nativas a JavaScript de
    páginas de terceros.
-   Deshabilitar acceso a archivos locales, acceso universal desde
    archivos y contenido mixto inseguro.
-   Deshabilitar descargas y la apertura de nuevas ventanas.
-   No guardar contraseñas, datos personales ni historial de navegación
    innecesario.
-   No recopilar telemetría ni enviar datos a servicios externos.
-   No solicitar permisos de cámara, micrófono, ubicación, contactos ni
    almacenamiento salvo necesidad demostrada y aprobación expresa.
-   No implementar bypass de Family Link, controles parentales,
    restricciones de horario ni políticas de Android.
-   Recordar que una allowlist de navegación no garantiza que el
    contenido de cada película, miniatura o anuncio sea apropiado para
    una niña. El adulto debe revisar el sitio y el contenido disponible.

## Investigación inicial obligatoria

Antes de escribir la aplicación completa:

1.  Solicitar al usuario la URL exacta de Pelis Juanitas.
2.  Investigar el sitio con el navegador disponible en el entorno de
    desarrollo o herramientas autorizadas. No introducir credenciales ni
    aceptar descargas sospechosas.
3.  Determinar si la página funciona dentro de Android WebView y si el
    reproductor puede reproducir contenido allí.
4.  Identificar redirecciones, dominios de video, pop-ups, anuncios y
    dependencias externas.
5.  Presentar al usuario un breve informe de viabilidad y la propuesta
    de allowlist.
6.  No aprobar automáticamente dominios desconocidos. Esperar
    confirmación del usuario para cualquier excepción.
7.  Si el sitio no funciona de forma segura en WebView, explicar el
    motivo y proponer alternativas sin convertir la aplicación en un
    navegador abierto.

No intentar eludir DRM, controles de acceso, autenticación,
restricciones geográficas ni mecanismos de protección del sitio.

## Diseño de interfaz

Crear una interfaz simple, clara y apta para una niña de 10 años:

-   Nombre visible: **Pelis Juanitas Kids**.
-   Pantalla principal con el sitio integrado.
-   Controles de navegación mínimos: atrás y recargar.
-   Sin barra de direcciones, pestañas, menú de desarrollador ni
    opciones de configuración accesibles para la niña.
-   Mensajes de error breves y amigables.
-   Diseño adaptable a la orientación y resolución de la tablet.
-   Evitar anuncios o elementos propios agregados por la aplicación.

La aplicación no debe afirmar que el contenido del sitio está
certificado como infantil.

## Compatibilidad con Family Link

La aplicación debe comportarse como una aplicación Android normal:

-   Instalable mediante APK o mecanismo estándar de Android.
-   Debe aparecer en la lista de aplicaciones administrables por Family
    Link, sujeto a las capacidades de la versión de Android y Family
    Link.
-   No modificar ni intentar administrar Family Link desde la
    aplicación.
-   No iniciar servicios persistentes ni mecanismos para evitar límites
    de tiempo.
-   Documentar cómo instalarla y cómo autorizarla desde la cuenta
    parental.

## Arquitectura sugerida

Empezar con una arquitectura pequeña y fácil de mantener:

-   Kotlin.
-   Android Gradle Plugin y Gradle compatibles entre sí.
-   Una `Activity` principal.
-   Android WebView encapsulado en una clase o componente dedicado.
-   Una clase central para validar navegación y aplicar la allowlist.
-   URL inicial configurable en un único lugar, sin distribuirla por el
    código.
-   Tests unitarios para la validación de URLs y dominios.
-   No agregar backend, base de datos ni servicios en la nube: no son
    necesarios para la primera versión.

No agregar librerías externas si la plataforma Android resuelve el
requisito.

## Criterios técnicos de navegación

La validación debe analizar correctamente el esquema y el host de cada
URL. No usar comprobaciones ingenuas como
`url.contains("pelisjuanitas")`.

Ejemplos que deben tratarse con cuidado:

-   `https://dominio-permitido.example/`: solo permitido si el host
    exacto está en la allowlist.
-   `https://dominio-permitido.example.malicioso.test/`: debe
    bloquearse.
-   `https://malicioso.test/?next=dominio-permitido.example`: debe
    bloquearse.
-   `javascript:`, `file:`, `content:`, `intent:`, `data:` y esquemas
    desconocidos: bloquear por defecto.
-   Redirecciones: volver a validar el destino final y cada navegación.
-   Subdominios: no permitirlos automáticamente. Autorizar cada host
    exacto o definir explícitamente una regla de subdominios revisada
    por el usuario.

Los enlaces externos no deben delegarse a aplicaciones instaladas en el
dispositivo.

## Pruebas y aceptación

La primera versión se considera aceptable cuando:

1.  Compila sin errores en el entorno Fedora del usuario.
2.  Se instala en la tablet de prueba.
3.  Abre la URL inicial correcta.
4.  Permite navegar por las páginas internas aprobadas.
5.  Reproduce al menos un video de prueba, si el sitio lo permite en
    WebView.
6.  Bloquea un dominio externo no aprobado.
7.  Bloquea pop-ups y nuevas ventanas.
8.  No abre Chrome al tocar enlaces externos.
9.  No permite descargas.
10. No solicita permisos innecesarios.
11. Los controles de Family Link siguen funcionando normalmente.
12. La aplicación muestra un mensaje útil cuando no hay conexión.

Crear pruebas automatizadas para la lógica de allowlist y documentar las
pruebas manuales realizadas en la tablet.

## Entregables

-   Proyecto Android completo y ordenado.
-   Código fuente Kotlin.
-   Configuración Gradle reproducible.
-   README con requisitos, preparación del entorno Fedora, compilación e
    instalación.
-   APK de depuración para pruebas.
-   Informe de dominios autorizados y motivo de cada uno.
-   Lista de limitaciones conocidas, especialmente las relacionadas con
    reproductores externos.
-   Instrucciones para actualizar y volver a compilar la aplicación.

No afirmar que el APK funciona en la tablet hasta haberlo instalado y
probado realmente.

## Forma de trabajo del agente

Trabajar por etapas pequeñas y verificables:

### Etapa 1 --- Relevamiento

Pedir la URL exacta y los datos básicos de la tablet. Analizar
viabilidad y presentar los dominios requeridos. No desarrollar todavía
una allowlist definitiva.

### Etapa 2 --- Esqueleto

Crear el proyecto Android mínimo, compilarlo y verificar que inicia una
pantalla básica.

### Etapa 3 --- WebView controlado

Integrar WebView, navegación segura, allowlist inicial aprobada, bloqueo
de pop-ups y descargas.

### Etapa 4 --- Reproducción

Probar los reproductores del sitio y solicitar aprobación para cualquier
dominio adicional imprescindible.

### Etapa 5 --- Pruebas y entrega

Ejecutar pruebas, generar APK, documentar instalación en Lenovo y
entregar el proyecto completo.

Al terminar cada etapa, informar qué se hizo, qué se probó, qué falta y
cualquier decisión que requiera aprobación del usuario. No continuar con
decisiones de seguridad ambiguas sin consultar.

## Primera acción solicitada

Comenzá por la **Etapa 1 --- Relevamiento**. Pedí al usuario la URL
exacta de Pelis Juanitas y los datos de modelo/versión Android de la
tablet Lenovo. Explicá qué información necesitás inspeccionar y esperá
esos datos antes de implementar la aplicación.
