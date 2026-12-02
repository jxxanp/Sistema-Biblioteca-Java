# Versiones del proyecto

Esta carpeta reúne las entregas del Sistema de Biblioteca durante su desarrollo. Cada archivo ZIP conserva una etapa del proyecto para que sea posible consultar su evolución y comparar las funcionalidades incorporadas.

## Historial de versiones

| Versión | Etapa de desarrollo | Cambios y contenido principal |
|---|---|---|
| **V01** | Modelo de datos y persistencia | Se establecen las entidades principales del sistema: libros, socios, usuarios y préstamos, junto con las interfaces de identificación y búsqueda. Se incorpora la capa inicial de almacenamiento y el adaptador con Gson para guardar, consultar, actualizar y eliminar registros en archivos JSON. Incluye una clase de prueba para comprobar la persistencia. |
| **V02** | Lógica de negocio y servicios | Se amplía la base anterior con los servicios para administrar libros, socios, usuarios y préstamos. Se incorpora la fachada `BibliotecaFacade` como punto de acceso a las operaciones del sistema, búsquedas por título, autor y categoría mediante el patrón Strategy, validaciones y generación automática de identificadores. Incluye pruebas de los servicios. |
| **V03** | Estructura inicial de la interfaz gráfica | Se integra JavaFX y se añaden las clases de inicio de la aplicación, navegación entre pantallas, inicio de sesión, barra de estado y menú principal. Esta versión conecta la estructura visual inicial con la lógica del sistema; algunas opciones de navegación todavía corresponden a pantallas pendientes de implementar. |
| **V04** | Módulos funcionales de la interfaz | Se incorporan las vistas de gestión de libros y socios, además del módulo de préstamos y devoluciones. Incluye formularios, tablas, búsquedas y acciones para registrar, actualizar y eliminar libros y socios, así como registrar préstamos y devoluciones. También se añaden componentes visuales reutilizables para mantener una interfaz consistente. |
| **V05 - Final** | Consolidación y manejo de errores | Se parte de la interfaz funcional de V04 y se refuerza el manejo de errores. La aplicación muestra un aviso y finaliza de forma controlada si ocurre un problema al cargar los datos al iniciar; la navegación presenta una vista de error cuando no puede construir una pantalla. La lectura de JSON inválido ahora comunica el problema de forma más clara. Se agregan comentarios de documentación a métodos de servicios y persistencia, se retiran las clases de prueba independientes y se incorpora un README propio del proyecto. |

## Archivos

| Archivo | Contenido |
|---|---|
| `V01.zip` | Modelo de datos y persistencia inicial. |
| `V02.zip` | Servicios, reglas de negocio, búsquedas y fachada. |
| `V03.zip` | Primera integración de la interfaz JavaFX. |
| `V04.zip` | Interfaz con módulos de libros, socios y préstamos. |
| `V05-Final.zip` | Versión consolidada con mejoras de manejo de errores y documentación. |

## Nota

Las versiones se conservan en formato ZIP para mantener cada entrega independiente y facilitar su descarga. La versión más completa del desarrollo se encuentra en **V05 - Final**.
