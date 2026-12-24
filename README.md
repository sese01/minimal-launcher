# MinimalLauncher

Launcher minimalista y ultraligero para Android (Kotlin + Jetpack Compose), optimizado para pantallas OLED (`#000000`) y bajo consumo de batería.

## Características

- **Fondo negro puro OLED `#000000`** y **sin permiso `INTERNET`** (cero telemetría y cero servicios persistentes en segundo plano).
- **Estilo Niagara por defecto** (texto + ícono monocromático sutil) con **switch en Ajustes** para cambiar a **Solo texto** en cualquier momento.
- **Carpetas pre-organizadas** persistidas en JSON local (`launcher_config.json`), editables directamente desde la app (crear, renombrar, reordenar, eliminar, mover apps, fijar favoritos y ocultar).
- **Búsqueda instantánea** deslizando hacia arriba o tocando la barra inferior (incluye apps ocultas con etiqueta `Oculta`).
- **Actualización dinámica en vivo** mediante `BroadcastReceiver` para `ACTION_PACKAGE_ADDED`, `ACTION_PACKAGE_REMOVED` y `ACTION_PACKAGE_REPLACED` (cualquier app nueva instalada desde Play Store aparece automáticamente en *Sistema y Utilidades*).
- **Convivencia segura**: no modifica ni deshabilita el launcher original del sistema (`com.miui.home`).

## Estructura del proyecto

```text
app/src/main/java/com/seba/minimallauncher/
├── MainActivity.kt              # Activity principal, reloj y receivers dinámicos
├── model/LauncherModels.kt      # Modelos AppEntry, FolderConfig, LauncherConfig
├── data/
│   ├── DefaultConfig.kt         # Mapeo inicial de favoritos, carpetas y ocultas
│   ├── ConfigRepository.kt      # Persistencia en launcher_config.json
│   └── AppRepository.kt         # Consulta y lanzamiento de apps vía PackageManager
└── ui/
    ├── LauncherScreen.kt        # UI principal, carpetas, búsqueda y ajustes
    ├── components/
    │   └── MonochromeAppIcon.kt # Íconos monocromáticos con ColorMatrix
    └── theme/Theme.kt           # Paleta OLED oscura
```

## Compilar e instalar por ADB

```powershell
# Compilar APK debug
gradle assembleDebug

# Instalar en el dispositivo (reemplazar IP:PUERTO)
adb connect 192.168.40.72:35043
adb -s 192.168.40.72:35043 install -r app/build/outputs/apk/debug/app-debug.apk
```

Para activarlo en HyperOS: **Ajustes → Pantalla de inicio → Launcher predeterminado → Minimal**.
