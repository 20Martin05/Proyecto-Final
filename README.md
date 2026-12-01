# Proyecto Final - Sistema Empresarial

Aplicacion de escritorio para gestionar ventas, inventario, compras y organizacion. Esta desarrollada en Java con Swing, Jakarta Persistence (JPA), Hibernate y PostgreSQL. Las operaciones de consulta se implementan con JPQL y se muestran desde los modulos de la interfaz.

## Requisitos

- JDK 21 o superior.
- Apache Maven 3.8 o superior.
- PostgreSQL disponible en el entorno local o accesible desde la aplicacion.

## Modulos

| Modulo | Entidades |
|---|---|
| Ventas | Cliente, Factura, FacturaDetalle, MetodoDePago, MetodoDeEnvio, BonoDescuento, Cotizacion |
| Inventario | Categoria, Productos, Garantia |
| Compras | Proveedor, Compra |
| Organizacion | Rol, Sucursal, Empleado, Usuario |

La interfaz permite administrar los registros, filtrar tablas y ejecutar consultas JPQL de listado, busqueda, ordenamiento, agregacion y relacion entre entidades.

## Configuracion de la base de datos

1. Crea una base de datos PostgreSQL.
2. Ejecuta los scripts de `src/main/resources/sql/`, respetando las dependencias entre tablas: primero roles y sucursales; luego empleados, usuarios, proveedores, categorias y clientes; finalmente las entidades que dependen de estas.
3. Configura la URL, el usuario y la contrasena de PostgreSQL en `src/main/resources/META-INF/persistence.xml`. No compartas ni confirmes credenciales reales al repositorio.

Hibernate valida el esquema existente al iniciar la aplicacion; crea las tablas ejecutando los scripts SQL antes del primer inicio.

## Compilar y ejecutar

Desde la raiz del proyecto:

```shell
mvn clean verify
```

Inicia la interfaz ejecutando `examen.Main` desde el IDE. Se requiere un entorno con escritorio disponible para mostrar Swing.

## Estructura

```text
src/main/
├── java/examen/
│   ├── Main.java                         # Punto de entrada
│   ├── controlador/                      # Controladores organizados por modulo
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
│   │   │   ├── SucursalControlador.java
│   │   │   └── UsuarioControlador.java
│   │   └── ventas/
│   │       ├── BonoDescuentoControlador.java
│   │       ├── ClientesControlador.java
│   │       ├── CotizacionControlador.java
│   │       ├── FacturaControlador.java
│   │       ├── MetodoDeEnvioControlador.java
│   │       └── MetodoDePagoControlador.java
│   ├── modelo/                           # Entidades JPA por modulo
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
│   │   │   ├── Sucursal.java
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
│   │   ├── ConexionJPA.java              # Fábrica de EntityManager
│   │   └── Texto.java
│   └── vista/
│       ├── base/
│       │   ├── VentanaEmpresaUI.java     # Componentes de la interfaz
│       │   └── VentanaEmpresaUI.form    # Diseño visual
│       └── VentanaEmpresa.java           # Eventos y presentación
└── resources/
    ├── images/
    │   └── Diagrama de Clases.png
    ├── META-INF/
    │   └── persistence.xml               # Unidad de persistencia
    └── sql/                              # Scripts SQL organizados por modulo
        ├── compras/
        ├── inventario/
        ├── organizacion/
        └── ventas/
```

![Diagrama de clases](src/main/resources/images/Diagrama%20de%20Clases.png)

## Dependencias

Las versiones y configuracion de compilacion se mantienen en `pom.xml`. Entre las dependencias principales estan Jakarta Persistence, Hibernate ORM, PostgreSQL JDBC, HikariCP, Lombok y el runtime de formularios Swing de IntelliJ.

## Autor

Martin Rody Rosero Jativa - Persistencia de Datos, Universidad Politecnica Salesiana.
