package com.financialapi.productos.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ENTITY: ProductoFinanciero
 * 
 * Representa un producto financiero (cuenta, tarjeta, etc.)
 */
@Entity
@Table(name = "productos_financieros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ProductoFinanciero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * CODIGO_UNICO_CLIENTE: Referencia al cliente
     * No usamos FK porque los microservicios están desacoplados
     * (si ms-cliente falla, ms-productos sigue funcionando)
     */
    @Column(name = "codigo_unico_cliente", nullable = false, length = 255)
    private String codigoUnicoCliente;

    @Column(name = "tipo_producto", nullable = false, length = 50)
    private String tipoProducto;

    @Column(name = "nombre_producto", nullable = false, length = 100)
    private String nombreProducto;

    @Column(name = "numero_cuenta_producto", nullable = false, unique = true, length = 50)
    private String numeroCuentaProducto;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;
}
