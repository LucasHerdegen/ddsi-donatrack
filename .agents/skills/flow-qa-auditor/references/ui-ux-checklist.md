# Checklist Visual, de Consistencia y UX — DonaTrack

Referencia para el **Paso 3** de `flow-qa-auditor`. Alineada con `frontend/AGENTS.md` y los requerimientos de UI/UX del enunciado DDSI.

---

## 1. Sistema de Diseño y Colores
- **Layout esperado:** páginas estándar heredan `templates/layout/base.html`; pantallas de acceso heredan `templates/layout/auth.html`.
- **Paleta oficial (Tailwind):**
  - Primario: `#4f46e5` (hover `#4338ca`) — botones principales, links activos, foco.
  - Acento: `#f43f5e` — alertas/énfasis críticos o acciones destructivas controladas.
  - Tipografía: `Inter` consistente en títulos, cuerpo y formularios.
- **Semántica de colores coherente:**
  - Éxito / completado (`ENTREGADA`, `Satisfecha`): tonos verdes consistentes.
  - Advertencia / en curso (`EN_TRASLADO`, `ASIGNACION_REALIZADA`, `LISTA_PARA_ENTREGAR`): tonos ámbar/índigo/azul consistentes.
  - Error / bloqueado (`VENCIDA`, `ENTREGA_FALLIDA`, errores de validación): tonos rojos consistentes.
  - **Red flag:** botones con colores arbitrarios que rompen el tema, texto de bajo contraste (ej. gris muy claro sobre blanco o texto oscuro sobre fondo oscuro), o badges distintos para el mismo estado en dos pantallas.

## 2. Errores Visuales y de Contenido
- Cero texto `null`, `undefined`, `NaN`, `[object Object]` o expresiones Thymeleaf sin evaluar (`${...}`).
- Fechas y números formateados de forma legible (no timestamps ISO crudos salvo que corresponda) y en español consistente.
- Sin enums técnicos crudos expuestos al usuario final (ej. mostrar "En depósito" en vez de `EN_DEPOSITO`, salvo en vistas técnicas de auditoría/admin donde esté justificado).
- Sin íconos rotos, imágenes con `broken image` ni tablas sin alinear.

## 3. Interacción, Feedback y Estados
- **Feedback claro:** toda acción de creación, edición, eliminación o cambio de estado muestra un toast/banner/mensaje visible de confirmación o error.
- **Errores de formulario:** los errores de validación se muestran junto al campo afectado (o en un resumen claro arriba) sin borrar silenciosamente lo que el usuario escribió.
- **Estados vacíos:** cuando una lista/tabla no tiene elementos, muestra un mensaje amigable y claro (no una tabla vacía rota ni un error).
- **Modales y overlays:** al abrir un modal, se ve completo por encima del contenido y del `<header sticky z-50>` (sin recortes ni bugs de `z-index`), y se puede cerrar con botón X / Cancelar / Escape.

## 4. Layout, Responsive y Accesibilidad (WCAG 2.1 AA)
- **Desktop y Mobile (`~375px`):**
  - Sin scroll horizontal involuntario en el viewport.
  - Botones, cards y tablas no se solapan ni se cortan fuera de pantalla (tablas anchas contenidas con `overflow-x-auto`).
- **Accesibilidad básica:**
  - Contraste legible en botones, badges, inputs y placeholders.
  - Foco visible al navegar con teclado (`focus:ring-2`).
  - Botones de solo ícono tienen `aria-label` o texto accesible.
  - Targets táctiles en móvil razonables (`>= 44-48px`) y no pegados entre sí.

## 5. Mapas y Tiempo Real (cuando aplica)
- Contenedor Leaflet con altura visible (no colapsado a `0px`).
- Tiles cargados correctamente y marcadores/popups legibles.
- En vistas de seguimiento en vivo, las actualizaciones de posición ocurren sin recargar la página y sin errores en consola.
