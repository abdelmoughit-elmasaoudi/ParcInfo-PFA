package com.parc.informatique.controller;

import com.parc.informatique.dto.*;
import com.parc.informatique.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.parc.informatique.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final UserRepository userRepository;

    @GetMapping
    public List<AssignmentResponse> findAll(
            @RequestParam(required = false) String status) {
        if (status != null) return assignmentService.findByStatus(status);
        return assignmentService.findAll();
    }

    @GetMapping("/{id}")
    public AssignmentResponse findById(@PathVariable Long id) {
        return assignmentService.findById(id);
    }

    @PostMapping
    public AssignmentResponse create(@Valid @RequestBody AssignmentRequest request,
                                     Authentication auth) {
        return assignmentService.create(request, resolveUserId(auth));
    }

    @PostMapping("/{id}/return")
    public AssignmentResponse returnEquipment(@PathVariable Long id, Authentication auth) {
        return assignmentService.returnEquipment(id, resolveUserId(auth));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        assignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long resolveUserId(Authentication auth) {
        if (auth == null) return null;
        String email = ((UserDetails) auth.getPrincipal()).getUsername();
        return userRepository.findByEmail(email).map(u -> u.getId()).orElse(null);
    }
}
