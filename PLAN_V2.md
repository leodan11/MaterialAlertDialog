# Plan de evolución v2 — MaterialAlertDialog

> **Documento de trabajo temporal.**
> Sirve como fuente de verdad del estado del proyecto y del trabajo pendiente.
> **Cuando se completen todos los objetivos de este documento, el archivo debe eliminarse del repositorio.**

- **Rama:** `feature/views-migration`
- **Último commit:** `bff00a1` — *feat: give SettingsAlertDialog a native v2 layout and unify dialog accents*
- **Versión:** `2.0.0` (aún no publicada)
- **Fecha de actualización:** 2026-11-21

---

## 0. Reglas de trabajo

### 0.1 Economía de tokens y contexto

1. **No re-auditar el repositorio completo.** Este documento resume la arquitectura y el inventario; úsalo como punto de partida.
2. **Leer solo lo necesario.** Usar `grep`/búsquedas dirigidas y fragmentos de archivo; evitar volcar archivos completos en el chat.
3. **Trabajar en lotes pequeños.** Máximo 1–2 archivos o 1 diálogo por iteración.
4. **Un build por lote**, no por cada cambio trivial. Compilar al cerrar cada lote.
5. **No repetir contexto en las respuestas.** Resumir avances, bloqueos y siguiente paso.
6. **No crear documentación intermedia innecesaria.** Este archivo es la única bitácora temporal.
7. **Responder en español**, de forma breve y técnica.

### 0.2 Reglas técnicas

- No añadir dependencias externas nuevas; usar solo Android SDK/AndroidX y las dependencias ya existentes.
- Mantener la compilación y la preparación para JitPack en todo momento.
- La versión 2.0.0 es una ruptura mayor: eliminar APIs, builders, atributos y capas legacy; documentar la migración obligatoria.
- Mantener intactas las clases `DialogFragment` (`AlertDialogFragment`, `BottomSheetDialogFragment`, `FullScreenDialogFragment`).
- Conservar la personalidad visual de cada diálogo; compartir lenguaje visual, no clonar layouts.
- Los únicos atributos soportados son `materialDialogPrimaryColor`, `materialDialogBackgroundColor` y `materialDialogFontStyle`.
- Los temas deben seguir namespaced: `Theme.MaterialAlertDialog.DayNight`, `.Light`, `.Dark`, `.Alert`, `.Progress`.
- Cada cambio debe compilar y pasar lint antes de commitear.
- Commits convencionales y acotados; excluir siempre `.idea/compiler.xml`, `.idea/deploymentTargetSelector.xml` y `.idea/misc.xml`.

### 0.3 Regla de cierre

- **Al completar los criterios de la sección 7, eliminar este archivo (`PLAN_V2.md`) y commitear la eliminación.**

---

## 1. Estado actual del proyecto

### 1.1 Configuración

| Elemento | Valor |
|---|---|
| Módulo librería | `:AlertDialog` |
| Namespace | `com.github.leodan11.alertdialog` |
| `minSdk` / `compileSdk` / `targetSdk` | 23 / 36 / 36 |
| Kotlin/JVM | 11 |
| Build features | ViewBinding, DataBinding, BuildConfig |
| Publicación | `maven-publish`, JitPack (`jitpack.yml`) |
| Dependencias base | AndroidX Core KTX, AppCompat, Material 3 |
| Dependencias existentes | Lottie, CustomView, KTX Extensions |

### 1.2 Verificación más reciente

| Comprobación | Resultado |
|---|---|
| `:AlertDialog:lintDebug` | **0 errores**, 4 advertencias preexistentes |
| `:AlertDialog:assembleRelease` | **BUILD SUCCESSFUL** |
| `:app:assembleDebug` | **BUILD SUCCESSFUL** |

Advertencias de lint conocidas (no bloqueantes):
- `OldTargetApi` en `AlertDialog/build.gradle`.
- Dos `DiscouragedApi` en `core/FontUtils.kt` (resolución de fuentes por nombre).
- `IconLocation` en `drawable/ic_bitmap_example.jpg`.

---

## 2. Arquitectura actual

```
com.github.leodan11.alertdialog
├── <Dialog>AlertDialog.kt        → API pública: Builder + diálogo concreto
├── core/                         → utilidades opcionales v2
│   ├── BaseDialog.kt             → ciclo de vida, contexto seguro, tema, fuentes
│   ├── ComponentBase.kt          → BaseDialog + animaciones de entrada
│   ├── DialogThemeUtils.kt       → resolución central del color de acento
│   ├── FontUtils.kt              → sistema de fuentes triple
│   ├── AnimatorUtils.kt          → fade/slide/scale/shake nativos
│   └── ValidatorUtils.kt         → validaciones de campos
├── dist/                         → implementación interna de cada diálogo
│   ├── <Dialog>ComponentBase.kt  → inflado, binding, botones, callbacks
│   └── base/AlertBuilder.kt      → builder compartido
├── io/
│   ├── content/                  → `Alert`, `Config`, `DialogAlertInterface`
│   ├── models/                   → `TitleAlert`, `MessageAlert`, `IconAlert`, botones
│   └── helpers/                  → extensiones privadas de vistas
└── api/
    ├── chroma/                   → selector de color
    └── dialog/                   → AlertDialogFragment, BottomSheet, FullScreen
```

