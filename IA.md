# Uso de IA en la distribución (B5)

**Herramienta:** Claude (Anthropic).

**Para qué:** adaptar a nuestro proyecto los comandos y la configuración de las diapositivas del RA7, y resolver errores al generar el JAR y el instalador.

## Qué hemos usado

- **`build.xml`:** el objetivo `-post-jar` es el de la diapositiva 7, copiado tal cual. La IA nos dijo dónde pegarlo.
- **Comandos de comprobación y prueba:** `jpackage --version`, `findstr` sobre `project.properties`, y probar el JAR en una carpeta vacía con `java -jar`, `jar tf` y `dir`.
- **Comando de jpackage** (`--type app-image`) con nuestros datos: nombre, versión 1.0.0, autor, clase principal e icono.
- **`instalador.iss`:** el script de Inno Setup de la diapositiva 14 con nuestros datos. Lo compilamos con `"C:\Program Files\Inno Setup 7\ISCC.exe" instalador.iss`.
- **`tree /F /A`** para sacar el árbol de la app-image.
- **`.gitignore`:** añadir `paquete/`, `salida/` e `instalador/`.

## Errores resueltos con IA

- jpackage daba «Failed to update icon» porque `icono.ico` era una imagen JPG renombrada. Lo convertimos a un `.ico` de verdad.