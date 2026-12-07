# Sistema visual Regi Bazar 2026

## Dirección visual aprobada — 7 de diciembre de 2026

Esta dirección visual fue aprobada para el rediseño de Regi Bazar y prevalece sobre las decisiones
de color o estilo anteriores que sigan apareciendo en este documento.

- Fundamentos de composición y componentes: Material Design 3.
- Personalidad: Cute Tactile 3D + Soft Neumorphism, con botones de acabado burbuja, relieves suaves
  y tarjetas bento sólo donde ayuden a encontrar acciones o información.
- Paleta aprobada: --baby-pink #ff99c8ff, --lemon-chiffon #fcf6bdff, --frosted-mint #d0f4deff,
  --icy-blue #a9def9ff y --mauve #e4c1f9ff.
- Las microanimaciones táctiles del prototipo están aprobadas. Mantenerlas breves, claras y
  respetar prefers-reduced-motion.
- Los mockups interactivos se presentan dentro de un marco de teléfono, priorizando anchos de
  320–430 px. El marco y la muesca son sólo presentación del mockup; no forman parte de la app.
- El acceso contiene solamente logotipo, correo, contraseña y botón «Entrar». Es un acceso de
  administrador, sin selector de rol ni elementos auxiliares.
- El lockup transparente `mockups/assets/regibazar-logo-lockup-transparent.png` integra el icono de
  casa + ruta y el wordmark Regi Bazar; está integrado en el mockup y en el recurso de login Android.
- El símbolo independiente `mockups/assets/regibazar-app-icon.png` alimenta los iconos launcher.

## Estado de migración

Esta guía es la fuente de verdad para el rediseño 2026. La paleta y sus tokens están implementados
en `ui/theme/RegiBazar2026.kt` y ya se usan en Login, Rutas, Armar ruta, Administración de ruta,
Reparto, Reordenamiento, Chat, Inventario y Resumen. Cada pantalla sigue en revisión para retirar
acentos heredados y mejorar su jerarquía sin cambiar las tareas que ya resuelve.

## Escena de uso

Eduardo consulta y administra rutas desde el teléfono, en interiores y bajo luz exterior, con
atención dividida y una mano ocupada. Por eso la interfaz es clara primero, usa contraste alto,
objetivos táctiles grandes y deja la acción siguiente a la vista. El tema oscuro conserva la misma
jerarquía para trabajo nocturno, pero el tema claro es la referencia principal.

## Personalidad

Tierna, juguetona, clara y fácil de usar con una mano. Material Design 3 da estructura y
accesibilidad; Cute Tactile 3D y Soft Neumorphism aportan superficies suaves, relieve y botones
tipo burbuja. Las composiciones bento se usan con moderación para agrupar tareas, nunca para
recargar las pantallas.

## Paleta

| Token | Valor | Uso principal |
|---|---:|---|
| --baby-pink | #ff99c8ff | Acentos cálidos y detalles de marca |
| --lemon-chiffon | #fcf6bdff | Fondos cálidos y avisos suaves |
| --frosted-mint | #d0f4deff | Acción principal y estados positivos |
| --icy-blue | #a9def9ff | Navegación, selección e información |
| --mauve | #e4c1f9ff | Superficies secundarias y acentos |

La paleta define la identidad visual de la app. Mantener texto en tinta oscura para facilitar la
lectura y comprobar contraste en cada combinación. No sustituir estos tonos por colores
corporativos saturados.

## Tipografía

Se usa Poppins, ya empaquetada en la aplicación, para evitar descargas de fuentes en tiempo de
ejecución. Títulos: 19–26 sp, peso 700–800. Texto operativo: 12–14 sp. Datos monetarios: 21 sp,
peso 800. La jerarquía se consigue con tamaño y peso, no con efectos.

## Espaciado y forma