### 2.1 Responsabilidades centralizadas

- `BaseDialog`: contexto seguro, `isShowing`, `show()`, `dismiss()`, `cancel()`, resolución de colores de tema y aplicación de fuentes.
- `ComponentBase`: animación de entrada compartida.
- `AlertBuilder`: estado común de título, mensaje, icono, botones, cancelabilidad y gravedad.
- `DialogThemeUtils`: acento oficial con fallback a `?attr/colorPrimary`.
- `m_alert_dialog_actions.xml`: barra de acciones compartida por varios layouts.

### 2.2 Responsabilidades que deben seguir siendo locales

- Layout, iconografía, animaciones y composición visual de cada diálogo.
- Lógica específica: código de verificación, login, progreso, Lottie, iOS, ajustes, chroma.
- Tipografía propia de IOS (Helvetica) y de los diálogos existentes.
- Callbacks y modelos de datos propios de cada builder.

### 2.3 Atributos y temas

- Atributos oficiales v2 en `values/attrs.xml`.
- Atributos legacy `material_dialog_*` eliminados; v2 no ofrece rutas de compatibilidad.
- Temas oficiales DayNight/Light/Dark y utilitarios `Alert`/`Progress`.
- `Theme.MaterialDialog.Title.Header` para títulos alineados a inicio dentro de cabeceras con icono.

---

## 3. Inventario de diálogos

| Diálogo | Layout | Componente base | Identidad | Estado v2 | Siguiente paso |
|---|---|---|---|---|---|
| `SettingsAlertDialog` | `m_settings_dialog.xml` | `SettingsComponentBase` | Ajustes de permisos | **Piloto v2 completo** | Validar en tema oscuro y tamaños grandes |
| `AboutAlertDialog` | `m_about_dialog.xml` | `AboutComponentBase` | Información de app | **Lote B:** M3 + responsive | Revisar acción neutral y contraste final |
| `MaterialAlertDialogCentered` | `m_alert_dialog_centered.xml` | `CenteredComponentBase` | Alerta centrada | **Lote B:** M3 + responsive | Validar imagen en landscape |
| `MaterialAlertDialogEvents` | `m_alert_dialog.xml` | `EventsComponentBase` | Alertas con eventos | **Lote B:** M3 + responsive | Revisar estados y contraste final |
| `MaterialAlertDialogInput` | `m_alert_dialog_input.xml` | `InputComponentBase` | Entrada de texto | **Lote C:** M3 + teclado | Validar visualmente con fuente ampliada |
| `MaterialAlertDialogSignIn` | `m_alert_dialog_login.xml` | `SignInComponentBase` | Login | **Lote C:** M3 + teclado | Validar visualmente con fuente ampliada |
| `MaterialAlertDialogVerificationCode` | `m_alert_dialog_input_code.xml` (+ `sw600dp`) | `VerificationCodeComponentBase` | Código OTP | **Lote C:** OTP adaptable | Validar OTP y rotación en dispositivo |
| `ProgressAlertDialog` | `m_dialog_progress_bar.xml` | `ProgressComponentBase` | Progreso determinado | **Lote D:** M3 + responsive | Validar visualmente con mensajes extensos |
| `ProgressVectorAlertDialog` | `m_dialog_progress.xml` | `ProgressVectorComponentBase` | Progreso con icono | **Lote D:** M3 + responsive | Validar visualmente con mensajes extensos |
| `MaterialAlertDialogVector` | `m_dialog_progress_small.xml` | `VectorComponentBase` | Carga compacta | **Lote D:** M3 + responsive | Validar fuente ampliada |
| `IOSAlertDialog` | `ios_alert_dialog.xml` | `IOSComponentBase` | Estilo iOS | **Lote E:** responsive | Mantener Helvetica; validar visualmente mensajes largos |
| `IOSProgressDialog` | `ios_progress_alert_dialog.xml` | `ProgressIOSComponentBase` | Progreso iOS | **Lote E:** responsive | Mantener identidad iOS |
| `LottieAlertDialog` | `m_alert_dialog_lottie.xml` | `LottieComponentBase` | Animación Lottie | **Lote D:** límite responsive | Validar visualmente el fallback |
| `MaterialChromaDialog` | `m_chroma_view.xml` | API propia | Selector de color | **Lote F:** responsive | Validar interacción visual en tablet |

