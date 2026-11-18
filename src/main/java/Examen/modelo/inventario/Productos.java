package Examen.modelo.inventario;

import Examen.modelo.ventas.*;
import Examen.modelo.inventario.*;
import Examen.modelo.compras.*;
import Examen.modelo.organizacion.*;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "productos")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Productos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, columnDefinition = "double precision")
    private double precio;

    @Column(nullable = false)
    private int cantidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoriaRelacion;

    @OneToMany(mappedBy = "producto")
    private List<FacturaDetalle> detalles = new ArrayList<>();

    @OneToMany(mappedBy = "producto")
    private Set<Garantia> garantias = new HashSet<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Categoria getCategoriaRelacion() {
        return categoriaRelacion;
    }

    public void setCategoriaRelacion(Categoria categoriaRelacion) {
        this.categoriaRelacion = categoriaRelacion;
    }

    public List<FacturaDetalle> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<FacturaDetalle> detalles) {
        this.detalles = detalles;
    }

    public Set<Garantia> getGarantias() {
        return garantias;
    }

    public void setGarantias(Set<Garantia> garantias) {
        this.garantias = garantias;
    }

    @Override
    public String toString() {
        return "Productos{id=" + id + ", nombre='" + nombre + "'}";
    }
}
