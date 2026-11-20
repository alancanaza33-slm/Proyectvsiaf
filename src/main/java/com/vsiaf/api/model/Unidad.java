package com.vsiaf.api.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "unidades")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Unidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigoEntidad;

    @Column(nullable = false, length = 150)
    private String nombreEntidad;

    @Column(length = 30)
    private String sigla;

    @Column(length = 80)
    private String ciudad;

    @Column(nullable = false)
    private Integer gestionActual;
}