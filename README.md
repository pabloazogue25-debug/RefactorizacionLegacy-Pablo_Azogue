# Reporte de Refactorización y Resolución de Problemas de Entorno

## 1. Errores de Entorno Solucionados

Durante la configuración inicial del proyecto en el entorno de desarrollo (IDE), se presentaron varios bloqueos técnicos debido a configuraciones huérfanas de extensiones anteriores y duplicidad en los caminos de construcción (*Build Path*).

### Error 1: Conflicto de Versiones y Dependencias de JUnit 5
* **Problema:** El entorno visual arrojaba de manera persistente el mensaje emergente:  
  `Cannot find 'org.junit.platform.commons.annotation.Testable' on project build path. JUnit 5 tests can only be run if JUnit 5 is on the build path.`
* **Causa:** El archivo de configuración de espacio de trabajo (`.vscode/settings.json`) contenía rutas absolutas del sistema de archivos local duplicadas (`c:\\Users\\...`) y referencias locales mezcladas. Esto provocaba que el *Language Server* de Java sufriera un conflicto de redundancia y no reconociera las anotaciones `@Test` y `@BeforeEach`.
* **Solución:** 1. Se limpió manualmente el archivo `settings.json`, eliminando las rutas absolutas largas y unificando el cargado de librerías mediante rutas relativas genéricas hacia la carpeta interna del proyecto (`lib/`).
  2. Se forzó la reconstrucción total del motor de Java mediante el comando `Java: Clean Java Language Server Workspace`, eliminando la caché corrupta.

### Error 2: Bloqueo de la Interfaz Gráfica (Test Runner Bug)
* **Problema:** A pesar de tener el código corregido y guardado, la pestaña visual de *Test Results* seguía mostrando los resultados anteriores en rojo, ignorando las ejecuciones actuales o devolviendo un reporte vacío (`0 tests found`).
* **Causa:** El motor de pruebas integrado de la extensión visual se quedó congelado en un bucle lógico debido a cambios repetidos en el Classpath.
* **Solución:** Se prescindió de la capa de interfaz de VS Code y se recurrió a la **Terminal Integrada**, compilando directamente el código fuente a bytecode binario (`javac`) y ejecutando la consola nativa independiente de JUnit 5 (`java -jar`). Este método garantizó una ejecución limpia y real sobre el compilador de Java.

---

## 2. Cambios y Mejoras en el Código Fuente

El método original `cT` presentaba una alta deuda técnica que dificultaba su lectura, mantenibilidad y escalabilidad. A continuación se exponen las técnicas aplicadas para transformarlo en código limpio (*Clean Code*).

### Refactorización aplicada en `FacturacionLegacy.java`

1. **Eliminación del Anti-patrón de Flecha (Arrow Anti-pattern):**
   * *Antes:* El código utilizaba múltiples estructuras `if-else` anidadas hacia la derecha, creando una pirámide de condiciones difícil de seguir.
   * *Después:* Se aplanó la lógica estructurando condiciones lineales e independientes que evalúan el tipo de cliente de forma directa.

2. **Uso de Cláusulas de Guarda (Guard Clauses):**
   * *Antes:* El flujo de la lógica principal dependía de comprobar primero que el importe fuera mayor que cero (`if (m > 0)`), envolviendo todo el resto del método dentro de ese bloque.
   * *Después:* Se colocó una cláusula de guarda al inicio del método: `if (m <= 0) { return 0.0; }`. Si el importe no es válido, el método termina inmediatamente (*Early Return*), dejando el camino libre para la lógica feliz sin necesidad de anidamientos.

3. **Autodocumentación y Variables Semánticas:**
   * *Antes:* Los parámetros y variables internas poseían nombres abreviados y crípticos (`m`, `tC`, `dV`), obligando al desarrollador a adivinar su significado.
   * *Después:* Aunque la firma del método no se modificó por restricciones del diseño legacy, internamente se asignaron los parámetros a variables autoexplicativas:
     * `m` -> `importeBase`
     * `tC` -> `tipoCliente`
     * `dV` -> `tieneDescuentoVIPExtra`

4. **Operador Ternario Simplificado:**
   * La asignación del porcentaje de descuento para el cliente VIP (Tipo 1) se redujo a una única línea limpia utilizando el operador condicional ternario, eliminando bifurcaciones innecesarias de `if-else` para asignar un simple número.

---

## 3. Optimización de la Batería de Pruebas

En `FacturacionLegacyTest.java` se corrigieron las importaciones del ecosistema de pruebas unitarias:

* Se migró por completo al estándar moderno de **JUnit Jupiter (JUnit 5)** utilizando las directivas correctas:
  * `@Test` de `org.junit.jupiter.api.Test`
  * `@BeforeEach` de `org.junit.jupiter.api.BeforeEach` (en lugar del antiguo `@Before` de JUnit 4).
  * `assertEquals` importado estáticamente desde `org.junit.jupiter.api.Assertions.*`.
* Se incluyeron mensajes descriptivos personalizados dentro de las aserciones (`"Fallo: El cliente VIP con descuento extra debe pagar 75.0"`) para que, en caso de fallas futuras, el equipo de desarrollo identifique el error de negocio de inmediato.

---

## 4. Resultado de la Validación Final

La ejecución directa en consola demostró la total equivalencia funcional del código nuevo frente al antiguo:

```bash
# Comando de compilación manual interactivo
javac -d bin -cp "lib/*" src/*.java

# Comando de escaneo y ejecución de JUnit 5 Console Standalone
java -jar lib/junit-platform-console-standalone-1.13.0-M3.jar --class-path bin --scan-class-path
