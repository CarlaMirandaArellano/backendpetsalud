# Informe técnico: documentación OpenAPI de PetSalud

> Este informe se basa en el código, las pruebas y la documentación presentes en el repositorio. No atribuye tareas a semanas específicas cuando el historial del proyecto no permite confirmarlo.

**Estudiante:** completar  
**Carrera:** completar  
**Profesor/a:** completar  
**Fecha:** completar

## 1. Resumen técnico del avance

El repositorio contiene una aplicación backend en Spring Boot 3.3.6 y Java 17, con endpoints REST, persistencia JPA/MySQL, autenticación JWT sin estado y pruebas automatizadas que usan H2. El código permite relacionar la autenticación y autorización existentes con una especificación OpenAPI generada desde los controladores.

Se agregó `springdoc-openapi-starter-webmvc-ui` 2.5.0 en [`pom.xml`](./pom.xml). La configuración en [`OpenApiConfig.java`](./src/main/java/com/petsalud/backendpetsalud/config/OpenApiConfig.java) define el título, descripción, versión y esquema Bearer JWT. Los controladores describen las operaciones, parámetros, respuestas y ejemplos; los DTO de autenticación y cambio de rol incluyen metadatos de esquema.

La documentación interactiva y el JSON se sirven en:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

En [`SecurityConfig.java`](./src/main/java/com/petsalud/backendpetsalud/security/SecurityConfig.java) se permiten esas rutas sin autenticación. Las rutas de negocio `/api/**` conservan la protección JWT y los permisos por rol.

El código revisado corresponde a una aplicación backend Spring Boot con varios controladores; por sí solo no demuestra que los componentes estén desplegados como microservicios independientes. Tampoco permite identificar qué cambios se realizaron específicamente durante cada semana anterior.

## 2. Análisis de la documentación generada

Se identificaron 50 operaciones en diez controladores. Sus rutas reales son las siguientes:

| Grupo | Operaciones |
|---|---|
| Autenticación | `POST /api/auth/registro`, `POST /api/auth/login` |
| Citas | `POST /api/citas`, `GET /api/citas/{id}`, `PUT /api/citas/{id}/estado`, `DELETE /api/citas/{id}`, `GET /api/citas/mascota/{mascotaId}`, `GET /api/citas/veterinario/{veterinarioId}`, `GET /api/citas/entre-fechas` |
| Mascotas | `POST /api/mascotas/propietario/{propietarioId}`, `GET /api/mascotas/{id}`, `PUT /api/mascotas/{id}`, `DELETE /api/mascotas/{id}`, `GET /api/mascotas/propietario/{propietarioId}` |
| Expedientes médicos | `POST /api/expedientes`, `GET /api/expedientes/{id}`, `GET /api/expedientes/mascota/{mascotaId}`, `DELETE /api/expedientes/{id}` |
| Usuarios | `GET /api/usuarios`, `GET /api/usuarios/{id}`, `PUT /api/usuarios/{id}`, `DELETE /api/usuarios/{id}`, `PUT /api/usuarios/{id}/rol` |
| Productos | `POST /api/productos`, `GET /api/productos`, `GET /api/productos/{id}`, `PUT /api/productos/{id}`, `DELETE /api/productos/{id}`, `GET /api/productos/categoria`, `GET /api/productos/stock-bajo` |
| Proveedores | `POST /api/proveedores`, `GET /api/proveedores`, `GET /api/proveedores/{id}`, `PUT /api/proveedores/{id}/productos/{productoId}`, `GET /api/proveedores/{id}/productos`, `DELETE /api/proveedores/{id}` |
| Ventas | `POST /api/ventas`, `GET /api/ventas`, `GET /api/ventas/{id}`, `GET /api/ventas/usuario/{usuarioId}` |
| Notificaciones | `POST /api/notificaciones/usuario/{usuarioId}`, `GET /api/notificaciones/{id}`, `GET /api/notificaciones/usuario/{usuarioId}`, `GET /api/notificaciones/usuario/{usuarioId}/no-leidas`, `PUT /api/notificaciones/{id}/leida`, `DELETE /api/notificaciones/{id}` |
| Recompensas | `POST /api/recompensas/usuario/{usuarioId}`, `GET /api/recompensas/{id}`, `GET /api/recompensas/usuario/{usuarioId}`, `DELETE /api/recompensas/{id}` |

Las operaciones que usan query parameters incluyen `POST /api/citas` (`mascotaId`, `veterinarioId`, `fechaHora`, `motivo`), `PUT /api/citas/{id}/estado` (`estado`), `GET /api/citas/entre-fechas` (`inicio`, `fin`), `POST /api/expedientes` (`mascotaId`, `veterinarioId`), `GET /api/productos/categoria` (`categoria`), `GET /api/productos/stock-bajo` (`cantidad`) y `POST /api/ventas` (`usuarioId`). La venta además recibe una lista de identificadores de productos en el cuerpo.

Las anotaciones OpenAPI incluyen resúmenes y descripciones, parámetros con ejemplos, respuestas de éxito y error, ejemplos de cuerpos JSON, agrupación por etiquetas y el requisito JWT en las operaciones protegidas. Los DTO documentan credenciales, registro, respuesta de autenticación, perfil público y cambio de rol. La definición de OpenAPI infiere los esquemas de respuesta a partir de los tipos declarados por los controladores.

