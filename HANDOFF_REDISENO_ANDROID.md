# Traspaso: rediseño de Regi Bazar Android

**Proyecto:** C:\Users\eduardo.rdz\AndroidStudioProjects\regibazarapp  
**Fecha:** 7 de diciembre de 2026  
**Estado:** cambios locales sin commit; la compilación debug se instaló en un Pixel 9 Pro XL.

## Objetivo del rediseño

Hacer la app de entregas de Regi Bazar más útil y sencilla para operar desde el teléfono, sin quitar las tareas que ya resuelve. El trabajo debe avanzar pantalla por pantalla y conservar la funcionalidad existente.

## Dirección visual acordada

Esta dirección sí fue aprobada por Eduardo:

- **Base:** Material Design 3.
- **Personalidad:** Cute Tactile 3D + Soft Neumorphism.
- **Acabado:** botones con apariencia burbuja, relieve suave y composiciones Bento sólo cuando ayuden a organizar información o acciones.
- **Paleta exacta:**

| Token | Color |
|---|---|
| --baby-pink | #ff99c8ff |
| --lemon-chiffon | #fcf6bdff |
| --frosted-mint | #d0f4deff |
| --icy-blue | #a9def9ff |
| --mauve | #e4c1f9ff |

- Las microanimaciones táctiles del prototipo fueron aprobadas: mantenerlas cortas, claras y respetar la preferencia de movimiento reducido.
- Diseñar primero para móvil real, especialmente 320–430 px; respetar zonas seguras, teclado y orientación vertical.
- La identidad debe sentirse tierna, juguetona y girly, pero seguir siendo legible y rápida en operación. Evitar saturar con adornos, tarjetas o badges.

La fuente de verdad del sistema visual existente es [DESIGN.md](DESIGN.md). El producto y sus prioridades están descritos en [PRODUCT.md](PRODUCT.md).

## Login: requisitos y estado

### Requisitos aprobados

- El acceso es únicamente para el administrador; no debe ofrecer selector entre admin y conductor.
- El login contiene sólo logotipo, correo, contraseña y botón **Entrar**.
- No agregar badges, enlaces, biometría, tarjetas de información ni controles secundarios.
- El logotipo debe tener fondo transparente para integrarse con la pantalla, sin parecer un letrero pegado.

### Estado actual: diseño rechazado

Se cambió el login y se instaló para revisarlo en el teléfono. Eduardo indicó después de verlo en el Pixel: **“Está horrible el login, no me gustó ya en el Pixel.”** Por tanto, **la composición visual implementada no está aprobada y debe rediseñarse**. No defenderla ni tratarla como diseño final.

La última captura disponible está en %TEMP%\regibazar-pixel-login-preview.png. Úsala como referencia del resultado que Eduardo rechazó. El problema reportado es el diseño general al verlo en el dispositivo; conserva los cuatro elementos permitidos y la dirección visual aprobada, pero replantea jerarquía, composición, proporciones y comportamiento del formulario. Antes de volver a cambiar la pantalla Android, presenta un mockup interactivo en marco de teléfono y obtén aprobación visual.

### Implementación ya hecha en login/autenticación

- LoginScreen.kt se reemplazó por una sola pantalla de correo, contraseña, logotipo y Entrar.
- LoginViewModel.kt quedó con un flujo único de acceso usando NetworkModule.adminApi.login; la navegación exitosa lleva a la lista de rutas.
- Se removieron la selección de rol, el flujo de acceso de conductor y las credenciales/funciones biométricas. Se limpian credenciales biométricas heredadas; se conserva el correo guardado, no la contraseña.
- El resultado visual del login está rechazado; los cambios de autenticación son cambios de código y deben revisarse con cuidado antes de revertirlos.

## Trabajo realizado en la app

- Se añadieron tokens y componentes del tema 2026 en ui/theme/RegiBazar2026.kt, Color.kt y Theme.kt; el tema se aplicó a distintas pantallas existentes.
- Se actualizó la identidad del launcher, splash y nombre visible de la aplicación.
- Se integraron recursos de logotipo e icono:
  - mockups/assets/regibazar-logo-lockup-transparent.png
  - mockups/assets/regibazar-app-icon.png
  - copias de app en app/src/main/res/drawable-nodpi/
- Se creó el prototipo mockups/login-admin-prototype.html.
- En Armar ruta se añadieron filtros de edad 0–15 días, 16–30 días y más de 30 días, fechas legibles por pedido y avisos para fechas ausentes o futuras. “Agregar ubicadas” toma en cuenta el periodo y la búsqueda actuales y conserva selecciones anteriores. La lógica está en RouteBuilderPresentation.kt y la interfaz/estado en los archivos del paquete ui/screens/routebuilder/.

El árbol de Git ya tenía cambios locales en pantallas, tema, servicios y recursos cuando se preparó este documento. **No descartar, limpiar ni sobrescribir cambios existentes sin revisarlos.** No se hizo commit ni push de este trabajo.

## Verificación hecha

- Se ejecutó .\gradlew.bat :app:assembleDebug con JDK 21 y la instalación terminó con éxito.
- APK instalado: app/build/outputs/apk/debug/app-debug.apk.
- Paquete: com.example.regibazarapp.
- Dispositivo de revisión: Pixel 9 Pro XL.
- JDK utilizado: C:\Users\eduardo.rdz\.jdks\jbr-21.0.11. El JBR 25 de Android Studio provocó un error de compatibilidad con Kotlin 2.0.21 durante esa compilación.
- No se ejecutaron pruebas automatizadas.

## Siguiente paso para quien continúe

1. Lee este documento, DESIGN.md, PRODUCT.md y revisa el estado de Git antes de editar.
2. Revisa el login instalado/captura para entender el rechazo. Diseña una nueva composición del login como mockup interactivo en marco móvil; limita el contenido a logotipo, correo, contraseña y Entrar.
3. Mantén la paleta, estilo y microanimaciones aprobadas. No des por aprobado el nuevo mockup hasta que Eduardo lo vea.
4. Tras aprobación, implementa el login y vuelve a revisarlo en el Pixel, porque la vista instalada reveló problemas que no fueron obvios en la previsualización.
5. Continúa la revisión de las demás pantallas sin perder tareas existentes ni descartar cambios locales.
