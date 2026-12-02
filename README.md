# Sistema de Biblioteca

Aplicación de escritorio desarrollada en **Java y JavaFX** para la gestión de libros, socios y préstamos de una biblioteca. La información se almacena localmente en archivos **JSON**, utilizando Gson; el proyecto no requiere una base de datos SQL.

## Proyecto académico

- **Asignatura:** Programación III
- **Docente:** Eduar Andrés Barón Espitia
- **Autor:** Juan Paulo Lugo Rico
- **Programa:** Ingeniería de Sistemas
- **Institución:** Universidad de Córdoba
- **Sede:** Lorica, Córdoba, Colombia
- **Periodo:** 2026-2

## Funcionalidades principales

- Inicio de sesión.
- Panel principal con resumen de la actividad.
- Gestión de libros y socios.
- Registro y devolución de préstamos.
- Consulta del historial de préstamos.
- Validaciones de datos y reglas de negocio.
- Persistencia local de la información en archivos JSON.

## Tecnologías

- Java 17 o superior.
- JavaFX 21.
- Maven.
- Gson 2.11.
- IntelliJ IDEA (recomendado).

## Arquitectura

El código se organiza por responsabilidades:

| Paquete | Responsabilidad |
|---|---|
| `model` | Entidades e interfaces del dominio. |
| `persistence` | Almacenamiento JSON y adaptación con Gson. |
| `service` | Servicios, reglas de negocio y búsquedas. |
| `ui` | Interfaces JavaFX y componentes visuales. |
| `utils` | Validaciones y utilidades. |
| `main` | Inicio y lanzamiento de la aplicación. |

Se aplican los patrones **Adapter**, **Strategy** y **Facade**, junto con interfaces y expresiones funcionales de Java.

## Ejecución

1. Instala JDK 17 o superior.
2. Abre en IntelliJ IDEA la carpeta que contiene el archivo `pom.xml`.
3. Espera a que Maven descargue las dependencias.
4. Ejecuta la clase `main.Launcher`.
5. Inicia sesión con las credenciales de demostración indicadas abajo.

También puede ejecutarse mediante Maven si el entorno JavaFX está correctamente configurado.

## Acceso de demostración

- **Usuario:** `admin`
- **Contraseña inicial:** `admin123`

> **Nota de seguridad:** este proyecto es académico. La contraseña se almacena en texto plano en el archivo local `usuarios.json`, por simplicidad. No debe utilizarse este mecanismo en una aplicación real ni con credenciales personales.

## Almacenamiento de datos

Los archivos `libros.json`, `socios.json`, `prestamos.json` y `usuarios.json` se generan en la carpeta `data/` cuando la aplicación los necesita.

## Prototipo visual

[Consultar el prototipo en Figma](https://www.figma.com/design/OFMbu4yVUNail9MBvNmJ70)

## Documento técnico

El documento técnico del proyecto describe los requisitos, el diseño, la arquitectura, los diagramas UML, las interfaces y las instrucciones de ejecución.

---

Proyecto desarrollado como trabajo final de la asignatura Programación III.
