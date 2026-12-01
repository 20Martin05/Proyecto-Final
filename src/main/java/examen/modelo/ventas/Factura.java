package examen.modelo.ventas;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "facturas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String numero;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal impuesto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false, foreignKey = @ForeignKey(name = "fk_factura_cliente"))
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "metodo_pago_id", nullable = false, foreignKey = @ForeignKey(name = "fk_factura_metodo_pago"))
    private MetodoDePago metodoPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metodo_envio_id", foreignKey = @ForeignKey(name = "fk_factura_metodo_envio"))
    private MetodoDeEnvio metodoEnvio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bono_id", foreignKey = @ForeignKey(name = "fk_factura_bono"))
    private BonoDescuento bono;

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FacturaDetalle> detalles = new ArrayList<>();

    public void agregarDetalle(FacturaDetalle detalle) {
        detalles.add(detalle);
        detalle.setFactura(this);
    }

    public void removerDetalle(FacturaDetalle detalle) {
        detalles.remove(detalle);
        detalle.setFactura(null);
    }

    @Override
    public String toString() {
        return numero + " ($" + total + ")";
    }
}