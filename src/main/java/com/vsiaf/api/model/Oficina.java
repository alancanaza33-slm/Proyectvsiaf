package com.vsiaf.api.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "oficinas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Oficina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigoOficina;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String observacion;

    @Column(name = "usuario_mod", length = 50, nullable = false)
    private String usuarioMod;

    @Column(name = "fecha_ultima_mod", nullable = false)
    private LocalDate fechaUltimaMod;

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String estado = "ACTIVO";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_id", nullable = false)
    private Unidad unidad;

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