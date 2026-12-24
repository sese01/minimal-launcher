# MinimalLauncher

> [!IMPORTANT]
> **Compatibilidad / Dispositivo de prueba**: Todas las pruebas de esta aplicación se realizaron **únicamente en un Xiaomi 17T Pro (`2602EPTC0G`, HyperOS 4 / Android 17)**. El comportamiento en otros modelos de teléfono o versiones/capas de Android puede variar.

Launcher minimalista y ultraligero para Android (Kotlin + Jetpack Compose), optimizado para pantallas OLED (`#000000`) y bajo consumo de batería.

## Características (`v1.6.2`)

- **Fondo negro puro OLED `#000000`** y **sin permiso `INTERNET`** (cero telemetría, cero anuncios y cero servicios en segundo plano).
- **Cajones de aplicaciones** en cuadrícula configurable de **2 o 3 columnas**, con overlay flotante animado a 120 Hz.
- **Barra inferior de apps más usadas** configurable (**5, 6 u 8 apps**) con opción de fijar apps al inicio y conteo local en `launcher_config.json`.
- **Estilo Niagara por defecto** (texto + ícono monocromático sutil cacheado en memoria) con **switch en Ajustes** para cambiar a **Solo texto**.
- **Fondo de pantalla personalizado** siempre renderizado en **escala de grises oscura hacia negro OLED** (oscuridad ajustable 55%–94%).
- **Gestos en el Home**:
  - Deslizar abajo (izquierda) → **Notificaciones**.
  - Deslizar abajo (derecha) → **Panel de control / Wi-Fi**.
  - Deslizar arriba → **Buscador instantáneo** (sin tildes + **mini calculadora integrada** + auto-abrir si queda 1 resultado).
  - Deslizar izquierda / derecha → atajos configurables (por defecto **Cámara** y **WhatsApp**).
  - Tocar hora → **Reloj** · Doble toque en hora → **Bloquear pantalla** (requiere `MinimalGestures`) · Tocar fecha → **Google Calendar**.
- **Línea de estado minimalista**: fecha, `% de batería` y `Hz` reales del panel.
- **Exportar / Importar configuración JSON** y actualización automática al instalar/desinstalar apps (`ACTION_PACKAGE_ADDED` / `ACTION_PACKAGE_REMOVED`).
- **Orientación vertical fija (`portrait`)** y **convivencia segura** con el launcher original (`com.miui.home`).

## Compilar e instalar por ADB

```powershell
# Compilar APK debug
gradle assembleDebug

# Instalar en tu dispositivo (reemplazar IP:PUERTO)
adb connect <DEVICE_IP>:<PORT>
adb -s <DEVICE_IP>:<PORT> install -r app/build/outputs/apk/debug/app-debug.apk
```

Para activarlo en HyperOS: **Ajustes → Pantalla de inicio → Launcher predeterminado → Minimal**.
