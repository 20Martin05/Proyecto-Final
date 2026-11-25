package Examen.modelo.organizacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Column(name = "nivel_acceso", length = 50)
    private String nivelAcceso;

    @Column(length = 255)
    private String permisos;

    @Column(nullable = false)
    private Boolean estado = true;

    @Override
    public String toString() {
        return nombre;
    }
}