---

## 4. Lo aplicado hasta ahora

### 4.1 Núcleo v2 — commit `7b694f8`

- [x] Utilidades `FontUtils`, `AnimatorUtils`, `ValidatorUtils`, `BaseDialog` y `ComponentBase`.
- [x] Sistema de fuentes triple (`SYSTEM`, `MONTSERRATT`, `HELVETICA`, `ROBOTO`, `SECULAR_ONE`, `CUSTOM_RESOURCE`).
- [x] Atributos oficiales `materialDialogPrimaryColor`, `materialDialogBackgroundColor`, `materialDialogFontStyle`.
- [x] Temas namespaced DayNight/Light/Dark/Alert/Progress.
- [x] Atributos legacy `material_dialog_*` y sus rutas de compatibilidad eliminados para 2.0.0.
- [x] Reparación de APIs de los `ComponentBase` restauradas.
- [x] Versión `2.0.0` y publicación release con sources/javadoc.

### 4.2 Settings + unificación visual — commit `bff00a1`

- [x] Nuevo `m_settings_dialog.xml`: badge circular, título, mensaje y barra de acciones compartida.
- [x] `SettingsComponentBase` migrado a `ComponentBase<SettingsComponentBase>`.
- [x] `SettingsAlertDialog` usa ViewBinding, aplica tema/fuentes y animación de entrada.
- [x] Icono por defecto: escudo con llave; título centrado.
- [x] Acción positiva: abre ajustes de la app e invoca listener personalizado.
- [x] `core/DialogThemeUtils.kt` como resolver central de acento.
- [x] Acento oficial aplicado en About, Centered, Input, Progress, ProgressVector, SignIn, VerificationCode y Events.
- [x] Corregido bug de `AboutComponentBase`: neutral/negative reportaban `BUTTON_POSITIVE`.
- [x] `Theme.MaterialDialog.Title.Header` aplicado a títulos en cabeceras con icono.
- [x] Limpieza XML: orientaciones redundantes, padding duplicado, estilo de botón negativo en progreso.
- [x] Strings `label_text_open_settings` y traducción al español; demo actualizada.
- [x] `MIGRATION_GUIDE.md` actualizado con Settings y comportamiento de acento/fuentes.
- [x] Builds debug/release y lint sin errores.

### 4.3 Lote A — Base compartida (completado)

- [x] Consolidada una única barra de acciones (`m_alert_dialog_actions.xml`); eliminado `m_alert_dialog_actions_v2.xml`.
- [x] Input y SignIn ahora usan la barra compartida; el botón neutral queda `gone` cuando no se configura.
- [x] Corregida la inversión de estilos: negativo usa `buttonBarNegativeButtonStyle` y neutral `buttonBarNeutralButtonStyle`.
- [x] Altura táctil mínima de 48 dp en los botones de acción y `contentDescription` conservados.
- [x] Tokens M3 de espaciado y tipografía añadidos (`dialog_spacing_*`, `dialog_padding_*`, `Theme.MaterialDialog.Text.*`).
- [x] Estilo compartido `Widget.MaterialDialog.ScrollContent` para contenido desplazable.
- [x] Helper `BaseDialog.applyResponsiveMaxWidth()` con ancho máximo de 560 dp y márgenes laterales.
- [x] Settings usa el patrón piloto: scroll de contenido, ancho máximo responsive y barra de acciones fija.
- [x] Icono decorativo de Settings marcado como no accesible para TalkBack.
- [x] `:AlertDialog:lintDebug` (0 errores), `:AlertDialog:assembleRelease` y `:app:assembleDebug` correctos.

### 4.4 Lote B — Alertas (completado)

- [x] `applyDialogResponsiveWidth()` extraído a `core/DialogWindowUtils.kt` para reutilizarlo sin heredar de `BaseDialog`.
- [x] Ancho máximo responsive aplicado a About, Centered y Events.
- [x] About: tipografía compartida (`Theme.MaterialDialog.Text.*`), espaciados tokenizados, iconos decorativos fuera de TalkBack.
- [x] About: detalles con `Widget.MaterialDialog.ScrollContent` y cuerpo M3.
- [x] Centered: espaciados M3, icono decorativo accesible y `adjustViewBounds` en imagen/Lottie.
- [x] Events: espaciados tokenizados y scroll de detalles con el estilo compartido.
- [x] Altura de imagen grande reducida a 100 dp en landscape mediante `values-land/dimens.xml`.
- [x] `:AlertDialog:compileDebugKotlin` y `:AlertDialog:lintDebug` correctos (0 errores).

### 4.5 Lote C — Formularios (completado)

