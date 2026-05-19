package com.parc.informatique.controller;

import com.parc.informatique.dto.*;
import com.parc.informatique.repository.UserRepository;
import com.parc.informatique.service.MaintenanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    private final UserRepository userRepository;

    @GetMapping
    public List<MaintenanceResponse> findAll(
            @RequestParam(required = false) String status) {
        if (status != null) return maintenanceService.findByStatus(status);
        return maintenanceService.findAll();
    }

    @GetMapping("/{id}")
    public MaintenanceResponse findById(@PathVariable Long id) {
        return maintenanceService.findById(id);
    }

    @PostMapping
    public MaintenanceResponse create(@Valid @RequestBody MaintenanceRequest request,
                                      Authentication auth) {
        return maintenanceService.create(request, resolveUserId(auth));
    }

    @PutMapping("/{id}")
    public MaintenanceResponse update(@PathVariable Long id,
                                      @Valid @RequestBody MaintenanceRequest request,
                                      Authentication auth) {
        return maintenanceService.update(id, request, resolveUserId(auth));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        maintenanceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long resolveUserId(Authentication auth) {
        if (auth == null) return null;
        String email = ((UserDetails) auth.getPrincipal()).getUsername();
        return userRepository.findByEmail(email).map(u -> u.getId()).orElse(null);
    }
}
