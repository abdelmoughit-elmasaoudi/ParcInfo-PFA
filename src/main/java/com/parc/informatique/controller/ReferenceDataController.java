package com.parc.informatique.controller;

import com.parc.informatique.dto.*;
import com.parc.informatique.exception.ResourceNotFoundException;
import com.parc.informatique.model.*;
import com.parc.informatique.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD for reference / lookup data:
 *  /categories, /suppliers, /services, /rooms
 */
@RestController
@RequiredArgsConstructor
public class ReferenceDataController {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ServiceRepository serviceRepository;
    private final RoomRepository roomRepository;

    // ══════════════════════════════════════════════════
    //  CATEGORIES
    // ══════════════════════════════════════════════════

    @GetMapping("/categories")
    public List<Category> getCategories() { return categoryRepository.findAll(); }

    @PostMapping("/categories")
    public Category createCategory(@Valid @RequestBody CategoryRequest req) {
        return categoryRepository.save(Category.builder()
                .name(req.getName()).description(req.getDescription()).build());
    }

    @PutMapping("/categories/{id}")
    public Category updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest req) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        cat.setName(req.getName());
        cat.setDescription(req.getDescription());
        return categoryRepository.save(cat);
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ══════════════════════════════════════════════════
    //  SUPPLIERS
    // ══════════════════════════════════════════════════

    @GetMapping("/suppliers")
    public List<Supplier> getSuppliers() { return supplierRepository.findAll(); }

    @PostMapping("/suppliers")
    public Supplier createSupplier(@Valid @RequestBody SupplierRequest req) {
        return supplierRepository.save(Supplier.builder()
                .name(req.getName()).phone(req.getPhone())
                .email(req.getEmail()).address(req.getAddress()).build());
    }

    @PutMapping("/suppliers/{id}")
    public Supplier updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierRequest req) {
        Supplier s = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        s.setName(req.getName()); s.setPhone(req.getPhone());
        s.setEmail(req.getEmail()); s.setAddress(req.getAddress());
        return supplierRepository.save(s);
    }

    @DeleteMapping("/suppliers/{id}")
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long id) {
        supplierRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ══════════════════════════════════════════════════
    //  SERVICES
    // ══════════════════════════════════════════════════

    @GetMapping("/services")
    public List<Service> getServices() { return serviceRepository.findAll(); }

    @PostMapping("/services")
    public Service createService(@Valid @RequestBody ServiceRequest req) {
        return serviceRepository.save(Service.builder().name(req.getName()).build());
    }

    @PutMapping("/services/{id}")
    public Service updateService(@PathVariable Long id, @Valid @RequestBody ServiceRequest req) {
        Service s = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", id));
        s.setName(req.getName());
        return serviceRepository.save(s);
    }

    @DeleteMapping("/services/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        serviceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ══════════════════════════════════════════════════
    //  ROOMS
    // ══════════════════════════════════════════════════

    @GetMapping("/rooms")
    public List<Room> getRooms() { return roomRepository.findAll(); }

    @PostMapping("/rooms")
    public Room createRoom(@Valid @RequestBody RoomRequest req) {
        return roomRepository.save(Room.builder()
                .name(req.getName()).location(req.getLocation()).build());
    }

    @PutMapping("/rooms/{id}")
    public Room updateRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest req) {
        Room r = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        r.setName(req.getName()); r.setLocation(req.getLocation());
        return roomRepository.save(r);
    }

    @DeleteMapping("/rooms/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