- [x] Input, SignIn y VerificationCode usan ancho máximo responsive y `SOFT_INPUT_ADJUST_RESIZE`.
- [x] Formularios desplazables con acciones fijas para teclado, mensajes de error y fuente ampliada.
- [x] Radio de los campos unificado mediante `dialog_field_corner_radius`.
- [x] OTP adaptable: 40 dp en compacto, 52 dp en `sw600dp`, padding propio y desplazamiento horizontal para códigos largos.
- [x] Variante `sw600dp` alineada con scroll, tokens M3, accesibilidad y botones de 48 dp; conserva campos auxiliares en fila.
- [x] Iconos decorativos excluidos de TalkBack; OTP etiquetado para lector de pantalla.
- [x] `:AlertDialog:compileDebugKotlin`, `:AlertDialog:lintDebug` y `:app:assembleDebug` correctos.

### 4.6 Lote D — Progreso y animación (completado)

- [x] Ancho máximo responsive aplicado a Progress, ProgressVector, Vector y Lottie.
- [x] Progreso: jerarquía y espaciados M3, iconos decorativos excluidos de TalkBack y botón cancelar con objetivo táctil de 48 dp.
- [x] Vector compacto: superficie y espaciados refinados; la animación no duplica el mensaje para TalkBack.
- [x] Lottie: altura máxima de 280 dp, reducida a 160 dp en landscape; animación decorativa fuera de TalkBack.
- [x] `:AlertDialog:lintDebug`, `:AlertDialog:assembleRelease` y `:app:assembleDebug` correctos.

---

## 5. Objetivos pendientes

### 5.1 Imprescindibles

1. **Accesibilidad** — 🟡 Parcial
   - [x] Barra de acciones con altura táctil mínima de 48 dp y `contentDescription`.
   - [ ] Revisar `contentDescription`, labels de botones, contraste y tamaños táctiles en cada diálogo.
   - [ ] Verificar TalkBack en todos los diálogos y estados de error.
2. **Barra de acciones compartida** — ✅ Completado en Lote A
   - [x] Consolidar `m_alert_dialog_actions.xml` y `m_alert_dialog_actions_v2.xml` en una sola barra con botón neutral opcional (`gone` por defecto).
   - [x] Corregir la inversión de estilos: negativo usa `buttonBarNegativeButtonStyle` y neutral `buttonBarNeutralButtonStyle`.
3. **Contraste y modo oscuro**
   - Auditar colores hardcodeados y recursos `values-night` en todos los layouts.
   - Garantizar legibilidad de títulos, mensajes, errores e iconos.
4. **Cobertura del acento oficial**
   - Confirmar que todos los elementos interactivos (botones, outlines, progreso, OTP, iconos) respetan `materialDialogPrimaryColor`.
5. **Documentación**
   - Ampliar `README.md` con instalación, temas, atributos y ejemplos de los diálogos.
   - Documentar Settings y el sistema de fuentes en la guía de migración.
6. **Pruebas y validación**
   - Pruebas unitarias mínimas para `ValidatorUtils` y resolución de tema/fuentes cuando sea viable.
   - Smoke test manual del demo en claro/oscuro, teléfono/tablet y rotación.
7. **Publicación**
   - Confirmar `jitpack.yml`, group/artifact/version y que el AAR release se genere sin errores.

### 5.2 Mejora visual con Material 3 (manteniendo la identidad)

**Principio rector:** aplicar las reglas de Material 3 (color, tipografía, espaciado, forma, estados y movimiento) **sin convertir todos los diálogos en el mismo componente**. Cada diálogo conserva su layout, iconografía, composición, animaciones y familia tipográfica; lo que se unifica es el lenguaje visual y la calidad de acabado.

#### Tokens visuales compartidos

| Área | Regla Material 3 | Aplicación en la librería |
|---|---|---|
| Color | Roles `colorSurface`, `colorOnSurface`, `colorOnSurfaceVariant`, `colorPrimary`, `colorError`, `colorOutline` | Sustituir colores hardcodeados; mantener `materialDialogPrimaryColor` como acento oficial |
| Tipografía | Escala `TitleLarge`/`TitleMedium`, `BodyMedium`, `LabelLarge` | Conservar Montserrat y Helvetica; ajustar tamaño, peso e interlineado, no la familia |
| Espaciado | Márgenes base de 24 dp y ritmo de 8 dp | Crear tokens `dialog_padding_horizontal`, `dialog_spacing_*`; eliminar valores mágicos |
| Forma | Esquinas M3 para superficies y campos | Radio de diálogo desde el tema; badge circular; campos y botones con radios coherentes |
| Iconografía | Tamaños 24/32/48/80 dp según jerarquía | Mantener iconos por diálogo; tintar solo monocromos y respetar `contentDescription` |
| Botones | Énfasis primario, secundario y de texto; altura mínima 48 dp | Corregir estilos negativo/neutral; evitar botones idénticos en todos los diálogos |
| Elevación | Superficie Material, sin sombras anidadas | Usar la superficie nativa del diálogo; evitar `CardView` innecesarios dentro de otro diálogo |
| Estados | Ripple, foco, error, deshabilitado, helper text | Revisar `TextInputLayout`, botones y OTP en todos los estados |
| Movimiento | Transiciones breves (180–220 ms) y consistentes | Unificar entrada/salida; respetar “reducir movimiento” |
| Accesibilidad | Contraste ≥ 4.5:1, táctil ≥ 48 dp, soporte TalkBack | Validar claro/oscuro, tamaño de fuente 200 % y lectores de pantalla |

