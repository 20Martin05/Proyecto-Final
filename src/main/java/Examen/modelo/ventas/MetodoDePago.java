package Examen.modelo.ventas;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "metodo_de_pago")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetodoDePago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "pago", length = 30)
    private String pago;

    @Column(length = 50)
    private String descripcion;

    @Column(nullable = false)
    private Boolean estado = true;

    @Override
    public String toString() {
        return pago;
    }
}