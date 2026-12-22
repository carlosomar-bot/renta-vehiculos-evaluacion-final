package com.renta.api.controller;

import com.renta.api.entity.Empleado;
import com.renta.api.repository.EmpleadoRepository;
import com.renta.api.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(
            EmpleadoRepository empleadoRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String numeroEmpleado = credenciales.get("numeroEmpleado");
        String contrasena = credenciales.get("contrasena");

        if (numeroEmpleado == null || numeroEmpleado.isBlank() || contrasena == null || contrasena.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Debe proporcionar numeroEmpleado y contrasena"));
        }

        Optional<Empleado> optionalEmpleado = empleadoRepository.findByNumeroEmpleado(numeroEmpleado.trim());
        if (optionalEmpleado.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        }

        Empleado empleado = optionalEmpleado.get();
        if (Boolean.FALSE.equals(empleado.getActivo()) || !passwordEncoder.matches(contrasena, empleado.getContrasenaHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        }

        String rol = empleado.getRol() != null ? empleado.getRol() : "EMPLOYEE";
        String token = jwtUtil.generarToken(empleado.getNumeroEmpleado(), rol);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "tipo", "Bearer",
                "numeroEmpleado", empleado.getNumeroEmpleado(),
                "nombreCompleto", empleado.getNombreCompleto(),
                "rol", rol
        ));
    }
}