#### Identidad y mejora por diálogo

| Diálogo | Identidad que se conserva | Mejora visual Material 3 propuesta |
|---|---|---|
| `SettingsAlertDialog` | Badge circular, título centrado, tono de permisos | Refinar jerarquía título/mensaje, espaciado 24 dp, radio M3 y contraste del badge |
| `AboutAlertDialog` | Cabecera con icono de app y datos de versión | Mejorar jerarquía app/versión/legalese, alinear icono y textos, unificar detalles con `BodyMedium` |
| `MaterialAlertDialogCentered` | Composición centrada con icono o animación grande | Limitar altura de la imagen, ajustar escala tipográfica y espaciado sin perder el centrado |
| `MaterialAlertDialogEvents` | Alerta genérica con icono superior | Alinear título/mensaje con la escala M3, reducir altura fija superior y ordenar acciones |
| `MaterialAlertDialogInput` | Cabecera con icono y formulario de entrada | Campos M3 coherentes (relleno/outline), helper/error, foco visible y botones correctos |
| `MaterialAlertDialogSignIn` | Formulario de acceso con icono de seguridad | Jerarquía de campos, helpers, estados de error y separación antes de acciones |
| `MaterialAlertDialogVerificationCode` | OTP con cajas y formulario auxiliar | Cajas OTP con forma/estado M3, foco/error claros y tamaño adaptable |
| `ProgressAlertDialog` | Progreso circular/lineal con mensaje | Mensaje y porcentaje con jerarquía M3; botón cancelar alineado y con altura táctil |
| `ProgressVectorAlertDialog` | Icono animado + mensaje de progreso | Proporciones del icono, espaciado y contraste del mensaje |
| `MaterialAlertDialogVector` | Tarjeta compacta de carga | Superficie tonal, mensaje centrado y tamaño de icono coherente |
| `IOSAlertDialog` | Estilo iOS: Helvetica, tarjeta, divisores, botones apilables | Mantener la estética; mejorar contraste, ancho máximo y altura táctil sin materializarlo |
| `IOSProgressDialog` | Tarjeta iOS compacta | Ajustar contraste, ancho máximo y legibilidad manteniendo Helvetica |
| `LottieAlertDialog` | Animación como protagonista | Limitar altura en landscape, fondo/tono coherente y fallback sin animación |
| `MaterialChromaDialog` | Selector de color compacto | Integrar paleta y tipografía M3 sin alterar la interacción del selector |

### 5.3 Mejoras responsive en todos los diálogos

**Objetivo:** que ningún diálogo se corte, desborde ni oculte acciones en pantallas pequeñas, tablets, landscape, teclado abierto o fuente ampliada.

#### Reglas transversales

1. **Breakpoints**
   - Compacto: `< 600 dp`.
   - Medio: `sw600dp` (tablet).
   - Expandido: `w840dp` si se requiere.
   - Extender `values-sw600dp/dimens.xml` con tokens de padding, ancho máximo, iconos y OTP.
2. **Ancho de diálogo**
   - Ancho máximo recomendado: 560 dp en pantallas grandes.
   - Evitar anchos fijos; usar `match_parent` con márgenes y límites por tema/contenedor.
   - `MaterialChromaDialog` tiene 310 × 210 dp fijos: adaptar al ancho disponible con scroll.
3. **Altura y scroll**
   - Todo contenido variable debe poder desplazarse; las acciones deben quedar siempre visibles.
   - Envolver formularios, ajustes y mensajes largos en `NestedScrollView`.
   - No depender solo del scroll de “detalles” como en About/Events.
4. **Teclado**
   - Verificar `adjustResize`/insets y que el campo enfocado quede visible.
   - Evitar que la barra de acciones quede tapada por el teclado.
   - Probar Input, SignIn, VerificationCode y Settings en landscape.
5. **Botones**
   - Ancho mínimo táctil 48 dp.
   - Si las etiquetas no caben, apilar botones verticalmente en lugar de truncarlas.
   - Probar textos largos en español/alemán/francés y fuente al 200 %.
6. **Imágenes y animaciones**
   - Limitar altura de iconos/imágenes/Lottie en compacto y landscape.
   - Usar `scaleType` adecuado y evitar desbordes por imágenes de 150 dp.
