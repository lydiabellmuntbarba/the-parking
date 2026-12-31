# The Parking

Aplicación de escritorio en Java (Swing) para gestionar un parking, con base de datos MySQL. Los usuarios se registran, reservan plazas, entran y sacan sus vehículos y consultan la ocupación en tiempo real. El administrador gestiona las plazas desde un panel con un gráfico de ocupación. Además, un simulador de tráfico hace entrar y salir vehículos automáticos para que el parking tenga movimiento.

## Lenguaje y entorno

- **Lenguaje:** Java (JDK 25) con Swing para la interfaz gráfica
- **IDE:** IntelliJ IDEA
- **Base de datos:** MySQL / MariaDB (por ejemplo con XAMPP), con acceso mediante JDBC
- **Librerías:** mysql-connector-j 8.3.0 (conexión con MySQL) y Gson 2.10.1 (lectura de `config.json`). Están en `lib/`.

## Funcionalidades

**Pantalla inicial**
- **Registro:** creación de un usuario nuevo con nombre único, email válido y contraseña segura (mínimo 8 caracteres, con al menos una mayúscula, una minúscula y un número).
- **Login:** inicio de sesión con el nombre de usuario o con el email. Al entrar, se muestran las notificaciones pendientes.

**Usuario**
- **Make Reservation:** reservar una plaza según el tipo de vehículo.
- **My Reservations:** consultar y cancelar las propias reservas.
- **Enter Vehicle / Exit Vehicle:** entrar un vehículo al parking y sacarlo.
- **Occupancy Chart:** gráfico de ocupación del parking.
- **Start Traffic Simulation:** iniciar el simulador de tráfico.
- **Logout** y **Delete Account:** cerrar sesión o eliminar la cuenta con todos sus datos (vehículos, reservas y notificaciones).

**Administrador**
- **Panel principal:** tabla con todas las plazas, que se actualiza en tiempo real. Con doble clic en una fila se ve el detalle de la plaza.
- **Manage Spaces:** crear, editar y eliminar plazas.
- **Gráfico de ocupación:** muestra la última hora, con una barra por minuto.
- Si el administrador elimina una plaza reservada, la reserva se reasigna a otra plaza equivalente libre. Si no hay ninguna, se cancela. En los dos casos el usuario recibe una notificación en su próximo login.

### Tipos de vehículo y estados de las plazas

| | Valores |
|---|---|
| Tipos de vehículo | MOTORCYCLE, CAR y LARGE_VEHICLE. Cada plaza admite un solo tipo |
| Estados de una plaza | VACANT (libre), OCCUPIED (ocupada) y RESERVED (reservada) |

### Simulador de tráfico

Funciona en un thread aparte para no bloquear la interfaz. Hace entrar y salir vehículos automáticos (*bots*) con matrículas BOT-XXXX y nunca ocupa plazas reservadas por usuarios. La probabilidad de que entre o salga un vehículo depende de las plazas libres que queden. El tiempo máximo entre acciones se configura en `config.json`.

## Arquitectura

El proyecto sigue el patrón MVC y está organizado en tres capas:
- **presentation:** vistas Swing y controladores, separados por zonas (autenticación, usuario, administrador y notificaciones).
- **business:** lógica del parking. Los managers (UserManager, SpaceManager, ReservationManager, ParkingManager, NotificationManager…) contienen las reglas, y TrafficSimulator usa el patrón Observer para avisar a las vistas de cada cambio.
- **persistence:** patrón DAO. Las interfaces definen las operaciones y las implementaciones acceden a MySQL con JDBC.

`Main` crea los DAOs, los managers y los controladores, y abre la pantalla de login.

## Estructura del proyecto