### Diferencias y problemas detectados

- Los ejemplos de rutas del formato son ilustrativos y no coinciden siempre con el código: el backend usa rutas plurales como `/api/citas` y `/api/mascotas`; la actualización de mascota es `PUT`, no `PATCH`.
- Swagger/OpenAPI también debía poder atravesar Spring Security, cuya política final deniega otras rutas por defecto. Se incorporó una regla pública específica para Swagger UI y `/v3/api-docs`, sin abrir las rutas de negocio.
- El rol `VETERINARIO` ya forma parte de [`Rol.java`](./src/main/java/com/petsalud/backendpetsalud/entity/Rol.java), puede asignarse desde la operación administrativa de cambio de rol y se usa para validar quién puede quedar asignado a una cita. Las pruebas cubren la asignación y el acceso veterinario a expedientes médicos.
- El handler [`GlobalExceptionHandler.java`](./src/main/java/com/petsalud/backendpetsalud/exception/GlobalExceptionHandler.java) produce errores JSON mediante un `Map`; una mejora futura sería declarar un DTO reutilizable para que el esquema de error también quede explícito en OpenAPI.

La documentación añadió anotaciones y ejemplos a las operaciones y DTO. En una actualización posterior también se incorporó `VETERINARIO` al enum del dominio y se ajustó la asignación de citas para aceptar únicamente usuarios con ese rol. Para instalaciones existentes, el README describe cómo convertir una columna MySQL `ENUM` a `VARCHAR` y advierte que no se deben cambiar automáticamente todas las cuentas `EMPLEADO` a `VETERINARIO`.

## 3. Evidencia de ejecución y validación disponible en el proyecto

La prueba [`BackendpetsaludApplicationTests.java`](./src/test/java/com/petsalud/backendpetsalud/BackendpetsaludApplicationTests.java) utiliza `MockMvc` y comprueba que:

- `GET /v3/api-docs` devuelve HTTP 200 y contiene el título, una operación de login, el esquema Bearer y operaciones protegidas documentadas.
- `GET /swagger-ui.html` redirige a la interfaz de Swagger.

La colección [`PetSalud-JWT.postman_collection.json`](./PetSalud-JWT.postman_collection.json) cubre algunos flujos JWT y solicitudes de ejemplo. En la última ejecución de `.\mvnw.cmd clean verify`, la suite terminó con 119 pruebas, sin fallos ni errores.

El repositorio expone el JSON en `/v3/api-docs`, pero no se encontró un archivo exportado `openapi.json` en la raíz. Tampoco hay capturas de Swagger UI ni evidencia guardada de importar esa especificación en Postman. Por tanto, esas acciones no se presentan aquí como realizadas. El README explica cómo exportar el JSON con `Invoke-WebRequest` e importarlo en Postman.

## 4. Reflexión técnica y mantenimiento

OpenAPI hace visible el contrato de la API junto a las rutas que lo implementan: consumidores pueden consultar métodos, parámetros, ejemplos, respuestas y autenticación sin deducirlos únicamente del código. La integración con Springdoc reduce la necesidad de mantener una especificación independiente, pero requiere actualizar las anotaciones cada vez que cambian rutas, permisos o modelos.

Para mantenerla alineada con el backend, se recomienda:

1. Actualizar las anotaciones del controlador y los esquemas DTO en el mismo cambio que modifica una ruta o su contrato.
2. Mantener pruebas automatizadas que consulten `/v3/api-docs` y comprueben metadatos esenciales.
3. Generar e importar el JSON en Postman cuando se cambien los contratos, y conservar esa validación como evidencia de entrega.
4. Revisar que los roles y respuestas documentados coincidan con los enums, la configuración de seguridad y el comportamiento real.

Las etiquetas, ejemplos y el esquema Bearer configurado facilitan la exploración de la API desde Swagger UI. La experiencia puede mejorar aún más con DTO de entrada/salida específicos y esquemas reutilizables para errores.

## 5. Recomendaciones para futuras versiones

- Mantener sincronizados los roles del enum, los permisos de Spring Security, la validación de citas y la documentación OpenAPI.
- Definir DTO de solicitud en lugar de aceptar entidades JPA directamente cuando corresponda, y documentar sus campos y restricciones.
- Añadir un esquema común para errores JSON y enlazarlo a las respuestas 400, 401 y 403.
- Completar ejemplos de respuesta y validar mediante pruebas las rutas, roles y códigos documentados.
- Adjuntar a la entrega las capturas requeridas y una copia de `openapi.json` exportada desde el servidor; este informe y el código no sustituyen esa evidencia.

## Información que el repositorio no permite completar

El nombre del estudiante, carrera, profesor, fecha de entrega y experiencias personales deben ser completados por quien presenta el trabajo. Las capturas, la prueba manual desde Swagger UI y la importación efectiva del JSON en Postman requieren ejecutarse y registrarse; no se pueden afirmar basándose solo en los archivos del proyecto.
