# KumoMochi Death Animation (Fabric 26.2)

## Cómo compilar a `.jar`
1. Descomprime este archivo ZIP en una carpeta.
2. Asegúrate de tener instalado **Java 25 (JDK 25)**.
3. Reemplaza (si quieres usar tu arte exacto) los 3 archivos PNG dentro de:
   `src/main/resources/assets/kumomochi_death/textures/gui/`
   - `avatar_open.png` (ojos abiertos)
   - `avatar_half.png` (ojos entreabiertos)
   - `avatar_closed.png` (ojos cerrados)
4. Abre una terminal dentro de la carpeta del proyecto y ejecuta:
   - Windows: `gradlew build` (o `gradle build` si usas Gradle instalado)
   - Linux/macOS: `./gradlew build`
5. Tu mod compilado estará en `build/libs/kumomochi-death-anim-1.0.0.jar`.
