package com.parc.informatique.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "equipment")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_equipment")
    private Long id;

    @Column(name = "inventory_code", nullable = false, unique = true, length = 100)
    private String inventoryCode;

    @Column(name = "serial_number", unique = true, length = 100)
    private String serialNumber;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "model", length = 100)
    private String model;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "warranty_date")
    private LocalDate warrantyDate;

    /**
     * AVAILABLE | ASSIGNED | MAINTENANCE | OUT_OF_SERVICE
     */
    @Column(name = "status", nullable = false, length = 50)
    private String status = "AVAILABLE";

    @Column(name = "condition_state", length = 50)
    private String conditionState;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_category")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_supplier")
    private Supplier supplier;
}
