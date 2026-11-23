package Examen.modelo.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "garantias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Garantia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(length = 255)
    private String descripcion;

    @Column(name = "meses_cobertura", nullable = false)
    private Integer mesesCobertura = 12;

    @Column(nullable = false, length = 50)
    private String tipo = "Fábrica";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", foreignKey = @ForeignKey(name = "fk_garantia_producto"))
    private Productos productos;

    @Column(nullable = false)
    private Boolean estado = true;

    @Override
    public String toString() {
        return codigo + " (" + mesesCobertura + " meses)";
    }
}