- **src**: código fuente del programa.
  - **presentation**: contiene **Main.java**, el punto de entrada, y las vistas y controladores de cada parte de la aplicación.
    - **auth**: pantallas de login y de registro.
    - **user**: panel del usuario, reservas, entrada y salida de vehículos.
    - **admin**: panel del administrador, gestión de plazas, detalle de una plaza y gráfico de ocupación.
    - **notification**: muestra las notificaciones pendientes después del login.
    - **shared**: menús y excepciones comunes.
  - **business**: managers, simulador de tráfico (**TrafficSimulator** y **Bot**), sesión del usuario (**SessionManager**) y validación del registro (**RegisterManager**).
    - **entities**: clases del dominio: usuario, plaza, reserva, tipo de vehículo y estado de la plaza.
  - **persistence**: acceso a la base de datos.
    - **interfaces**: interfaces DAO de usuarios, vehículos, plazas, reservas, notificaciones y actividad.
    - **impl**: implementaciones con JDBC, conexión a MySQL (**JDBCConnector**) y lectura de la configuración (**ConfigLoader**).
- **lib**: librerías .jar del proyecto.
- **database**: **parking_2.sql**, con la estructura de la base de datos y datos de ejemplo.
- **docs**: documentación. **DiagramaUML.pdf** es el diagrama de clases y **javadoc** la documentación del código (se abre con **index.html**).
- **config.json**: configuración de la base de datos, del administrador y del simulador.

## Instrucciones de ejecución

### 1. Importar la base de datos

1. Arranca XAMPP y asegúrate de que MySQL está en marcha.
2. Abre phpMyAdmin (normalmente en http://localhost/phpmyadmin).
3. Crea una base de datos llamada `parking_2`.
4. Selecciónala, ve a la pestaña **Importar** y elige `database/parking_2.sql`.

Se crearán las tablas user, parking_spot, vehicle, reservation, notification y activity.

### 2. Configurar config.json

El fichero está en la raíz del proyecto y no se debe mover ni renombrar:

```json
{
  "dbHost": "localhost",
  "dbPort": 3306,
  "dbName": "parking_2",
  "dbUser": "root",
  "dbPassword": "",
  "adminName": "admin",
  "adminPassword": "admin123",
  "vehicleEntryTime": 10,
  "simulatedVehicleDelay": 3
}
```

- **dbHost**, **dbPort**, **dbName**, **dbUser** y **dbPassword**: datos de conexión a MySQL. Cambia la contraseña si tu usuario tiene una, y el puerto si no usas el 3306.
- **adminName** y **adminPassword**: credenciales del administrador de la aplicación.
- **simulatedVehicleDelay**: segundos máximos entre acciones del simulador de tráfico.

### 3. Abrir y ejecutar

1. En IntelliJ IDEA, abre la carpeta del proyecto (la que contiene `src/`, `lib/` y `config.json`).
2. Comprueba que el SDK es JDK 25.
3. Añade los dos .jar de `lib/` como librerías.
4. Ejecuta `src/presentation/Main.java`.

**Administrador:** usuario admin y contraseña admin123 (o los definidos en `config.json`). Para probar la aplicación con variedad, crea desde *Manage Spaces* al menos 10 plazas CAR, 3 MOTORCYCLE y 3 LARGE_VEHICLE.

## Problemas conocidos

- Las contraseñas de los usuarios se guardan en texto plano en la base de datos, sin cifrar.
- El campo **vehicleEntryTime** de `config.json` se lee pero no se usa en el código.
- Si la aplicación muestra un error de conexión al arrancar, hay que revisar que MySQL esté activo y que los datos de `config.json` sean correctos.
- Al cerrar la aplicación, las plazas ocupadas por bots no se liberan hasta que se vuelve a abrir.

## Colaboración

Este proyecto se desarrolló en equipo con Ramón Alfred Bordes Margalet, Ona Brusi i Casadevall, Enric Fernandez Sangra, Dimas Silguero Hernández y Marta Simón Serra como práctica de la asignatura de Diseño y Programación Orientados a Objetos (La Salle – Universitat Ramon Llull).
