# Sistema Web de Renta de Vehículos

Evaluación Final del Bloque 6 — Academia Integral de Desarrollo de Software (Python y Java) de Axity / CPFIA.
**Alumno / Identificación:** A13_Carlos Omar Gonzalez

## Ejecución y Pruebas (Backend)
- Puerto activo: `http://localhost:8082`
- Login JWT: `POST /api/auth/login` con `EMP-001` (`ROLE_EMPLOYEE`)
- Endpoints verificados: `GET /api/categories`, `GET /api/vehicles`, `GET /api/customers`, `GET /api/rentals`, `POST /api/rentals`, `POST /api/rentals/{id}/devolucion`, `GET /api/rentals/reportes/resumen`

## Estado actual y pendientes
- Funcional y verificado: PostgreSQL 17, Spring Boot 4.2.0, JWT (`EMPLOYEE`), clientes, vehículos, rentas, devoluciones y reportes básicos.
- Pendiente: pruebas unitarias automatizadas e integración completa con el [frontend](https://github.com/carlosomar-bot/renta-vehiculos-evaluacion-final/tree/main/frontend) en Angular.
