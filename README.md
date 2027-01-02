# Club Jang · Gestión del Club de Taekwondo

Aplicación web full-stack para gestionar competidores, carpetas, intervenciones, evolución de la planificación y agenda sincronizada con Google Calendar.

## Stack tecnológico
- **Backend:** Java, Spring Boot 3, Spring Security (JWT), JPA/Hibernate, `RestTemplate`.
- **Frontend:** React, Vite, React Router.
- **Base de datos:** MySQL (`taekwondo_app`).
- **Integración externa:** Google Calendar API v3 (OAuth 2.0).

## Roles
- **Psicóloga (`ROLE_PSICOLOGA`):** gestión completa de competidores, carpetas, agenda con Google Calendar, intervenciones (base científica, dirigido a, cómo realizar, materiales y modificaciones) y evolución con verificaciones.
- **Maestro:** consulta las intervenciones marcadas como visibles (base científica, dirigido a y cómo realizar) y la evolución en modo lectura.

## Instalación local

### 1. Base de datos
Ejecuta `sql/schema.sql` en MySQL para crear el esquema `taekwondo_app` y todas sus tablas.

### 2. Configuración del backend
Copia `src/main/resources/application-local.properties.example` como `src/main/resources/application-local.properties` y rellena tu contraseña de MySQL, tu secreto JWT y las credenciales OAuth de Google Cloud.

### 3. Google Calendar (OAuth 2.0)
En Google Cloud Console, crea un cliente OAuth de tipo **Aplicación web** con:
- **URI de redireccionamiento autorizado:** `http://localhost:8080/api/google-calendar/callback`
- **Permiso (scope):** `https://www.googleapis.com/auth/calendar.events`

### 4. Arranque
- **Backend:** ejecuta `TaekwondoApplication` desde tu IDE o con:
  ```bash
  .\mvnw.cmd spring-boot:run
  ```
- **Frontend:**
  ```bash
  cd frontend
  npm install
  npm run dev
  ```
La interfaz estará disponible en `http://localhost:5173`.

## Build de producción
- **Frontend:** `cd frontend && npm run build` (genera `frontend/dist/`).
- **Backend:** `.\mvnw.cmd clean package -DskipTests` (genera el `.jar` en `target/`).

## Nota sobre Google Cloud en uso continuo
Mientras la aplicación esté en modo **Prueba** dentro de *Google Auth Platform → Público*, los permisos concedidos caducan cada 7 días y solo pueden conectar las cuentas añadidas como usuarios de prueba. Para uso continuo conviene publicarla y completar la verificación si se va a compartir fuera del club.