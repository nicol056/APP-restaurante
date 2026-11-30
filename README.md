# Sazón Dorada

Carta digital en Android para un restaurante con 12 mesas. La aplicación usa un servidor Node.js y guarda los pedidos en SQLite.

- **Cliente**. Elige la mesa, consulta la carta, añade platos y revisa el estado en **Mis pedidos**.
- **Mesero**. Confirma pedidos para enviarlos a cocina y marca los platos listos como servidos.
- **Cocinero**. Recibe las comandas confirmadas, empieza la preparación y avisa cuando están listas.

## Iniciar el servidor

Desde la carpeta principal, abre PowerShell. Usa Node.js 24 o posterior y configura dos claves distintas para el personal.

```powershell
$env:MESERO_CLAVE = 'MesaDorada'
$env:COCINERO_CLAVE = 'CocinaDorada'
node '.\backend restaurante\server.mjs'
```

El servidor escucha en el puerto 3000. Guarda los pedidos en `backend restaurante/restaurante.sqlite`. Deja el servidor en ejecución mientras uses la aplicación.

## Compilar e instalar en Android

Abre `APP restaurante` en Android Studio con el SDK 37 y usa el JDK incluido con Android Studio. También puedes compilar desde PowerShell en esa carpeta.

```powershell
.\gradlew.bat :app:assembleDebug :domain:test :app:lintDebug
```

En un móvil físico, activa Depuración USB, autoriza el ordenador y ejecuta estos comandos desde `APP restaurante` con ADB disponible.

```powershell
adb devices
adb reverse tcp:3000 tcp:3000
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

Abre **Sazón Dorada**. Si vuelves a conectar el móvil o reinicias ADB, ejecuta de nuevo `adb reverse`. En el emulador estándar, la app accede al servidor del equipo mediante `10.0.2.2`.
