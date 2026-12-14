# TourneyManager

## 1. Temática y autores

TourneyManager es el intuitivo y facil de usar gestor de torneos de eSports del grupo Aragón eSports Club, en el se pueden gestionar
los diferentes jugadores, equipos, torneos activos y las diferentes inscripciones. 

| Autor | Usuario de GitHub |
|---|---|
| Alejandro | [aaleexGH](https://github.com/aaleexGH) |
| Juan | [JuanDi240](https://github.com/JuanDi240) |

2.º DAM · Desarrollo de Interfaces · Izquierdo FP

## 2. Capturas de la aplicación

Pestaña Equipos:

![Equipos](capturas/app-equipos.png)

Al pulsar un equipo, abajo salen sus jugadores:

![Jugadores de un equipo](capturas/app-jugadores.png)

Pestaña Torneos, con colores según la fecha:

![Torneos](capturas/app-torneos.png)

Pestaña Inscripciones, con oro, plata y bronce:

![Inscripciones](capturas/app-inscripciones.png)

Diálogos de equipo, torneo, inscripción y jugador:

![Diálogo de equipo](capturas/app-dialogo-equipo.png)
![Diálogo de torneo](capturas/app-dialogo-torneo.png)
![Diálogo de inscripción](capturas/app-dialogo-inscripcion.png)
![Diálogo de jugador](capturas/app-dialogo-jugador.png)

Catálogos (juegos y roles):

![Catálogos](capturas/app-catalogos.png)

Clasificación de un torneo y ranking global:

![Clasificación y ranking](capturas/app-clasificacion.png)

## 3. Requisitos del sistema

| | Con el instalador | Con el JAR |
|---|---|---|
| Sistema | Windows 10 u 11 de 64 bits | Windows, Linux o macOS |
| Java | No hace falta: lo lleva dentro | Java 21 o superior |
| Espacio | (miradlo en Configuración → Aplicaciones) | Unos 13 MB |

## 4. Instalación paso a paso

### Con el instalador

1. Descargar `TourneyManager-1.0.0-setup.exe` de la [Release v1.0](https://github.com/aaleexGH/TourneyManagerAlejandroYJuan/releases/tag/v1.0).
2. Abrirlo. Windows muestra el aviso de SmartScreen porque el instalador no está firmado: pulsar **Más información → Ejecutar de todas formas**.

   ![Aviso de SmartScreen](capturas/seguridadSmart.png)

3. Seguir el asistente:

   ![Paso 1](capturas/paso1.png)

   ![Paso 2](capturas/paso2.png)

   ![Paso 3](capturas/paso3.png)

   ![Paso 4](capturas/paso4.png)

   ![Instalación terminada](capturas/instalacionRealizada.png)

4. La aplicación queda en el menú Inicio:

   ![Menú Inicio](capturas/menuApp.png)

5. Aplicación instalada y abierta:

   ![Aplicación abierta](capturas/appInstalada.png)

### Con el JAR

1. Instalar Java 21 si no se tiene.
2. Descargar `TourneyManager-1.0.jar` de la [Release v1.0](https://github.com/aaleexGH/TourneyManagerAlejandroYJuan/releases/tag/v1.0).
3. Abrirlo con doble clic, o desde una consola en su carpeta:

   ```
   java -jar TourneyManager-1.0.jar
   ```

   ![Aplicación con el JAR](capturas/jarFuncionando.png)

## 5. Uso rápido

- **Pestañas:** Equipos, Torneos e Inscripciones.
- **Buscar:** escribir en el campo de arriba de Equipos o Torneos; la tabla se filtra al escribir.
- **Jugadores:** al pulsar un equipo, abajo salen sus jugadores, con los botones Añadir, Editar y Quitar.
- **Nuevo / Editar / Eliminar:** menú Edición, o Ctrl+N, Ctrl+E y Supr. También con clic derecho en una fila, o con doble clic para editar.
- **Catálogos:** Edición → Catálogos, para los juegos y los roles.
- **Clasificación y ranking:** Ver → Clasificación y ranking.
- **Exportar:** Archivo → Exportar CSV guarda la pestaña que está abierta.
- **Salir:** Ctrl+Q.

## 6. Configuración y administración

**Dónde está la base de datos:** `%USERPROFILE%\.tourneymanager\tourneymanager.db`. Para abrir la carpeta, escribir `%USERPROFILE%\.tourneymanager` en la barra del Explorador.

**Copia de seguridad:** con la aplicación cerrada, copiar `tourneymanager.db` a otra carpeta.

**Restaurar:** con la aplicación cerrada, volver a poner la copia en `%USERPROFILE%\.tourneymanager`, sustituyendo la que hay.

**Empezar de cero:** con la aplicación cerrada, borrar la carpeta `.tourneymanager`. Al abrir la aplicación se crea otra vez, con los datos de prueba.

**Desinstalar:** Configuración → Aplicaciones → Aplicaciones instaladas → TourneyManager → ⋯ → Desinstalar.

**Qué pasa con la base de datos al desinstalar:** (escribid lo que vio Alejandro: si la carpeta se quedó o no)

![Base de datos después de desinstalar](capturas/muestraBD.png)

## 7. Métodos de empaquetado

| Método | Qué es | Ventajas | Inconvenientes | Cuándo conviene |
|---|---|---|---|---|
| JAR normal | | | | |
| JAR con dependencias | | | | |
| Imagen de aplicación (jpackage app-image) | | | | |
| Instalador nativo (Inno Setup) | | | | |

