package com.renta.api.controller;

import com.renta.api.entity.Vehicle;
import com.renta.api.entity.VehicleCategory;
import com.renta.api.repository.VehicleCategoryRepository;
import com.renta.api.repository.VehicleRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VehicleController {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;

    public VehicleController(VehicleRepository vehicleRepository, VehicleCategoryRepository categoryRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/vehicles")
    public List<Vehicle> getVehicles() {
        return vehicleRepository.findAll();
    }

    @GetMapping("/categories")
    public List<VehicleCategory> getCategories() {
        return categoryRepository.findAll();
    }
}