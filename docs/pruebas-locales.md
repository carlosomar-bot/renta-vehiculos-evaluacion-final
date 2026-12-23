# Guía de pruebas locales (Evaluación Final Bloque 6)

- Base de datos: PostgreSQL 17 vía `database/compose.yaml`
- Backend: Spring Boot 4.2.0 (`http://localhost:8082`)
- Frontend: Angular (`http://localhost:4200/login`)

## Verificación actual
1. Compilación frontend: `npx.cmd --prefix .\frontend ng build` (sin errores).
2. Vista de login: `http://localhost:4200/login` con `EMP-001`.
3. Pendiente: confirmar credenciales/hash en entorno local, cerrar flujos restantes y alinear `README.md`.
