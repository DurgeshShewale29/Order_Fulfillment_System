package com.orderfulfillment.service;

import com.orderfulfillment.dto.WarehouseDto;
import com.orderfulfillment.entity.Warehouse;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public List<WarehouseDto> getAllWarehouses() {
        return warehouseRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public WarehouseDto getWarehouseById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        return mapToDto(warehouse);
    }

    public WarehouseDto createWarehouse(WarehouseDto dto) {
        Warehouse warehouse = Warehouse.builder()
                .name(dto.getName())
                .location(dto.getLocation())
                .build();
        return mapToDto(warehouseRepository.save(warehouse));
    }

    public WarehouseDto updateWarehouse(Long id, WarehouseDto dto) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        warehouse.setName(dto.getName());
        warehouse.setLocation(dto.getLocation());
        return mapToDto(warehouseRepository.save(warehouse));
    }

    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        warehouseRepository.delete(warehouse);
    }

    private WarehouseDto mapToDto(Warehouse warehouse) {
        WarehouseDto dto = new WarehouseDto();
        dto.setId(warehouse.getId());
        dto.setName(warehouse.getName());
        dto.setLocation(warehouse.getLocation());
        return dto;
    }
}
