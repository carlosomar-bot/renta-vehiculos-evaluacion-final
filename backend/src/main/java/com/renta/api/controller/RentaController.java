package com.renta.api.controller;

import com.renta.api.entity.Cliente;
import com.renta.api.entity.Empleado;
import com.renta.api.entity.Renta;
import com.renta.api.entity.Vehicle;
import com.renta.api.repository.ClienteRepository;
import com.renta.api.repository.EmpleadoRepository;
import com.renta.api.repository.RentaRepository;
import com.renta.api.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
@CrossOrigin(origins = "*")
public class RentaController {

    private final RentaRepository rentaRepository;
    private final ClienteRepository clienteRepository;
    private final VehicleRepository vehicleRepository;
    private final EmpleadoRepository empleadoRepository;

    public RentaController(
            RentaRepository rentaRepository,
            ClienteRepository clienteRepository,
            VehicleRepository vehicleRepository,
            EmpleadoRepository empleadoRepository) {
        this.rentaRepository = rentaRepository;
        this.clienteRepository = clienteRepository;
        this.vehicleRepository = vehicleRepository;
        this.empleadoRepository = empleadoRepository;
    }

    @GetMapping
    public List<Renta> listarRentas(@RequestParam(required = false) String estado) {
        if (estado != null && !estado.isBlank()) {
            return rentaRepository.findByEstadoOrderByFechaInicioDesc(estado.trim().toUpperCase());
        }
        return rentaRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> crearRenta(@RequestBody Map<String, Object> payload, Authentication authentication) {
        if (payload.get("clienteId") == null || payload.get("vehiculoId") == null
                || payload.get("fechaInicio") == null || payload.get("fechaDevolucionEstimada") == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "clienteId, vehiculoId, fechaInicio y fechaDevolucionEstimada son obligatorios"));
        }

        Long clienteId = Long.valueOf(payload.get("clienteId").toString());
        Long vehiculoId = Long.valueOf(payload.get("vehiculoId").toString());
        LocalDate fechaInicio = LocalDate.parse(payload.get("fechaInicio").toString());
        LocalDate fechaDevolucionEstimada = LocalDate.parse(payload.get("fechaDevolucionEstimada").toString());

        if (fechaDevolucionEstimada.isBefore(fechaInicio)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "La fecha de devolucion estimada no puede ser anterior a la fecha de inicio"));
        }

        Cliente cliente = clienteRepository.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Cliente no encontrado con id " + clienteId));
        }

        Vehicle vehiculo = vehicleRepository.findById(vehiculoId).orElse(null);
        if (vehiculo == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Vehiculo no encontrado con id " + vehiculoId));
        }

        if (!"AVAILABLE".equalsIgnoreCase(vehiculo.getStatus())
                || Boolean.TRUE.equals(vehiculo.getHasMechanicalFault())
                || rentaRepository.existsByVehiculoIdAndEstado(vehiculo.getId(), "ACTIVE")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "El vehiculo no esta disponible para renta"));
        }

        String numeroEmpleado = authentication != null ? authentication.getName() : "EMP-001";
        Empleado empleado = empleadoRepository.findByNumeroEmpleado(numeroEmpleado)
                .orElseGet(() -> empleadoRepository.findAll().stream().findFirst().orElse(null));

        if (empleado == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "No existe un empleado registrado para asociar a la renta"));
        }

        long dias = Math.max(1, ChronoUnit.DAYS.between(fechaInicio, fechaDevolucionEstimada));
        BigDecimal tarifaDiaria = vehiculo.getDailyRate() != null ? vehiculo.getDailyRate() : BigDecimal.ZERO;
        BigDecimal montoTotal = tarifaDiaria.multiply(BigDecimal.valueOf(dias));

        Renta renta = new Renta();
        renta.setCliente(cliente);
        renta.setVehiculo(vehiculo);
        renta.setEmpleado(empleado);
        renta.setFechaInicio(fechaInicio);
        renta.setFechaDevolucionEstimada(fechaDevolucionEstimada);
        renta.setEstadoInicialVehiculo(vehiculo.getStatus());
        renta.setMontoTotal(montoTotal);
        renta.setEstado("ACTIVE");

        vehiculo.setStatus("RENTED");
        vehicleRepository.save(vehiculo);

        Renta guardada = rentaRepository.save(renta);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PostMapping("/{id}/devolucion")
    public ResponseEntity<?> registrarDevolucion(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Renta renta = rentaRepository.findById(id).orElse(null);
        if (renta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Renta no encontrada con id " + id));
        }

        if (!"ACTIVE".equalsIgnoreCase(renta.getEstado())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "La renta ya fue cerrada previamente"));
        }

        LocalDate fechaReal = payload.get("fechaDevolucionReal") != null
                ? LocalDate.parse(payload.get("fechaDevolucionReal").toString())
                : LocalDate.now();
        boolean tieneFalla = payload.get("tieneFallaMecanica") != null
                && Boolean.parseBoolean(payload.get("tieneFallaMecanica").toString());
        String notas = payload.get("notasDevolucion") != null
                ? payload.get("notasDevolucion").toString().trim()
                : null;

        Vehicle vehiculo = renta.getVehiculo();
        vehiculo.setHasMechanicalFault(tieneFalla);
        if (tieneFalla) {
            vehiculo.setStatus("MAINTENANCE");
            vehiculo.setFaultNotes(notas != null && !notas.isBlank() ? notas : "Falla reportada en devolucion");
        } else {
            vehiculo.setStatus("AVAILABLE");
            vehiculo.setFaultNotes(null);
        }
        vehicleRepository.save(vehiculo);

        long diasReales = Math.max(1, ChronoUnit.DAYS.between(renta.getFechaInicio(), fechaReal));
        BigDecimal tarifaDiaria = vehiculo.getDailyRate() != null ? vehiculo.getDailyRate() : BigDecimal.ZERO;
        renta.setFechaDevolucionReal(fechaReal);
        renta.setEstadoFinalVehiculo(vehiculo.getStatus());
        renta.setNotasDevolucion(notas);
        renta.setMontoTotal(tarifaDiaria.multiply(BigDecimal.valueOf(diasReales)));
        renta.setEstado("COMPLETED");

        Renta actualizada = rentaRepository.save(renta);
        return ResponseEntity.ok(actualizada);
    }

    @GetMapping("/reportes/resumen")
    public ResponseEntity<?> obtenerReporteBasico() {
        List<Renta> todas = rentaRepository.findAll();
        long activas = todas.stream().filter(r -> "ACTIVE".equalsIgnoreCase(r.getEstado())).count();
        long completadas = todas.stream().filter(r -> "COMPLETED".equalsIgnoreCase(r.getEstado())).count();
        BigDecimal ingresosTotales = todas.stream()
                .map(r -> r.getMontoTotal() != null ? r.getMontoTotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ResponseEntity.ok(Map.of(
                "totalRentas", todas.size(),
                "rentasActivas", activas,
                "rentasRealizadas", completadas,
                "ingresosAcumulados", ingresosTotales
        ));
    }
}