7. **OTP**
   - Tamaño de caja adaptable: 40 dp compacto, 52 dp tablet; validar cantidad de dígitos y ancho.
8. **Bordes y sistema**
   - Manejar insets/edge-to-edge (target SDK 36) para que el diálogo no quede bajo barras del sistema.
9. **Rotación**
   - Probar rotación en todos los diálogos; documentar cuáles se recrean y cuáles deben restaurarse.
10. **Escalado de fuente**
    - Validar 1.0, 1.3 y 2.0; evitar alturas fijas de texto y truncados.

#### Riesgos y acciones por diálogo

| Diálogo | Riesgo responsive actual | Acción propuesta |
|---|---|---|
| `SettingsAlertDialog` | Sin scroll; mensaje largo + fuente grande puede empujar acciones | Envolver contenido en scroll; mantener acciones fijas; validar 24 dp |
| `AboutAlertDialog` | Solo detalles tiene scroll; cabecera con icono de 80 dp | Permitir scroll del bloque completo; icono adaptable en tablet |
| `MaterialAlertDialogCentered` | Imagen/animación de hasta 150 dp en landscape | Limitar altura y permitir scroll del contenido |
| `MaterialAlertDialogEvents` | Contenedor superior de 100 dp fijo; solo detalles scrollea | Contenedor `wrap_content`; scroll general en mensajes largos |
| `MaterialAlertDialogInput` | Sin scroll; teclado puede tapar campos/acciones | Scroll + ajuste por teclado; ancho de campo flexible |
| `MaterialAlertDialogSignIn` | Sin scroll; helpers/errores aumentan altura | Scroll + insets; botones apilables |
| `MaterialAlertDialogVerificationCode` | OTP de 40 dp fijo; muchas cajas en pantallas estrechas | Tamaño adaptable y variante `sw600dp` ya existente |
| `ProgressAlertDialog` | Mensaje/porcentaje y botón en poco alto | Scroll si es necesario; mensaje multilínea |
| `ProgressVectorAlertDialog` | Icono 50 dp + mensaje ancho | Ancho máximo de mensaje y ajuste en landscape |
| `MaterialAlertDialogVector` | Tarjeta compacta con icono de 80 dp | Validar fuente 200 % y pantallas pequeñas |
| `IOSAlertDialog` | Tarjeta `wrap_content`; mensajes largos y botones horizontales | Ancho máximo, scroll y apilado vertical de botones |
| `IOSProgressDialog` | Tarjeta `wrap_content` con mensaje | Ancho máximo y scroll para mensajes largos |
| `LottieAlertDialog` | Animación a `match_parent` sin límite de altura | Altura máxima proporcional y validación en landscape |
| `MaterialChromaDialog` | 310 × 210 dp fijos y vista de color 180 × 250 dp | Adaptar ancho, scroll y variante landscape ya existente |

### 5.4 Recomendadas

0. **Corrección visual de About y Events** — Completado
   - About sigue la jerarquía de `AboutDialog` de Flutter: icono de aplicación centrado, nombre, versión, legalese, detalles desplazables y acciones fijas.
   - Events tiene un contenedor de contenido desplazable independiente de la barra de acciones, por lo que las acciones apiladas permanecen visibles.
   - La acción ReadMore/ReadLess de los detalles actualiza la altura del contenedor y solicita relayout para conservar las acciones visibles.
0.1 **AboutDialog inspirado en Flutter** — Completado
   - About adopta una cabecera compacta con icono, nombre y versión; legalese; contenido informativo desplazable y acciones al pie.
   - Conserva la API y los datos actuales sin dependencias nuevas.
0.2 **Base de Builders v2** — Pendiente, alta prioridad
   - Sustituir `AlertBuilder` por un `DialogBuilder` tipado como única fuente de configuración común previa a `create()`.
   - Centralizar en `DialogConfiguration` icono, tint, título, mensaje, botones, cancelabilidad, gravedad y fuente inicial/personalizada; los builders concretos conservan únicamente propiedades específicas.
   - Migrar por familias los campos repetidos y eliminar sus copias locales una vez que consuman la configuración común.
   - Avance: `DialogBuilder` y `DialogConfiguration` creados; Settings, About, Centered y Events ya migrados y confirmados.
   - Eliminar builders, atributos XML y APIs legacy sin adaptadores de compatibilidad. Documentar la migración desde v1.x.
0.3 **Enlaces y error de servidor seguro** — Pendiente
   - Permitir enlaces HTTPS en legalese/detalles de About y acciones explícitas que los abran mediante `ACTION_VIEW`.
   - Añadir `ServerErrorAlertDialog` para respuestas de servidor: convertir HTML a texto seguro, preservar únicamente enlaces HTTPS y ofrecer acciones de reintento/cierre.
   - Exponer una integración genérica `ServerErrorPayload(statusCode, message, body)` que no dependa de Retrofit, OkHttp, Volley ni otro cliente HTTP.
   - No usar `WebView`, JavaScript ni renderizar HTML remoto sin sanitizar.
