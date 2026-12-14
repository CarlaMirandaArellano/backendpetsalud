package com.petsalud.backendpetsalud.entity;


import org.springframework.hateoas.server.core.Relation;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "productos", itemRelation = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String descripcion;

    private BigDecimal precio;

    private Integer stock;

    private String categoria;

    // Relación: muchos productos pueden pertenecer a un mismo proveedor (opcional)
    @ManyToOne
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;
}

