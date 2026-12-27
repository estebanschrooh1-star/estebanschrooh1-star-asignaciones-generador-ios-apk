# Notas para quien modifique este proyecto (persona o IA)

App "Asignaciones": web (PWA) + Android (Capacitor). Todo el código de la app está en `www/index.html`.

## Versiones (automáticas)
- La versión es `<VERSION>.<n.º de commits>` (ej. `2.12.58`) y **siempre de 3 números**: la app solo compara 3.
- El archivo `VERSION` (2 números, ej. `2.12`) se sube a mano solo para un cambio grande. El tercer número sube solo con cada commit.
- GitHub Actions sella la versión y la fecha en `www/index.html` (`APP_VER`, `APP_DATE`, vía `scripts/prepare-web.js`)
  y en `versionName`/`versionCode` del APK. No hace falta editar `APP_VER` ni `package.json` a mano.
- Si cambias archivos de la app web, sube el número de caché en `www/sw.js` (`asig-vNN`) si quieres forzar el refresco en iPhone.

## Distribución del APK (Android)
- **No hay actualización dentro de la app** (a propósito, por seguridad): la app no consulta GitHub ni descarga nada, no existe `AppUpdatePlugin` ni el permiso `REQUEST_INSTALL_PACKAGES`, y el workflow **no publica Releases**.
  No volver a agregarlo.
- El APK se baja de Actions → Compilar APK y publicar PWA → Artifacts (`Asignaciones-APK`) y el dueño lo reparte a mano (WhatsApp).
- **Firma fija**: `scripts/android-native.js` obliga a firmar con `resources/signing/release.keystore` (contraseña = Secret de GitHub `FIRMA_CLAVE`, nunca escrita en el código) y el workflow verifica
  la huella del APK (paso "Verificar la firma del APK"). La clave se crea una sola vez con el workflow "Crear clave de firma (una sola vez)". Android no instala un APK encima de otro con distinta firma
  (\"package conflicts with an existing package\") ni con un `versionCode` menor o igual: por eso el `versionCode` es el n.º de commits y siempre sube.
  Nunca cambiar ni borrar ese keystore ni el Secret `FIRMA_CLAVE` (si se pierde la contraseña, todos tendrían que desinstalar la app).

## No cambiar
- `resources/signing/release.keystore` y el Secret `FIRMA_CLAVE`: la firma fija permite instalar actualizaciones encima de la app anterior. No volver a usar contraseñas conocidas como "android".
- El texto de los menús no se puede seleccionar (a propósito).
- La app gira (vertical y horizontal): en horizontal/monitores se agrega la clase `ls` a `<html>`. El visor PDF en pantalla dividida queda a la derecha (45 %) y el menú a la izquierda; en vertical sigue arriba (1/3). Los bloqueos de rotación se quitaron de `manifest.webmanifest`, `scripts/android-native.js` (`fullUser`) y del JS.
- Selector de semana del PDF: tarjeta con la semana sugerida (la que empieza el próximo lunes), semanas pasadas en gris y aviso si no es la próxima. Cada semana guarda su inicio (`st`); los PDF guardados antes se calculan desde el jueves (`th`).
- El color de la app es siempre azul (se quitó el selector de colores). Al abrir Configuración se oculta el splitscreen y se vuelve a abrir al cerrarla.
- Texto de versión en Configuración: fijo "Versión 2.13" (constante `SHOW_VER` en `www/index.html`; cámbiala a mano en cambios grandes). `APP_VER` es el número real (2.13.N); solo se usa para comprobar el sellado de versión en el build.
- Sección "Fechas del PDF": al elegir semana (tarjeta, flechas o lista) el campo "Fecha" se completa con el jueves de esa semana y queda bloqueado (`S.dlk`); al tocarlo pregunta si se desbloquea.
- Calendario rotativo: por defecto viene con S → F → E y fecha de inicio 30/10/2026 (se aplica una sola vez, solo si no había participantes; marca `rot.seeded`). El menú al tocar un nombre tiene "Editar" (lápiz) y "Eliminar" (cesto rojo); agregar sigue en el "+".
- Bienvenida (`#wel`): solo para usuarios nuevos (no había datos guardados al abrir; marca `S.wel`: 0 pendiente, 1 vista, y `localStorage.asig_wel`). Dos botones suben el PDF y la plantilla (imagen) con los mismos `#pf`/`#tf` de Configuración; al subir cada uno queda verde con palomita (`welUI()`, llamado desde `pdr()` y `tpr()`). "Omitir" pasa a "Continuar" (coloreado) cuando están los dos. Ya no se abre Configuración sola en el primer uso.
- Sin PDF: la tarjeta de semana sale gris con borrón (`.vl`) y el aviso "Sube el PDF en Configuración…"; sin plantilla: lo mismo en `#imgph` (solo cuando `TPLREADY`, para que no parpadee). La palabra "Configuración" (`data-go="pdf"` / `"tpl"`) abre Configuración y baja hasta esa sección (`goCfg()`).
- Retoques: botones bajo cada vista previa Eliminar → Editar → Mensaje (borrar siempre pregunta Sí/No); imagen compartida se desbloquea con doble toque o el candado; visor sin bucle que pasa de sala principal a auxiliar y cambia la pestaña de la pantalla principal; flechas #val/#var; sonido de notificación en `resources/android-res/raw/aviso.mp3` (canal `turnos-v2`; para cambiar el sonido hay que usar otro id de canal); "Notificaciones" abre la pantalla `#ntp`; pantalla de carga `#splash`.
