# AppMascotas (Huellario)

Aplicación Android para organizar el cuidado de tus mascotas: perfiles, rutinas, recordatorios y el asistente Michi.

- `FRONTEND/`: app Android (Kotlin + Jetpack Compose).
- `BACKEND/`: API REST (Node.js + TypeScript + MariaDB). Ver [BACKEND/README.md](BACKEND/README.md) para instalarla y configurar el asistente.
- `BD/`: esquema, migraciones y respaldo de la base de datos `huellario_db`.

## Perfil de prueba

Para probar la aplicación con un perfil que ya tiene datos, primero importa la base de datos (`BD/dump-huellario_db-202611171405.sql`) y luego inicia sesión con:

| Campo | Valor |
|---|---|
| Correo | `daniela@gmail.com` |
| Contraseña | `123456789` |

Son datos de prueba solo para el entorno local.

## Adjuntar imágenes en el emulador

Para poner fotos a las mascotas o al perfil desde el emulador, primero hay que pasar las imágenes a la galería del emulador:

1. Abre el emulador desde Android Studio.
2. En la carpeta del proyecto, entra a `FRONTEND`.
3. Arrastra una o varias fotos desde tu PC y suéltalas **encima del archivo `subir_foto_al_emulador.bat`**, no encima del emulador.
4. Se abre una ventanita que dice "Lista: ya aparece en la galería del emulador". Después, en la app, toca el círculo de la foto y busca la imagen en la pestaña "Photos".

### ¿Por qué hay que hacerlo así?

Cuando arrastras una foto directamente sobre la ventana del emulador, Android la copia a la carpeta de descargas, pero no siempre la registra en la galería. Por eso el selector de fotos de la app no la muestra.

El archivo `subir_foto_al_emulador.bat` hace los dos pasos con `adb`, la herramienta de Android Studio para hablar con el emulador:

1. Copia cada foto a la carpeta `Download` del emulador (`adb push`).
2. Le pide a Android que la escanee (`scan_file`), para que aparezca de inmediato en la galería.

El script busca `adb` en la ruta por defecto del SDK (`%LOCALAPPDATA%\Android\Sdk\platform-tools`) y avisa si no lo encuentra o si el emulador no está abierto.
