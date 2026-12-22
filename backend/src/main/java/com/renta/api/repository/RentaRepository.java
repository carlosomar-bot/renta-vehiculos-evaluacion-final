package com.renta.api.repository;

import com.renta.api.entity.Renta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RentaRepository extends JpaRepository<Renta, Long> {
    List<Renta> findByEstadoOrderByFechaInicioDesc(String estado);
    boolean existsByVehiculoIdAndEstado(Long vehiculoId, String estado);
}