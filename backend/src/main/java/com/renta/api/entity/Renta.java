package com.renta.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rentals")
public class Renta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Empleado empleado;

    @Column(name = "start_date", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "expected_return_date", nullable = false)
    private LocalDate fechaDevolucionEstimada;

    @Column(name = "actual_return_date")
    private LocalDate fechaDevolucionReal;

    @Column(name = "initial_vehicle_status", nullable = false, length = 20)
    private String estadoInicialVehiculo;

    @Column(name = "final_vehicle_status", length = 20)
    private String estadoFinalVehiculo;

    @Column(name = "return_notes", length = 255)
    private String notasDevolucion;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @Column(name = "status", nullable = false, length = 20)
    private String estado = "ACTIVE";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @PrePersist
    protected void onCreate() {
        if (this.estado == null) {
            this.estado = "ACTIVE";
        }
        if (this.creadoEn == null) {
            this.creadoEn = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Vehicle getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehicle vehiculo) { this.vehiculo = vehiculo; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaDevolucionEstimada() { return fechaDevolucionEstimada; }
    public void setFechaDevolucionEstimada(LocalDate fechaDevolucionEstimada) { this.fechaDevolucionEstimada = fechaDevolucionEstimada; }
    public LocalDate getFechaDevolucionReal() { return fechaDevolucionReal; }
    public void setFechaDevolucionReal(LocalDate fechaDevolucionReal) { this.fechaDevolucionReal = fechaDevolucionReal; }
    public String getEstadoInicialVehiculo() { return estadoInicialVehiculo; }
    public void setEstadoInicialVehiculo(String estadoInicialVehiculo) { this.estadoInicialVehiculo = estadoInicialVehiculo; }
    public String getEstadoFinalVehiculo() { return estadoFinalVehiculo; }
    public void setEstadoFinalVehiculo(String estadoFinalVehiculo) { this.estadoFinalVehiculo = estadoFinalVehiculo; }
    public String getNotasDevolucion() { return notasDevolucion; }
    public void setNotasDevolucion(String notasDevolucion) { this.notasDevolucion = notasDevolucion; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}