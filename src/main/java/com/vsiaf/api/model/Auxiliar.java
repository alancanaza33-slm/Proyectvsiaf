package com.vsiaf.api.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "auxiliares")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Auxiliar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 25)
    private String codigoAuxiliar;

    @Column(nullable = false, length = 120)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_contable_id", nullable = false)
    private GrupoContable grupoContable;
}