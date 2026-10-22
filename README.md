# Restaurante · Android con Kotlin

Base Android con Clean Architecture y una carta de demostración con filtro por categoría.
La interfaz usa vistas nativas de Android. No requiere conexión a Internet.

La pantalla inicial reproduce la referencia `diseño/Screenshot_2.png`: Sabor & Brasa,
tarjetas de comensal y personal, tonos crema y naranja y selección manual de mesa de
demostración. El botón de comensal abre la carta conservando la mesa seleccionada.
NFC, lectura óptica, pagos y autenticación de personal no están implementados todavía.
El acceso de personal muestra un aviso de disponibilidad pendiente.

## Arquitectura

```text
app ──→ domain
app ──→ data ──→ domain
```

- `domain`: Kotlin puro, entidades, contrato `MenuRepository` y `GetMenuUseCase`. No depende de Android ni de data.
- `data`: implementación local del repositorio con datos de ejemplo.
- `app`: presentación (Activity, Presenter y estados de pantalla) y composición de dependencias en `AppContainer`.

El Presenter llama al caso de uso; el caso de uso depende del contrato del dominio.
AppContainer proporciona la implementación concreta mediante inyección por constructor.
El filtro se conserva al recrear la Activity.

## Abrir y ejecutar

1. Abrir **esta carpeta** (`APP restaurante`) desde Android Studio.
2. Sincronizar Gradle e instalar el SDK Android 37 si se solicita.
3. Seleccionar un emulador o dispositivo con Android 8.0 (API 26) o superior.
4. Ejecutar la configuración del módulo `app`.

Herramientas: AGP 9.4.1, Gradle 9.6.0 y Kotlin JVM 2.2.10 en los módulos puros.
El módulo Android usa el soporte Kotlin integrado de AGP. Usar el JDK incluido en Android Studio.
Compatibilidad de herramientas: [documentación oficial de AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes).
La primera sincronización necesita Internet para descargar dependencias.
`local.properties` contiene la ruta local del SDK y no se sube a Git.

En PowerShell, con JAVA_HOME configurado:

```powershell
.\gradlew.bat :app:assembleDebug :domain:test :app:lintDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Conectar el backend

Crear una implementación de `MenuRepository` en `data` y sustituir `LocalMenuRepository`
en `AppContainer`. Para operaciones de red, convertir el contrato y caso de uso a
funciones suspendidas y cargar desde un ViewModel con corrutinas fuera del hilo principal.
El repositorio actual es local y síncrono. No hay autenticación, pedidos ni persistencia todavía.

Los importes se guardan como céntimos enteros y se muestran en euros.