1. **Migración de componentes a la base compartida** — Completado
   - Los `dist/*ComponentBase` heredan de `ComponentBase`, conservando builders, callbacks y comportamiento particular.
   - El ciclo de vida, `mDialog`, `isShowing`, resolución de tema y tipografía quedan centralizados; los bindings y la composición visual siguen siendo locales.
2. **Cambio de fuente en tiempo de ejecución** — Completado
   - Cada diálogo expone `setFontStyle(FontStyle)`, `setCustomFont(@FontRes Int)` y `clearFontStyleOverride()` mediante la base compartida.
   - El cambio actualiza de inmediato los `TextView` de la vista activa, conserva el override para el binding y restaura la fuente de tema ante un recurso inválido o al limpiar el override.
   - iOS conserva Helvetica hasta que el consumidor establezca explícitamente una sustitución.
   - La API está documentada y cubierta por pruebas instrumentadas compilables.
3. **Animaciones**
   - Unificar duración/easing de entrada y salida.
   - Respetar configuraciones de accesibilidad (reducir movimiento cuando aplique).
4. **Robustez**
   - Evitar dobles aperturas y diálogos huérfanos por cambios de ciclo de vida.
   - Revisar uso de contexto/Activity y referencias estáticas.
5. **Tablets**
   - Extender variantes `sw600dp` donde aporte valor real, no por duplicar layouts.

### 5.5 Opcionales

- Migrar por completo los layouts a ViewBinding (ya se usa en `dist/`).
- Deprecar formalmente los atributos legacy en una futura v3.
- Añadir un builder común para `DialogFragment` con tema y configuración compartida.
- Exponer más recursos en `public.xml` solo si forman parte de la API pública real.

---

## 6. Plan de implementación por fases

### Fase 1 — Auditoría ✅
- Arquitectura, inventario, duplicaciones, riesgos y estado de build documentados.

### Fase 2 — Arquitectura ✅
- `BaseDialog`/`ComponentBase`, `AlertBuilder`, `DialogThemeUtils` y barra de acciones compartida.
- Settings como piloto de layout nativo v2.

### Fase 3 — Propuesta de mejoras ✅
- Lista priorizada de la sección 5.

### Fase 4 — Implementación incremental

Cada lote debe: editar → compilar → lint → commit. Los lotes visuales incluyen siempre su revisión responsive (compacto/tablet, portrait/landscape, teclado y fuente 200 %).

- [x] **Lote A — Base compartida:** consolidar barras de acciones, corregir estilos invertidos, crear tokens M3 de color/espaciado/tipografía y sentar el patrón de scroll + ancho máximo.
  - Completado: barra única, estilos corregidos, tokens de espaciado/tipografía, scroll compartido, ancho máximo responsive y piloto en Settings.
- [x] **Lote B — Alertas:** About, Centered y Events con acabado Material 3 y scroll general.
  - Completado: max-width responsive, tokens M3, tipografía About, scroll de detalles y altura landscape.
- [x] **Lote C — Formularios:** Input, SignIn y VerificationCode con campos M3, teclado, insets y OTP adaptable.
  - Completado: scroll con acciones fijas, resize ante teclado, radio de campos tokenizado, OTP adaptable y variante tablet alineada. El OTP se alinea al inicio y queda desplazable horizontalmente cuando sus casillas superan el ancho disponible.
- [x] **Lote C.5 — Base compartida y fuentes dinámicas:** componentes `dist/` migrados a `ComponentBase` y cambio de fuente habilitado sobre diálogos visibles.
  - Completado: ciclo de vida y tipografía centralizados, contrato público de fuentes dinámicas, pruebas instrumentadas compilables y documentación.
- [x] **Lote D — Progreso y animación:** Progress, ProgressVector, Vector y Lottie con jerarquía y alturas adaptables.
  - Completado: ancho responsive, espaciados M3, objetivos táctiles, semántica TalkBack y altura Lottie adaptable.
- [x] **Lote E — iOS:** IOSAlertDialog e IOSProgressDialog con contraste, ancho máximo y botones apilables sin perder Helvetica.
  - Completado: ancho responsive, tarjetas con superficie coherente, mensajes centrados, acciones con objetivo táctil de 48 dp y animación decorativa fuera de TalkBack.
- [x] **Lote F — Chroma y tablet:** adaptar Chroma, extender `sw600dp`, límites de ancho y validación en landscape.
  - Completado: ancho disponible con márgenes en portrait/landscape y espaciados tokenizados en Chroma.
