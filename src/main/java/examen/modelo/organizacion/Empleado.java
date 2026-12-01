package examen.modelo.organizacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "empleados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, unique = true, length = 20)
    private String cedula;

    @Column(nullable = false, length = 100)
    private String cargo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salario = new BigDecimal("460.00");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sucursal_id", foreignKey = @ForeignKey(name = "fk_empleado_sucursal"))
    private Sucursal sucursal;

    @Column(nullable = false)
    private Boolean estado = true;

    @Override
    public String toString() {
        return nombre + " " + apellido;
    }
}