- Escala base: 4, 8, 10, 12, 14, 16, 20 y 24 dp.
- Margen horizontal en móvil: 16–20 dp; objetivo táctil mínimo: 48 dp.
- Tarjetas: radio base de 24 dp; formulario de acceso: 30 dp.
- Controles: radio base de 20 dp; campos táctiles: borde exterior de 23 dp y campo interior de 17 dp.
- Etiquetas compactas: radio de 14 dp.
- Relieve: 4 dp en superficies, 6 dp en la acción principal, 2 dp al presionar y desplazamiento máximo de 4 dp.
## Componentes base

### Encabezado

Título corto a la izquierda. Acciones frecuentes a la derecha en superficies de 48 dp. Las
notificaciones muestran un punto rojo y concentran alertas C.A.M.I., conectividad e información
secundaria para no saturar la lista.

### Control segmentado

Dos opciones sobre una superficie suave de la paleta aprobada, con indicador deslizante y transición
breve de 220 ms.
El texto seleccionado usa color primario de tinta, no solamente el color de acento.

### Banner operativo

Resume el volumen real de la pestaña actual. Icy-blue comunica trabajo pendiente y frosted-mint,
trabajo completado.
Debe mostrar datos reales, nunca mensajes genéricos desconectados del estado.

### Login

El acceso es sólo para administración. La pantalla muestra únicamente el logotipo, el campo de
correo, el campo de contraseña y el botón «Entrar». No lleva selector de rol, badges, enlaces,
biometría ni tarjetas informativas. Los campos conservan etiquetas y objetivos táctiles amplios,
con superficies pastel y relieve suave para que se entiendan y se sientan interactivos.

El mockup utiliza el lockup transparente `mockups/assets/regibazar-logo-lockup-transparent.png`.
El símbolo independiente `mockups/assets/regibazar-app-icon.png` es la base del icono de la app.

### Tarjeta de ruta

Orden fijo: número y estado, fecha y conteos, cobro esperado, etiquetas operativas y acceso al modo
reparto. Tocar la tarjeta abre administración. Las etiquetas disponibles son transferencias,
tandas y ubicación faltante. No se muestra el token técnico al usuario.

### Administración de ruta

Conserva el encabezado corto de la lista y entra desde la derecha en 240 ms para comunicar
continuidad espacial. El orden es: resumen de estado, acciones principales, acceso al modo reparto
y paradas. El resumen usa los mismos estados y color monetario que las tarjetas de la lista.

Cada parada muestra posición, clienta, dirección y condición de cobro. Navegar es la acción
principal; llamada, reordenamiento y retiro permanecen disponibles como acciones compactas. Los
controles destructivos siempre solicitan confirmación. Cuando falla la red, se muestra la última
versión guardada desde la lista y se identifica claramente como información offline.

### Armar, editar y previsualizar ruta

`RouteBuilderScreen` cubre tres estados del mismo flujo: nueva ruta, edición de ruta existente y
preview. Debe sentirse como una mesa de preparación: primero selección rápida, después revisión del
orden y al final guardado. No se separa en pantallas distintas porque perdería continuidad y
obligaría a repetir contexto.

La pantalla usa el mismo encabezado corto de administración y una barra inferior persistente cuando
hay paradas seleccionadas. La acción primaria es crear o guardar; preview es secundario pero visible
para validar mapa, distancia, tiempo y cobro antes de confirmar. C.A.M.I. vive como acción compacta
en el resumen superior para ayudar sin desplazar la selección manual.

Cada candidato muestra selección, clienta, dirección, fecha de creación, condición de cobro,
producto y estado de ubicación. Los pedidos se filtran por todos, 0–15, 16–30 y más de 30 días;
fechas ausentes o futuras se marcan para revisión. La selección de pedidos ubicados respeta búsqueda
y periodo, y conserva las selecciones previas. Pedidos y tandas comparten el mismo vocabulario visual,
pero las tandas no suman cobro esperado. Lemon-chiffon destaca importes; icy-blue identifica la
selección y el trabajo reciente; frosted-mint comunica ubicaciones listas o pagos cubiertos; mauve
señala información que requiere revisión.

El preview adopta composición mapa + lista de orden propuesto. Si faltan coordenadas, el aviso
explica que esas paradas quedan al final. Las paradas omitidas se muestran como alerta compacta,
sin bloquear guardar cuando el backend ya respondió con una ruta válida.

