# Sistema Web de Renta de Vehículos

Evaluación Final del Bloque 6 — Academia Integral de Desarrollo de Software (Python y Java) de Axity / CPFIA.

**Alumno / Identificación:** A13_Carlos Omar Gonzalez

## Descripción

Sistema web para la gestión de renta de vehículos que contempla:
- Clientes
- Vehículos (categorías y estado / fallas)
- Rentas y devoluciones
- Reportes básicos
- Autenticación JWT con rol único EMPLOYEE

## Stack Tecnológico

- **Base de datos:** PostgreSQL 17 (con Docker Compose)
- **Backend:** Java 21, Maven 3.6.3+, Spring Boot 4.2.0
- **Frontend:** Angular 22, Node.js 24 LTS

## Estructura del Repositorio

- database/ — Scripts SQL (DDL y DML) y compose.yaml
- backend/ — API REST en Java / Spring Boot (Maven)
- frontend/ — Aplicación web en Angular
- docs/ — Documentación técnica previa y guía de pruebas

## Ejecución y Pruebas

### 1. Base de datos (PostgreSQL 17 con Docker Compose)

1. Abrir Docker Desktop y esperar a que el motor esté activo.
2. Desde la raíz del proyecto, levantar el contenedor: docker compose -f .\database\compose.yaml up -d
3. Verificar conexión: docker compose -f .\database\compose.yaml exec -T postgres pg_isready -U postgres -d postgres

### 2. Backend (Spring Boot)

1. Entrar a la carpeta backend: cd backend
2. Verificar application.properties (jdbc:postgresql://localhost:5432/postgres, usuario postgres, ddl-auto=validate).
3. Ejecutar en http://localhost:8080: mvn spring-boot:run

### 3. Pruebas de endpoints verificados

- GET http://localhost:8080/api/categories devuelve ECONOMICO, SEDAN y SUV con tarifas diarias.
- GET http://localhost:8080/api/vehicles devuelve vehículos registrados (Nissan Versa 2023 disponible y Kia Soul 2022 en mantenimiento).

### Estado actual y pendientes

- Funcional y verificado: PostgreSQL 17 en Docker Compose, conexión Spring Boot 4.2.0 y endpoints GET de categorías y vehículos.
- Pendiente de implementar: operaciones POST/PUT/DELETE, gestión de clientes, rentas y devoluciones, reportes básicos, autenticación JWT con rol EMPLOYEE, pruebas unitarias y frontend en Angular.
