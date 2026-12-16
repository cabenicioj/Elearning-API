# Plataforma E-Learning — API RESTful

Backend desarrollado en Java y Spring Boot para la gestión integral de una plataforma educativa online. Implementa una arquitectura RESTful en capas con autenticación y autorización basada en JWT por roles, persistencia relacional en PostgreSQL (Supabase) y reglas de negocio automatizadas para inscripciones, descuentos y liquidación de ingresos.

> Proyecto desarrollado en el marco de la cátedra Programación Multiplataforma (UNNOBA — 2026).

---

## Tecnologías y Herramientas

* Lenguaje: Java (JDK 17+)
* Framework: Spring Boot 4.1 (Spring Web MVC, Spring Data JPA / Hibernate)
* Base de Datos: PostgreSQL (alojada en Supabase)
* Seguridad:
  * Auth0 Java JWT (4.4.0): Generación y validación de tokens firmados con algoritmo `HMAC512` y *claims* específicos por rol.
  * Password4j (1.8.2): Hashing criptográfico de contraseñas mediante `Bcrypt`.
* Gestión de Dependencias y Build: Apache Maven
* Pruebas: Colecciones de Postman

---

## Arquitectura del Proyecto

El sistema sigue una separación estricta de responsabilidades organizada bajo el paquete `ar.edu.unnoba.pm2026.courses`:

```text
├── postman/                  # Colecciones de prueba para endpoints
├── pom.xml                   # Dependencias y configuración de Maven
└── src/main/
    ├── java/ar/edu/unnoba/pm2026/courses/
    │   ├── dto/              # Data Transfer Objects implementados con Java Records
    │   ├── model/            # Entidades JPA (Student, Instructor, Administrator, Course, Enrollment, ApprovalRequest) y Enums
    │   ├── repository/       # Interfaces Spring Data JPA con consultas derivadas
    │   ├── resource/         # Controladores REST (@RestController) y manejo de códigos HTTP
    │   ├── service/          # Interfaces e implementaciones de la lógica de negocio
    │   ├── util/             # Utilidades de seguridad (JwtTokenUtil, PasswordEncoder)
    │   └── TpApplication.java
    └── resources/
        └── application.properties
```

---

## Funcionalidades y Reglas de Negocio

* Control de Acceso por Roles (RBAC con JWT): Flujos independientes de registro, login y autorización para Administradores, Instructores y Estudiantes, validando tanto la firma del token como el rol incluido en su payload.
* Ciclo de Vida y Moderación de Cursos:
  * Los instructores crean, editan y eliminan cursos en estado borrador (`DRAFT`) dentro de sus especialidades habilitadas (`PROGRAMMING`, `DESIGN`, `MARKETING`, `LANGUAGES`, `BUSINESS`).
  * Al solicitar publicación, el curso pasa a `PENDING_APPROVAL` mediante una entidad `ApprovalRequest`, quedando sujeto a aprobación (`PUBLISHED`) o rechazo (`DRAFT` con observaciones) por parte de un administrador.
* Inscripciones y Descuento por Fidelidad:
  * Validación automática de estado publicado, fecha de inicio vigente, cupo máximo disponible y prevención de inscripciones duplicadas.
  * Beneficio de fidelidad: Si un estudiante se inscribe a más de un curso de la misma especialidad dentro del mismo mes, el sistema aplica automáticamente un 25% de descuento sobre el precio base.
* Liquidación de Ingresos y Reportes:
  * Cálculo automático de ganancias para instructores equivalente al 65% del precio base por inscripción.
  * Reportes administrativos de recaudación global, facturación por curso y detalle de inscripciones filtrables por rango de fechas (`fromDate` / `toDate`).

---

## Endpoints Principales

