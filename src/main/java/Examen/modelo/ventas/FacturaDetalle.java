package Examen.modelo.ventas;

import Examen.modelo.inventario.Productos;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "factura_detalle",
        uniqueConstraints = @UniqueConstraint(name = "uq_factura_producto", columnNames = {"factura_id", "producto_id"}),
        indexes = @Index(name = "idx_detalle_factura", columnList = "factura_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FacturaDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "factura_id", nullable = false, foreignKey = @ForeignKey(name = "fk_detalle_factura"))
    private Factura factura;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false, foreignKey = @ForeignKey(name = "fk_detalle_producto"))
    private Productos productos;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Override
    public String toString() {
        return (productos != null ? productos.getNombre() : "Producto") + " x" + cantidad;
    }
}
