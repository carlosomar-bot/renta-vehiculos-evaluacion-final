package com.renta.api.controller;

import com.renta.api.entity.Cliente;
import com.renta.api.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class ClienteController {

    private final ClienteRepository clienteRepository;

    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public List<Cliente> listarClientes(@RequestParam(required = false) String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            return clienteRepository.findByNombreCompletoContainingIgnoreCase(nombre.trim());
        }
        return clienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerCliente(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Cliente no encontrado con id " + id)));
    }

    @PostMapping
    public ResponseEntity<?> crearCliente(@RequestBody Cliente cliente) {
        if (cliente.getNombreCompleto() == null || cliente.getNombreCompleto().isBlank()
                || cliente.getDireccion() == null || cliente.getDireccion().isBlank()
                || cliente.getFechaNacimiento() == null
                || cliente.getTelefono() == null || cliente.getTelefono().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "nombreCompleto, direccion, fechaNacimiento y telefono son obligatorios"));
        }
        cliente.setId(null);
        Cliente guardado = clienteRepository.save(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCliente(@PathVariable Long id, @RequestBody Cliente datosCliente) {
        return clienteRepository.findById(id)
                .<ResponseEntity<?>>map(existente -> {
                    if (datosCliente.getNombreCompleto() != null && !datosCliente.getNombreCompleto().isBlank()) {
                        existente.setNombreCompleto(datosCliente.getNombreCompleto().trim());
                    }
                    if (datosCliente.getDireccion() != null && !datosCliente.getDireccion().isBlank()) {
                        existente.setDireccion(datosCliente.getDireccion().trim());
                    }
                    if (datosCliente.getFechaNacimiento() != null) {
                        existente.setFechaNacimiento(datosCliente.getFechaNacimiento());
                    }
                    if (datosCliente.getTelefono() != null && !datosCliente.getTelefono().isBlank()) {
                        existente.setTelefono(datosCliente.getTelefono().trim());
                    }
                    return ResponseEntity.ok(clienteRepository.save(existente));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Cliente no encontrado con id " + id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarCliente(@PathVariable Long id) {
        if (!clienteRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Cliente no encontrado con id " + id));
        }
        clienteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}