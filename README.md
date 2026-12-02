# Metrorrey

Aplicación con interfaz gráfica que calcula la ruta óptima entre dos
estaciones de las líneas 1, 2 y 3 del Metro de Monterrey (Metrorrey)
mediante el algoritmo de búsqueda A*.

Práctica de Inteligencia Artificial, curso 2026-27 (UPM).

![Plano del Metro de Monterrey](img/MapaMetroMonterrey.png)


## Líneas y transbordos

- Línea 1 (amarilla): Talleres - Exposición
- Línea 2 (verde): Sendero - General Ignacio Zaragoza
- Línea 3 (roja): General Ignacio Zaragoza - Hospital Metropolitano

Transbordos: Cuauhtémoc (L1-L2), General Ignacio Zaragoza (L2-L3)
y Félix U. Gómez (L1-L3).


## Instalación y ejecución
### Opción 1: Instalar en un móvil Android (APK)
1. Ve al apartado **[Releases](../../releases/latest)** de este repositorio (en la barra lateral derecha).
2. Descarga el archivo **`MetroRey.apk`** en su última versión.
3. Abre el `.apk` desde el gestor de descargas de tu teléfono Android.
4. Si el sistema lo solicita, activa **"Permitir instalar aplicaciones de origen desconocido"** (o *"Instalar de todas formas"* si salta el aviso de Google Play Protect).

### Opción 2: Ejecutar desde PC mediante Bluestacks
1. Descarga e instala **`Bluestacks`** desde su página oficial: https://www.bluestacks.com/es/
2. Descarga el archivo **`MetroRey.apk`** en su última versión.
3. Arrastra el `.apk` a la pantalla principal del emulador, se instalará automáticamente.


### Opción 3: Ejecutar desde PC mediante Android Studio
1. Clona este repositorio en tu equipo utilizando este comando en bash:

   ```text
   git clone https://github.com/adrianrj2006/metro-monterrey
   ```
2. Abre Android Studio y selecciona File > Open, eligiendo la carpeta raíz del proyecto clonado.
3. Selecciona un emulador (AVD) o conecta un móvil Android con la Depuración USB activada y pulsa Run.


## Estructura del Código Fuente
```text
├── app/src/main/
│   ├── java/
│   ├── res/
│   └── AndroidManifest.xml
├── img/
│   └── MapaMetroMonterrey.png
├── build.gradle.kts
└── settings.gradle.kts
```

## Autores
- Adrián Rodríguez Juan (5S1M-B)
- Alehandro Silvano Tanasa (5S1M-B)
- Victor Antonio Romeo Trasancos (5S1M-B)
- Paolo Cristiano Scuratti (5S1M-B)
- Juan Outerelo Sánchez (5S1M-B)
- Alejandro Fernández Salamanca (5S1M-B)
