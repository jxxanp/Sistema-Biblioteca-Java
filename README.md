# Sistema de Biblioteca

Aplicación de escritorio desarrollada en **Java y JavaFX** para la gestión de libros, socios y préstamos de una biblioteca. La información se almacena localmente en archivos **JSON** mediante Gson; no requiere una base de datos SQL.

## Información académica

| Campo | Detalle |
|---|---|
| Asignatura | Programación III |
| Programa | Ingeniería de Sistemas |
| Institución | Universidad de Córdoba |
| Sede | Lorica, Córdoba, Colombia |
| Periodo | 2026-2 |
| Docente | Eduar Andrés Barón Espitia |
| Integrantes | Juan Paulo Lugo Rico, Ever Luis Furnieles Hernández y Ángela Sofía Cermeño Morelos |

## Funcionalidades

- Inicio de sesión y panel principal.
- Gestión de libros y socios.
- Registro, devolución y consulta de préstamos.
- Validación de datos y aplicación de reglas de negocio.
- Persistencia local en archivos JSON.

## Tecnologías

- Java 17 o superior.
- JavaFX 21.
- Maven.
- Gson 2.11.0.
- IntelliJ IDEA (entorno recomendado).

## Arquitectura y diseño

El código está organizado por responsabilidades:

| Paquete | Responsabilidad |
|---|---|
| `main` | Inicio y lanzamiento de la aplicación. |
| `model` | Entidades e interfaces del dominio. |
| `persistence` | Almacenamiento de datos JSON y adaptación con Gson. |
| `service` | Servicios, reglas de negocio y estrategias de búsqueda. |
| `ui` | Pantallas JavaFX y componentes visuales. |
| `utils` | Validaciones y utilidades. |

Se utilizan los patrones **Adapter**, **Strategy** y **Facade**, además de interfaces y expresiones funcionales de Java.

## Cómo ejecutar

1. Instala un JDK 17 o superior.
2. Abre en IntelliJ IDEA la carpeta `sistema_biblioteca/`, que contiene el archivo `pom.xml`.
3. Espera a que Maven descargue las dependencias.
4. Ejecuta `main.Launcher) como aplicación Java. También puedes ejecutar el proyecto con el objetivo `javafx:run` de Maven.
5. Accede con las credenciales de demostración.

### Credenciales de demostración

- **Usuario:** `admin`
- **Contraseña inicial:** `admin123`

> **Aviso:** es un proyecto académico. La contraseña de demostración se almacena localmente en texto plano; no uses credenciales personales ni reutilizadas.

## Persistencia de datos

Los archivos `libros.json`, `socios.json`, `prestamos.json` y `usuarios.json` se crean dentro de `sistema_biblioteca/data/` cuando la aplicación los necesita. Esta carpeta se conserva en Git mediante un archivo `.gitkeep`; los datos locales generados no se versionan.

## Recursos y documentación

- [Prototipo interactivo en Figma](https://www.figma.com/design/OFMbu4yVUNail9MBvNmJ70).
- [Documento técnico (PDF)](documentacion/Documento-Tecnico.pdf).
- [Índice de documentación](documentacion/README.md).
- [Capturas de la aplicación](documentacion/Capturas-Aplicacion/).
- [Imágenes del prototipo](documentacion/Prototipo-Figma/).
- [Historial y paquetes de versiones V01–V05](versiones/README.md).

## Estructura del repositorio

```text
Sistema-Biblioteca-Java/
├── README.md
├── sistema_biblioteca/
│   ├── .gitignore
│   ├── README.md
│   ├── pom.xml
│   ├── data/
│   │   └── .gitkeep
│   └── src/
│       └── main/
│           ├── java/
│           │   ├── main/
│           │   ├── model/
│           │   ├── persistence/
│           │   ├── service/
│           │   ├── ui/
│           │   └── utils/
│           └── resources/
├── documentacion/
│   ├── Documento-Tecnico.pdf
│   ├── Capturas-Aplicacion/
│   └── Prototipo-Figma/
└── versiones/
    ├── README.md
    ├── V01.zip
    ├── V02.zip
    ├── V03.zip
    ├── V04.zip
    └── V05-Final.zip
```

## Organización de carpetas

- **`sistema_biblioteca/`:** proyecto Maven y código fuente ejecutable.
- **`documentacion/`:** documento técnico y recursos gráficos.
- **`versiones/`:** entregas comprimidas que muestran la evolución del desarrollo.

---

Proyecto académico desarrollado para la asignatura Programación III.
