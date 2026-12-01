package examen.modelo.ventas;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "metodos_envio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetodoDeEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String nombre;

    @Column(length = 50)
    private String descripcion;

    @Column(name = "tiempo_entrega", length = 30)
    private String tiempoEntrega;

    @Column(nullable = false)
    private Boolean estado = true;

    @Override
    public String toString() {
        return nombre;
    }
}
