package com.vsiaf.api.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "responsables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Responsable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 25)
    private String codigoResponsable;

    @Column(nullable = false, unique = true, length = 25)
    private String ci;

    @Column(length = 15)
    private String expedido; // Ej: LPZ, PTS, CBBA, SCZ

    @Column(nullable = false, length = 150)
    private String nombreCompleto;

    @Column(length = 100)
    private String cargo;

    @Column(name = "observacion", length = 255)
    private String observacion;

    @Column(name = "usuario_mod", length = 50, nullable = false)
    private String usuarioMod;

    @Column(name = "fecha_ultima_mod", nullable = false)
    private LocalDate fechaUltimaMod;

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String estado = "ACTIVO"; // ACTIVO, INACTIVO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oficina_id", nullable = false)
    private Oficina oficina;

    @PrePersist
    @PreUpdate
    protected void completarAuditoria() {
        this.fechaUltimaMod = LocalDate.now();
        if (this.usuarioMod == null || this.usuarioMod.isBlank()) {
            this.usuarioMod = "admin";
        }
        if (this.observacion == null) {
            this.observacion = "";
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ACTIVO";
        }
    }
}