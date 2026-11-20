package com.vsiaf.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "activos_fijos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivoFijo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(nullable = false, length = 250)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate fechaIncorporacion;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal costoInicial;

    @Column(precision = 12, scale = 5)
    private BigDecimal ufvInicial;

    @Column(nullable = false, length = 20)
    private String estado; // BUENO, REGULAR, MALO, BAJA

    @Column(length = 300)
    private String observaciones;

    private LocalDate fechaBaja;

    @Column(length = 250)
    private String motivoBaja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_id", nullable = false)
    private Unidad unidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_contable_id", nullable = false)
    private GrupoContable grupoContable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auxiliar_id", nullable = false)
    private Auxiliar auxiliar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oficina_id", nullable = false)
    private Oficina oficina;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id", nullable = false)
    private Responsable responsable;
}