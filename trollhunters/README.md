# Trollhunters: Amuleto de Merlín (NeoForge 1.21.1)

## Compilar
Requisitos: JDK 21. Copia el `gradlew`/`gradle/` del MDK oficial de NeoForge 1.21.1 (o ejecuta `gradle wrapper`) y:
    ./gradlew build        # el .jar queda en build/libs/
    ./gradlew runClient    # para probar
Necesita Curios API (se descarga solo desde maven.theillusivec4.top). Al instalarlo en el juego,
pon también el mod **Curios** (9.x para 1.21.1).

## Uso
1. Craftea el amuleto (A=fragmento de amatista, D=diamante, N=estrella del Nether: ADA/DND/ADA) o sácalo del creativo (pestaña Trollhunters).
2. Ábrelo en el inventario → botón de Curios → ranura "Amuleto" (o clic derecho con él en la mano).
3. Pulsa **V** (Opciones > Controles > Trollhunters para cambiarla) → transformación.
4. Pulsa V otra vez para volver a la normalidad (se restaura tu armadura anterior).

## Re-generar texturas
    python3 tools/gen_textures.py     (requiere Pillow)

## Compilar sin instalar nada (GitHub Actions)
1. Crea un repositorio en github.com y sube todo el contenido de esta carpeta (incluida `.github`).
2. Pestaña "Actions" > "Build mod" > Run workflow.
3. Cuando termine (~5 min), descarga el artefacto "trollhunters-jar" y mete el .jar en la carpeta mods.
