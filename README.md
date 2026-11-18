# Proyecto Final - Sistema Empresarial Corporación Favorita

Proyecto de Persistencia de Datos que implementa consultas **JPQL**, arquitectura en capas desacoplada por módulos de negocio, interfaz gráfica Swing y persistencia relacional en **PostgreSQL** mediante **Jakarta Persistence (JPA)** y **Hibernate ORM**.

El proyecto aplica el Mapeo Objeto-Relacional (ORM) con 16 entidades JPA divididas en módulos funcionales, ejecutando operaciones y consultas mediante `EntityManager`. La interfaz gráfica permite administrar cada entidad mediante formularios, tablas con ordenamiento interactivo y paneles de texto `JTextPane` con sintaxis y resultados de consultas JPQL resaltados.

---

## ⚙️ Características Técnicas

* **Arquitectura modular por dominios de negocio:** división clara en `ventas`, `inventario`, `compras` y `organizacion` en las capas de modelo, controlador y scripts SQL.
* **Consultas JPQL:** obtención, filtrado, ordenamiento ascendente (`ORDER BY ... ASC`), agregaciones (`SUM`, `MAX`, `MIN`) y joins entre entidades.
* **Mapeo Objeto-Relacional (ORM):** anotaciones Jakarta Persistence (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@ManyToOne`, `@OneToMany`, `@JoinColumn`, `@Column`).
* **Relaciones Bidireccionales y Unidireccionales:** integridad referencial garantizada entre compras, ventas, inventario y organización.
* **Resultados formateados:** visualización de consultas JPQL en `JTextPane` con títulos, etiquetas y datos resaltados con estilo.
* **Operaciones CRUD completas:** botones para Guardar, Actualizar, Eliminar y Limpiar formularios.
* **Buscadores dinámicos:** filtrado en tiempo real en las tablas mediante `DocumentListener` y `TableRowSorter`.
* **Pool de conexiones de alto rendimiento:** HikariCP integrado con Hibernate.

---

## 🛠️ Requisitos Previos

* **Java Development Kit (JDK):** 21 o superior (compatible con JDK 27).
* **Apache Maven:** 3.8 o superior.
* **PostgreSQL:** versión 14 o superior activo en `localhost:5432`.
* **IntelliJ IDEA:** recomendado para la visualización del diseñador de formularios Swing.

---

## 📦 Dependencias Principales

| Librería | Versión | Uso |
|---|---|---|
| Jakarta Persistence API | 3.2.0 | API estándar de entidades y `EntityManager` |
| Hibernate ORM Core | 7.4.13.Final | Motor ORM y proveedor JPA |
| PostgreSQL JDBC Driver | 42.7.14 | Driver de conexión a PostgreSQL |
| HikariCP | 7.1.0 | Pool de conexiones a la base de datos |
| Hibernate HikariCP | 7.4.13.Final | Integración de pool HikariCP con Hibernate |
| Lombok | 1.18.48 | Generación de getters, setters y constructores |
| forms_rt | 7.0.3 | Runtime de soporte para formularios GUI de IntelliJ |

---

## 📂 Estructura del Proyecto

```text
src/main/
 ├── java/Examen/
 │   ├── Main.java                               # Punto de entrada de la aplicación
 │   ├── controlador/                            # Capa de controladores por módulo
 │   │   ├── compras/
 │   │   │   ├── CompraControlador.java
 │   │   │   └── ProveedorControlador.java
 │   │   ├── inventario/
 │   │   │   ├── CategoriaControlador.java
 │   │   │   ├── GarantiaControlador.java
 │   │   │   └── ProductosControlador.java
 │   │   ├── organizacion/
 │   │   │   ├── EmpleadoControlador.java
 │   │   │   ├── RolControlador.java
 │   │   │   ├── SurcursalControlador.java
 │   │   │   └── UsuarioControlador.java
 │   │   └── ventas/
 │   │       ├── BonoDescuentoControlador.java
 │   │       ├── ClientesControlador.java
 │   │       ├── CotizacionControlador.java
 │   │       ├── FacturaControlador.java
 │   │       ├── MetodoDeEnvioControlador.java
 │   │       └── MetodoDePagoControlador.java
 │   ├── modelo/                                 # Capa de entidades JPA por módulo
 │   │   ├── compras/
 │   │   │   ├── Compra.java
 │   │   │   └── Proveedor.java
 │   │   ├── inventario/
 │   │   │   ├── Categoria.java
 │   │   │   ├── Garantia.java
 │   │   │   └── Productos.java
 │   │   ├── organizacion/
 │   │   │   ├── Empleado.java
 │   │   │   ├── Rol.java
 │   │   │   ├── Surcursal.java
 │   │   │   └── Usuario.java
 │   │   └── ventas/
 │   │       ├── BonoDescuento.java
 │   │       ├── Cliente.java
 │   │       ├── Cotizacion.java
 │   │       ├── Factura.java
 │   │       ├── FacturaDetalle.java
 │   │       ├── MetodoDeEnvio.java
 │   │       └── MetodoDePago.java
 │   ├── util/
 │   │   └── ConexionJPA.java                    # Gestión del EntityManagerFactory
 │   └── vista/
 │       ├── base/
 │       │   ├── VentanaEmpresaUI.java           # Definición de componentes Swing
 │       │   └── VentanaEmpresa.form             # Diseño visual GUI Designer
 │       └── VentanaEmpresa.java                 # Inicialización, eventos y lógica visual
 └── resources/
     ├── images/
     │   ├── Diagrama de Clases.png              # Diagrama de entidades
     │   └── pestañas/                           # Capturas de la interfaz
     ├── META-INF/
     │   └── persistence.xml                     # Configuración de unidad JPA
     ├── sql/                                    # Scripts SQL organizados por módulo
     │   ├── compras/
     │   ├── inventario/
     │   ├── organizacion/
     │   └── ventas/
     └── uml/
         └── Empresa_ Corporacion Favorita.vpp   # Modelo UML en Visual Paradigm
```

---

## 📊 Modelo de Datos (16 Entidades)

### 🛒 Módulo Ventas
| Tabla | Entidad | Descripción |
|---|---|---|
| `clientes` | `Cliente` | Datos personales de clientes (cédula, nombre, teléfono, correo) |
| `facturas` | `Factura` | Cabeceras de facturas con subtotal, impuesto (15%) y total |
| `factura_detalle` | `FacturaDetalle` | Ítems de productos facturados con precio unitario y cantidad |
| `metodo_de_pago` | `MetodoDePago` | Opciones de pago (Efectivo, Tarjeta, Transferencia) |
| `metodos_envio` | `MetodoDeEnvio` | Métodos de entrega (Retiro en tienda, Express, Courier) |
| `bonos_descuento` | `BonoDescuento` | Cupones con porcentaje de descuento, monto mínimo y vigencia |
| `cotizaciones` | `Cotizacion` | Presupuestos comerciales emitidos para clientes |

### 📦 Módulo Inventario
| Tabla | Entidad | Descripción |
|---|---|---|
| `categorias` | `Categoria` | Clasificación de productos (Bebidas, Lácteos, Carnes, etc.) |
| `productos` | `Productos` | Artículos para la venta con precio, cantidad y categoría |
| `garantias` | `Garantia` | Pólizas y tiempos de cobertura asociadas a productos |

### 🏢 Módulo Compras
| Tabla | Entidad | Descripción |
|---|---|---|
| `proveedores` | `Proveedor` | Empresas proveedoras (Pronaca, Nestlé, La Fabril, etc.) |
| `compras` | `Compra` | Órdenes de abastecimiento emitidas a proveedores |

### 👥 Módulo Organización y Seguridad
| Tabla | Entidad | Descripción |
|---|---|---|
| `roles` | `Rol` | Perfiles de usuario (Administrador, Cajero, Bodeguero, etc.) |
| `sucursales` | `Surcursal` | Tiendas de Corporación Favorita (Mall del Sol, CCI, etc.) |
| `empleados` | `Empleado` | Nómina de personal asignada a sucursales con cargos y salarios |
| `usuarios` | `Usuario` | Cuentas de acceso al sistema con rol y credenciales |

---

## 🖼️ Evidencia de Ejecución

### Diagrama de Clases
![Diagrama de Clases](src/main/resources/images/Diagrama%20de%20Clases.png)

### Capturas de Pestañas
| Pestaña | Captura |
|---|---|
| **Clientes** | ![Pestaña Clientes](src/main/resources/images/pestañas/Pestaña%20Clientes.png) |
| **Categorías** | ![Pestaña Categorías](src/main/resources/images/pestañas/Pestaña%20Categorías%20.png) |
| **Productos** | ![Pestaña Productos](src/main/resources/images/pestañas/Pestaña%20Productos.png) |
| **Factura** | ![Pestaña Factura](src/main/resources/images/pestañas/Pestaña%20Factura.png) |
| **Método de Pago** | ![Pestaña Método de Pago](src/main/resources/images/pestañas/Pestaña%20Metodo%20De%20Pago.png) |

---

## 🚀 Instrucciones de Instalación y Ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/20Martin05/Proyecto-Final.git
cd Proyecto-Final
```

### 2. Configurar PostgreSQL

1. Asegúrate de tener PostgreSQL ejecutándose en el puerto `5432`.
2. Crea la base de datos:
   ```sql
   CREATE DATABASE "Persistencia de Datos";
   ```
3. Ejecuta los scripts SQL ubicados en `src/main/resources/sql/` siguiendo el orden de dependencias:
   - `organizacion/Rol.sql` y `organizacion/Sucursal.sql`
   - `organizacion/Empleado.sql` y `organizacion/Usuario.sql`
   - `compras/Proveedor.sql` y `compras/Compra.sql`
   - `inventario/Categoria.sql` y `inventario/Productos.sql`
   - `inventario/Garantia.sql`
   - `ventas/Cliente.sql`, `ventas/MetodoDePago.sql`, `ventas/MetodoDeEnvio.sql`, `ventas/BonoDescuento.sql`
   - `ventas/Cotizacion.sql`, `ventas/Factura.sql` y `ventas/FacturaDetalle.sql`

### 3. Configurar la Conexión JPA

Edita el archivo `src/main/resources/META-INF/persistence.xml` con tus credenciales de PostgreSQL:

```xml
<property name="jakarta.persistence.jdbc.url" value="jdbc:postgresql://localhost:5432/TU_BASE_DE_DATOS"/>
<property name="jakarta.persistence.jdbc.user" value="TU_USUARIO"/>
<property name="jakarta.persistence.jdbc.password" value="TU_CONTRASEÑA"/>
```

### 4. Compilar y Ejecutar

Para compilar el proyecto con Maven:

```bash
mvn clean package
```

Para iniciar la aplicación:
- Ejecuta la clase `Examen.Main` desde tu IDE favorito (IntelliJ IDEA, Eclipse, VS Code o NetBeans).

---

## 👤 Autor

* **Desarrollado por:** Martin Rody Rosero Játiva
* **Materia:** Persistencia de Datos
* **Universidad:** Universidad Politécnica Salesiana
* **Evaluación:** Examen Práctico / Proyecto Final