### Autenticación y Registro (Públicos)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `POST` | `/students` | Registro de nuevo estudiante (valida unicidad de email y DNI) |
| `POST` | `/students/auth` | Autenticación de estudiante y emisión de Bearer Token JWT |
| `POST` | `/instructor` | Registro de nuevo instructor con lista de especialidades |
| `POST` | `/instructor/auth` | Autenticación de instructor y emisión de Bearer Token JWT |
| `POST` | `/admin/auth` | Autenticación de administrador y emisión de Bearer Token JWT |

### Estudiantes (`Authorization: Bearer <JWT Student>`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/student/courses/available` | Lista cursos publicados con cupo, fecha vigente y precio aplicable |
| `GET` | `/student/courses/{id}` | Detalle de un curso publicado, cupos disponibles y descuento aplicable |
| `POST` | `/student/enrollments` | Inscripción a un curso con cálculo automático de precio final |
| `GET` | `/students/enrollments` | Historial cronológico descendente de cursos inscriptos |

### Instructores (`Authorization: Bearer <JWT Instructor>`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/instructor/courses` | Lista los cursos creados por el instructor autenticado |
| `GET` | `/instructor/courses/{courseId}` | Detalle completo y cantidad de inscriptos de un curso propio |
| `POST` | `/instructor/courses` | Crea un nuevo curso en estado `DRAFT` |
| `PUT` | `/instructor/courses/{courseId}` | Edita un curso propio mientras permanezca en estado `DRAFT` |
| `DELETE` | `/instructor/courses/{courseId}` | Elimina un curso propio en estado `DRAFT` |
| `POST` | `/instructor/courses/{courseId}/approval-request` | Envía un curso a revisión administrativa (`PENDING_APPROVAL`) |
| `GET` | `/instructor/earnings` | Reporte de inscriptos y ganancias acumuladas (65% por inscripción) |

### Administradores (`Authorization: Bearer <JWT Admin>`)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `POST` / `GET` / `DELETE` | `/admin/accounts` (`/{id}`) | Alta, listado y baja de cuentas administrativas (impide auto-eliminación) |
| `GET` / `PUT` | `/admin/approval-requests` (`/{id}`) | Consulta y resolución (`APPROVED` / `REJECTED`) de cursos pendientes |
| `GET` | `/admin/courses` (`/{id}`, `/{id}/students`) | Supervisión global de cursos publicados y nómina de inscriptos |
| `GET` | `/admin/instructors` (`/{id}`, `/courses`) | Consulta de instructores registrados y estado de sus cursos |
| `GET` | `/admin/students` (`/{id}`, `/{id}/courses`) | Consulta de estudiantes registrados y su historial académico |
| `GET` | `/admin/reports/revenue` | Reporte de recaudación global en un rango de fechas (`fromDate`, `toDate`) |
| `GET` | `/admin/reports/courses-revenue` | Reporte de facturación e inscriptos desglosado por curso |
| `GET` | `/admin/reports/enrollments` | Detalle de inscripciones con precio base y precio final aplicado |

---

## Instalación y Ejecución Local

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/cabenicioj/Elearning-API.git
   cd Elearning-API
   ```

2. **Configurar variables de entorno / propiedades:**
   Completar el archivo `src/main/resources/application.properties` con las credenciales de tu instancia de PostgreSQL (o Supabase) y una clave secreta para firmar los tokens JWT:
   ```properties
   spring.datasource.url=jdbc:postgresql://<HOST>:5432/postgres
   spring.datasource.username=
   spring.datasource.password=
   spring.datasource.driver-class-name=org.postgresql.Driver
   spring.jpa.hibernate.ddl-auto=update
   jwt.secret=
   ```

3. **Ejecutar la aplicación con Maven:**
   ```bash
   ./mvnw spring-boot:run
   ```
   El servidor iniciará por defecto en `http://localhost:8080`.

4. **Probar los endpoints:**
   Importar la colección ubicada en la carpeta `/postman` dentro de Postman para ejecutar los flujos de autenticación y pruebas sobre cada rol.