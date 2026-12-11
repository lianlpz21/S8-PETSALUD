# PETSALUD - Desarrollo Backend II

Proyecto backend de la clínica veterinaria PETSALUD desarrollado con Spring Boot.

En la Semana 8 se incorporó documentación OpenAPI y navegación HATEOAS sobre la base trabajada en las semanas anteriores.

## Tecnologías

- Java 17
- Spring Boot 3.3.6
- Spring Data JPA
- Spring Security
- Spring HATEOAS
- springdoc-openapi / Swagger UI
- MySQL
- JUnit 5, Mockito y JaCoCo

## Funcionalidades principales

El proyecto incluye gestión de:

- Usuarios
- Mascotas
- Citas
- Expedientes médicos
- Productos
- Ventas
- Recompensas
- Notificaciones

Los controladores principales de Mascota, Cita, Expediente Médico, Producto, Venta y Recompensa están documentados con OpenAPI. Las respuestas principales incluyen enlaces HATEOAS para facilitar la navegación entre recursos relacionados.

## Swagger y OpenAPI

Con la aplicación ejecutándose se puede revisar la documentación en:

```text
http://localhost:8080/swagger-ui.html
```

El contrato OpenAPI en formato JSON está disponible en:

```text
http://localhost:8080/v3/api-docs
```

## Seguridad

Se mantiene la seguridad implementada en las etapas anteriores:

- `/api/usuarios/registro`: acceso público.
- `/api/usuarios/**`: rol `ADMIN`.
- `/api/expedientes/**`: roles `VETERINARIO` o `ADMIN`.
- `/api/citas/**`: roles `CLIENTE`, `VETERINARIO` o `ADMIN`.
- Ventas y productos requieren autenticación.
- Swagger UI y `/v3/api-docs` se permiten para poder consultar y validar la documentación.

## Pruebas

En Windows:

```powershell
.\mvnw.cmd clean test
```

Para generar también el reporte de cobertura:

```powershell
.\mvnw.cmd clean test jacoco:report
```
