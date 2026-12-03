# Sistema de Biblioteca — Proyecto Final de Programación III

Aplicación de escritorio en Java (JavaFX) para administrar libros, socios y préstamos.
Los datos se guardan en archivos JSON dentro de la carpeta `data/` (sin base de datos).

## Requisitos
- JDK 17 o superior (recomendado 21)
- IntelliJ IDEA (o cualquier IDE con soporte Maven)
- Conexión a internet la primera vez, para que Maven descargue JavaFX y Gson

## Cómo ejecutar
1. Abrir la carpeta del proyecto (la que contiene `pom.xml`) en IntelliJ y cargar Maven.
2. Ejecutar la clase `main.Launcher` (no `main.App`).
3. Iniciar sesión con el usuario `admin` y la contraseña `admin123`.

## Estructura
- `model/`: entidades (`Libro`, `Socio`, `Prestamo`, `Usuario`) e interfaces `Identificable` y `Buscable`
- `persistence/`: `AlmacenamientoDatos` y `GsonJsonAdapter` (patrón Adapter)
- `service/`: reglas de negocio, `EstrategiaBusqueda` (patrón Strategy) y `BibliotecaFacade` (patrón Facade)
- `ui/`: pantallas JavaFX y componentes reutilizables
- `utils/`: `Validador`, `Validaciones` y `GeneradorId`
- `main/`: `App` y `Launcher`

## Datos
Los archivos `libros.json`, `socios.json`, `prestamos.json` y `usuarios.json` se crean solos en `data/`.
Para empezar desde cero, cerrar la aplicación y borrar los `.json` de esa carpeta
(el usuario `admin` se vuelve a crear automáticamente).

## Integrantes
- Juan Paulo Lugo Rico
- Ever Luis Furnieles Hernández
- Ángela Sofía Cermeño Morelos

Docente: Eduar Andrés Barón Espitia