### Modo reparto

Es la vista operativa principal y adopta una estructura mapa-first. El mapa ocupa el fondo y sólo
funciona como contexto; la parada activa vive en una hoja inferior clara. La cápsula superior
muestra paradas procesadas, cobro acumulado y progreso real sin convertirse en un tablero de
métricas.

La jerarquía de la parada es fija: posición, clienta, dirección, condición de cobro, contexto,
acciones de llegada, pago y confirmación. Lemon-chiffon destaca dinero por cobrar; icy-blue se usa
para navegación y transferencia; frosted-mint comunica pagos cubiertos y confirmaciones.

La entrega requiere deslizar al menos 82% del control. El gesto evita activaciones accidentales,
usa transición de 180–220 ms sin rebote y muestra estado ocupado mientras se envía o encola. Al
confirmar aparece un mensaje sobrio y se avanza automáticamente a la siguiente parada.

Foto, firma, gasto y falla son acciones secundarias de igual tamaño. QR, productos, notas y pagos
divididos permanecen disponibles sin competir con la acción principal. Offline, cambios de pedido,
proximidad y mensajes de C.A.M.I. se muestran en una sola zona contextual para evitar overlays
simultáneos.

Las referencias de Dribbble se usan sólo como investigación de patrones: mapa con tarea activa,
ETA visible, acciones de llamada/mensaje y confirmación de entrega. La composición, paleta y
comportamiento final siguen el sistema propio de Regi Bazar.

### Chat

El chat usa el mismo encabezado corto del flujo de reparto: regreso, avatar funcional, nombre y
estado de conexión. El campo de mensaje vive en una barra inferior fija y respeta teclado y navegación
del sistema. Las burbujas diferencian conductor y contraparte por alineación, superficie y color, no
por emojis ni efectos.

El empty state explica para qué sirve el canal. El aviso superior es compacto y operativo: soporte de
ruta para admin o conversación ligada a la parada para clienta.

### Resumen de ruta

El resumen final cierra la jornada con resultado, cobro y rendimiento. Evita estética de dashboard
genérico: no hay glassmorphism, animaciones largas ni gráficas decorativas. La información se ordena
por decisión: efectividad, cobro por método, métricas útiles y cierre de paradas.

Finalizar jornada es la acción primaria en barra inferior; compartir resumen es secundaria pero
persistente. El texto compartido usa español directo y montos formateados para México.

### Estados de pantalla

- Carga: skeletons con la geometría del contenido.
- Vacío global: explica qué hacer y ofrece crear ruta.
- Sin resultados: explica cómo cambiar búsqueda o pestaña.
- Error: mensaje claro y acción de reintento.
- Offline: aviso lemon-chiffon sin bloquear la información guardada.

## Movimiento y accesibilidad

Las microanimaciones táctiles aprobadas dan respuesta al foco y a la presión del botón con
transiciones cortas, sin retrasar la tarea. Conservar esa sensación en los mockups y en la futura
implementación. Respetar prefers-reduced-motion, mantener etiquetas legibles, comunicar estados
con texto además de color y usar objetivos táctiles de al menos 48 dp.

## Presentación de mockups interactivos

Presentar cada pantalla dentro de un marco de teléfono reconocible, con muesca y bordes visibles,
para que se entienda su escala real. Diseñar primero para 320–430 px, respetar áreas seguras,
evitar desbordamiento horizontal y considerar el espacio que ocupa el teclado. El marco es parte
de la vista previa; dentro de la pantalla del teléfono sólo aparecen elementos que pertenecerían a
la app.

## Navegación inferior

El prototipo contempla Rutas, Mapa, Gastos, Historial y Perfil. No debe incorporarse hasta que
existan destinos reales para las cinco opciones; una navegación con botones sin función rompe la
confianza del usuario. Cuando se implementen esos módulos se usará fondo de superficie, indicador
superior icy-blue de 3 dp, relieve sutil e icono con etiqueta.
