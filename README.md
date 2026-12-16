# AquaSur: Lavandería (JavaFX + MVC + DAO + MySQL)

Aplicación de escritorio para gestionar clientes y órdenes de servicio de una lavandería.

## Arquitectura
Controller → Repository → DAO (interfaz + implementación) → MySQL.
Modelo con herencia (`OrdenServicio` → `LavadoPeso`, `LavadoSeco`), enums, interfaz `ICalculable` y manejo de excepciones.

## Cómo ejecutar
1. Encender **MySQL** en XAMPP.
2. En phpMyAdmin, importar `database/aquasur.sql` (crea la base `aquasur`).
3. Abrir el proyecto en IntelliJ (JDK 17 o superior) y esperar a que Maven descargue las dependencias.
4. Ejecutar la clase `Launcher`.

Conexión: `localhost:3306`, usuario `root`, sin clave (ver `util/ConexionBD.java`).

## Reglas de negocio
- Lavado por peso: $3.500 por kg (mínimo 1 kg).
- Lavado en seco: tarifa por prenda x cantidad.
- Descuento del 10% si el valor base es de $30.000 o más.
- Recargo del 20% en modalidad exprés, sobre el subtotal con descuento.
- Una orden entregada no puede modificarse.