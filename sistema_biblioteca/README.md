# Sistema de Biblioteca — Código fuente

Aplicación de escritorio desarrollada en **JavaFX** para administrar libros, socios y préstamos. Los datos se almacenan localmente en archivos JSON mediante Gson; no utiliza una base de datos SQL.

## Requisitos

- JDK 17 o superior (recomendado: JDK 21).
- Maven 3.8 o superior, o IntelliJ IDEA con integración Maven.
- Conexión a internet durante la primera compilación para descargar dependencias.

## Abrir y ejecutar en IntelliJ IDEA

1. Clona o descarga este repositorio.
2. Abre la carpeta **`sistema_biblioteca`**, es decir, la que contiene este archivo y `pom.xml`.
3. Espera a que IntelliJ importe el proyecto Maven y descargue las dependencias.
4. Ejecuta la clase `main.Launcher`.

## Ejecutar con Maven

Desde una terminal ubicada en esta carpeta:

```bash
mvn clean javafx:run
```

El plugin de JavaFX está configurado para iniciar la aplicación mediante `main.Launcher`.

## Acceso de demostración

- **Usuario:** `admin`
- **Contraseña inicial:** `admin123`

La contraseña se guarda en texto plano en los datos locales. Es una simplificación académica y no debe utilizarse para proteger información real.

## Estructura del código

| Paquete | Contenido |
|---|---|
| `main/` | Clases de inicio `App` y `Launcher`. |
| `model/` | Entidades e interfaces del dominio. |
| `persistence/` | Almacenamiento JSON y adaptador Gson. |
| `service/` | Servicios, reglas de negocio, búsquedas y fachada. |
| `ui/` | Vistas y componentes de JavaFX. |
| `utils/` | Validaciones y generación de identificadores. |
| `resources/` | Hoja de estilos CSS. |
| `data/` | Archivos JSON creados durante la ejecución. |

## Datos locales

Los archivos `libros.json`, `socios.json`, `prestamos.json` y `usuarios.json` se generan automáticamente en `data/`. Para reiniciar los datos de prueba, cierra la aplicación y elimina esos archivos JSON. El usuario de demostración se crea nuevamente al iniciar.

## Integrantes

- Juan Paulo Lugo Rico
- Ever Luis Furnieles Hernández
- Ángela Sofía Cermeño Morelos

**Docente:** Eduar Andrés Barón Espitia  
**Asignatura:** Programación III — Ingeniería de Sistemas, Universidad de Córdoba, sede Lorica.

## Documentación del repositorio

- [Documento técnico](../documentacion/Documento-Tecnico.pdf).
- [Recursos visuales y capturas](../documentacion/).
- [Prototipo interactivo en Figma](https://www.figma.com/design/OFMbu4yVUNail9MBvNmJ70).
- [Versiones del desarrollo](../versiones/README.md).
