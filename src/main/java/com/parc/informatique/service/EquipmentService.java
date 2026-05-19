package com.parc.informatique.service;

import com.parc.informatique.dto.*;
import com.parc.informatique.exception.ResourceNotFoundException;
import com.parc.informatique.model.*;
import com.parc.informatique.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public List<EquipmentResponse> search(String status, Long categoryId, String q) {
        return equipmentRepository.search(status, categoryId, q)
                .stream().map(this::toResponse).toList();
    }

    public List<EquipmentResponse> findAll() {
        return equipmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public EquipmentResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public EquipmentResponse create(EquipmentRequest req) {
        Equipment eq = buildFrom(new Equipment(), req);
        return toResponse(equipmentRepository.save(eq));
    }

    @Transactional
    public EquipmentResponse update(Long id, EquipmentRequest req) {
        Equipment eq = buildFrom(getOrThrow(id), req);
        return toResponse(equipmentRepository.save(eq));
    }

    @Transactional
    public void delete(Long id) {
        equipmentRepository.delete(getOrThrow(id));
    }

    // ── helpers ──────────────────────────────────────────────

    Equipment getOrThrow(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment", id));
    }

    private Equipment buildFrom(Equipment eq, EquipmentRequest req) {
        eq.setInventoryCode(req.getInventoryCode());
        eq.setSerialNumber(req.getSerialNumber());
        eq.setBrand(req.getBrand());
        eq.setModel(req.getModel());
        eq.setPurchaseDate(req.getPurchaseDate());
        eq.setWarrantyDate(req.getWarrantyDate());
        eq.setStatus(req.getStatus() != null ? req.getStatus() : "AVAILABLE");
        eq.setConditionState(req.getConditionState());
        eq.setComment(req.getComment());

        if (req.getCategoryId() != null) {
            eq.setCategory(categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", req.getCategoryId())));
        }
        if (req.getSupplierId() != null) {
            eq.setSupplier(supplierRepository.findById(req.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier", req.getSupplierId())));
        }
        return eq;
    }

    public EquipmentResponse toResponse(Equipment e) {
        return EquipmentResponse.builder()
                .id(e.getId())
                .inventoryCode(e.getInventoryCode())
                .serialNumber(e.getSerialNumber())
                .brand(e.getBrand())
                .model(e.getModel())
                .purchaseDate(e.getPurchaseDate())
                .warrantyDate(e.getWarrantyDate())
                .status(e.getStatus())
                .conditionState(e.getConditionState())
                .comment(e.getComment())
                .categoryId(e.getCategory() != null ? e.getCategory().getId() : null)
                .categoryName(e.getCategory() != null ? e.getCategory().getName() : null)
                .supplierId(e.getSupplier() != null ? e.getSupplier().getId() : null)
                .supplierName(e.getSupplier() != null ? e.getSupplier().getName() : null)
                .build();
    }
}