- [x] **Lote G — API base v2 y ruptura legacy:** crear `DialogBuilder` tipado, migrar builders concretos y retirar APIs/atributos de v1.x.
  - Configuración global única antes de `create()` y aplicación consistente al diálogo creado.
  - Sin adaptadores de compatibilidad; guía de migración para consumidores v1.x actualizada.
  - Avance: atributos legacy eliminados, `AlertBuilder` retirado e infraestructura tipada centralizada en `DialogBuilder`. Migrados Settings (`0503511`), About (`ecf20cc`), Centered (`9ded888`), Events (`65411ee`), Input (`b5d10e8`), SignIn (`9383d95`), VerificationCode (`239321a`), Progress (`3a22f0b`), ProgressVector (`89fd795`), Vector (`ffb95b1`), Lottie (`ef05139`), IOS (`857d7b0`) y ProgressIOS (`3406009`).
- [ ] **Lote H — Documentación y pruebas:** README, guía de migración, changelog, tests y matriz de smoke test visual/responsive.

> Antes de iniciar cada lote visual se presenta el alcance y se espera aprobación.

### Fase 5 — Validación y cierre

- [x] `:AlertDialog:lintDebug` sin errores nuevos.
- [x] `:AlertDialog:assembleRelease` correcto.
- [x] `:app:assembleDebug` correcto.
- [ ] Demo verificado en claro/oscuro, teléfono/tablet y portrait/landscape.
- [ ] Matriz responsive validada con teclado abierto y fuente al 200 %.
- [ ] Auditoría visual Material 3 completada sin perder la identidad de cada diálogo.
- [ ] README y `MIGRATION_GUIDE.md` actualizados.
- [ ] Revisión final de API pública y compatibilidad JitPack.
- [ ] **Eliminar `PLAN_V2.md`.**

---

## 7. Criterios para eliminar este documento

Este archivo se elimina cuando se cumpla todo lo siguiente:

1. Los 7 lotes de implementación están completos.
2. No hay errores de lint ni de compilación.
3. El demo funciona en tema claro/oscuro, teléfono y tablet.
4. La revisión visual Material 3 está aplicada sin perder la identidad de cada diálogo.
5. La matriz responsive está validada: compacto/tablet, portrait/landscape, teclado abierto y fuente al 200 %.
6. La documentación pública está actualizada.
7. La API pública v2 está revisada y las capas legacy de v1.x fueron eliminadas.
8. El AAR release se genera correctamente para JitPack.

---

## 8. Riesgos y compatibilidad

| Riesgo | Mitigación |
|---|---|
| Romper API pública v1.x | Mantener builders, clases y atributos legacy; documentar cualquier cambio |
| Duplicación excesiva en `dist/` | Extraer solo helpers con reutilización real; evitar sobreingeniería |
| Pérdida de identidad visual | Un diálogo por lote; conservar layouts, fuentes y animaciones propias |
| Colisiones de temas | Mantener el sufijo `.DayNight`, `.Light`, `.Dark`, `.Alert`, `.Progress` |
| Mal rendimiento en Android 6+ | Probar con `minSdk 23`; evitar APIs no compatibles |
| Memory leaks | Contexto seguro, sin referencias estáticas a Activities, limpiar listeners |
| JitPack roto | Verificar `jitpack.yml`, versión y tarea `assembleRelease` antes de publicar |
| Lint silenciado | `abortOnError false` sigue activo; evaluar activarlo al cerrar la v2 |

---

## 9. Registro de cambios

| Fecha | Commit | Cambio |
|---|---|---|
| 2026-11-21 | `7b694f8` | Núcleo v2: utilidades, atributos, temas y APIs de componentes |
| 2026-11-21 | `bff00a1` | Settings nativo v2, unificación de acentos y limpieza de layouts |
| 2026-11-21 | — | Creación de este plan de trabajo |
| 2026-11-21 | — | Ampliación con la guía visual Material 3 y la matriz responsive por diálogo |
| 2026-11-21 | — | Lote A completado: barra de acciones única, tokens M3, scroll y ancho máximo responsive |
| 2026-11-21 | — | Lote B completado: About, Centered y Events con M3, max-width y ajustes landscape |
| 2026-11-21 | — | Lote C completado: formularios M3, teclado, OTP adaptable y layout tablet responsive |
| 2026-11-21 | — | Añadido Lote C.5: migración a base compartida y cambio de fuente en diálogos visibles |
| 2026-11-21 | — | Lote C.5 completado: ComponentBase unificado, fuentes dinámicas, pruebas y documentación |
| 2026-11-21 | — | Lote D completado: progreso y Lottie con M3, ancho responsive y altura landscape |
| 2026-11-21 | — | Corregidos About y Events: jerarquía responsive, acciones fijas y cierre compatible |
| 2026-11-21 | — | Lote E completado: diálogos iOS responsive, contraste y objetivos táctiles |
