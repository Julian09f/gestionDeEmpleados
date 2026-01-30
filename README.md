# Sistema de Gestión de Empleados - Cidenet S.A.S.

Sistema web para registrar, consultar y administrar la información de empleados de Cidenet S.A.S.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.2-green)
![React](https://img.shields.io/badge/React-18.2-blue)
![Vite](https://img.shields.io/badge/Vite-5.0-purple)

## 📋 Características

- ✅ **Registro de empleados** con validaciones completas
- ✅ **Consulta paginada** (10 empleados por página) con múltiples filtros
- ✅ **Edición de empleados** con regeneración automática de correo
- ✅ **Eliminación** con confirmación del sistema
- ✅ **Generación automática de correo electrónico** único
- ✅ **Validaciones en frontend y backend**
- ✅ **API REST** documentada
- ✅ **Interfaz moderna** con diseño premium (dark theme, glassmorphism)
- ✅ **Logging** de operaciones
- ✅ **Pruebas unitarias**

## 🏗️ Arquitectura

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│    Frontend     │────▶│    Backend      │────▶│   Base de Datos │
│  React + Vite   │     │  Spring Boot    │     │       H2        │
│   Puerto: 5173  │     │   Puerto: 8080  │     │   (Embebida)    │
└─────────────────┘     └─────────────────┘     └─────────────────┘
```

## 🛠️ Tecnologías

### Backend
- Java 17
- Spring Boot 3.2.2
- Spring Data JPA
- Spring Validation
- H2 Database (embebida)
- Lombok
- JUnit 5 + Mockito

### Frontend
- React 18
- Vite 5
- React Router DOM
- Axios
- React Toastify

## 📦 Requisitos Previos

- **Java 17** o superior
- **Maven 3.8** o superior
- **Node.js 18** o superior (con npm)

## 🚀 Instalación y Ejecución

### Opción 1: Automática (Recomendada) 👍

Este proyecto incluye un script mágico que configura todo por ti (Java, Base de datos, Backend y Frontend).

1.  Ve a la carpeta raíz del proyecto.
2.  Haz doble clic en el archivo **`run.bat`**.
3.  Espera a que se abran las ventanas y el navegador.

¡Listo! La aplicación se abrirá automáticamente en `http://localhost:5173`.

---

### Opción 2: Manual

Si prefieres ejecutar comando por comando, sigue estos pasos:

#### 1. Iniciar el Backend (Spring Boot)

El backend detectará y configurará Java 17 automáticamente si no lo tienes.

```bash
cd backend
.\mvnw.cmd spring-boot:run
```

*El servidor iniciará en el puerto 8080.*

> **🗄️ Acceso a Base de Datos (H2)**
> - **Consola Web:** `http://localhost:8080/h2-console`
> - **JDBC URL:** `jdbc:h2:file:./data/employeesdb`
> - **Usuario:** `sa`
> - **Contraseña:** (dejar vacío)

Ver los datos de empleados (JSON): 
👉 http://localhost:8080/api/employees 
Aquí verás la lista de empleados que has guardado.

#### 2. Iniciar el Frontend (React)

En una nueva terminal:

```bash
cd frontend
npm install   # Solo la primera vez
npm run dev
```

*La aplicación estará disponible en `http://localhost:5173`.*

El frontend estará disponible en: `http://localhost:5173`

## 🛑 Cómo detener la aplicación

- **Si usaste `run.bat`:** Simplemente **cierra las dos ventanas negras** de terminal que se abrieron (Backend y Frontend).
- **Si lo iniciaste manualmente:** Ve a cada terminal y presiona `Ctrl + C` para detener los procesos.

## 🧪 Ejecutar Pruebas

### Backend

```bash
cd backend
mvn test
```

## 📖 API REST

### Endpoints

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/employees` | Lista empleados con paginación y filtros |
| `GET` | `/api/employees/{id}` | Obtiene un empleado por ID |
| `POST` | `/api/employees` | Crea un nuevo empleado |
| `PUT` | `/api/employees/{id}` | Actualiza un empleado |
| `DELETE` | `/api/employees/{id}` | Elimina un empleado |
| `GET` | `/api/employees/options` | Obtiene opciones para selectores |

### Parámetros de filtrado (GET /api/employees)

| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| `page` | int | Número de página (default: 0) |
| `size` | int | Tamaño de página (default: 10) |
| `primerNombre` | string | Filtrar por primer nombre |
| `otrosNombres` | string | Filtrar por otros nombres |
| `primerApellido` | string | Filtrar por primer apellido |
| `segundoApellido` | string | Filtrar por segundo apellido |
| `tipoIdentificacion` | enum | Filtrar por tipo de ID |
| `numeroIdentificacion` | string | Filtrar por número de ID |
| `paisEmpleo` | enum | Filtrar por país |
| `correoElectronico` | string | Filtrar por correo |
| `estado` | string | Filtrar por estado |

### Ejemplo de Request (Crear Empleado)

```json
POST /api/employees
Content-Type: application/json

{
  "primerApellido": "PEREZ",
  "segundoApellido": "MONTOYA",
  "primerNombre": "JUAN",
  "otrosNombres": "CARLOS",
  "paisEmpleo": "COLOMBIA",
  "tipoIdentificacion": "CEDULA_CIUDADANIA",
  "numeroIdentificacion": "123456789",
  "fechaIngreso": "2026-01-29",
  "area": "ADMINISTRACION"
}
```

### Ejemplo de Response

```json
{
  "id": 1,
  "primerApellido": "PEREZ",
  "segundoApellido": "MONTOYA",
  "primerNombre": "JUAN",
  "otrosNombres": "CARLOS",
  "paisEmpleo": "COLOMBIA",
  "paisEmpleoDisplay": "Colombia",
  "tipoIdentificacion": "CEDULA_CIUDADANIA",
  "tipoIdentificacionDisplay": "Cédula de Ciudadanía",
  "numeroIdentificacion": "123456789",
  "correoElectronico": "juan.perez@cidenet.com.co",
  "fechaIngreso": "2026-01-29",
  "area": "ADMINISTRACION",
  "areaDisplay": "Administración",
  "estado": "Activo",
  "fechaRegistro": "29/01/2026 14:30:00",
  "fechaEdicion": null
}
```

## 📁 Estructura del Proyecto

```
velvet-copernicus/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/cidenet/employees/
│       │   │   ├── EmployeesApplication.java
│       │   │   ├── config/
│       │   │   ├── controller/
│       │   │   ├── dto/
│       │   │   ├── exception/
│       │   │   ├── model/
│       │   │   ├── repository/
│       │   │   └── service/
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           └── java/com/cidenet/employees/
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.jsx
│       ├── App.jsx
│       ├── index.css
│       ├── api/
│       ├── components/
│       └── pages/
└── README.md
```

## 🎨 Capturas de Pantalla

### Lista de Empleados
- Tabla con paginación (10 por página)
- Filtros múltiples
- Acciones de editar y eliminar

### Formulario de Registro/Edición
- Validaciones en tiempo real
- Conversión automática a mayúsculas
- Visualización del correo generado

## 📝 Reglas de Negocio

### Validaciones de Campos

| Campo | Reglas |
|-------|--------|
| Primer Apellido | A-Z mayúscula, sin acentos/Ñ, máx 20, requerido |
| Segundo Apellido | A-Z mayúscula, sin acentos/Ñ, máx 20, requerido |
| Primer Nombre | A-Z mayúscula, sin acentos/Ñ, máx 20, requerido |
| Otros Nombres | A-Z mayúscula + espacios, sin acentos/Ñ, máx 50, opcional |
| País | Colombia o Estados Unidos |
| Tipo ID | Lista predefinida |
| Número ID | a-z, A-Z, 0-9, -, máx 20, único con tipo |
| Fecha Ingreso | No mayor a hoy, no menor a 1 mes |
| Área | Lista predefinida |
| Estado | Siempre "Activo", no editable |

### Generación de Correo Electrónico

- Formato: `primer_nombre.primer_apellido@dominio`
- Dominio Colombia: `cidenet.com.co`
- Dominio Estados Unidos: `cidenet.com.us`
- Si existe duplicado, se agrega secuencia: `.1`, `.2`, etc.
- Apellidos compuestos se unen: `DE LA CALLE` → `delacalle`

## 👨‍💻 Autor

Desarrollado para Cidenet S.A.S.

## 📄 Licencia

Este proyecto es privado y confidencial.
