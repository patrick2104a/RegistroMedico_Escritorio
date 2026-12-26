# Registro Médico

Aplicación de escritorio para la gestión de un consultorio: pacientes, historias clínicas, consultas, citas y reportes en PDF.

![Citas](docs/citas.png)

## Funcionalidades

- **Pacientes:** registro con validación de documento duplicado, y búsqueda por DNI o nombre.
- **Historias clínicas:** una por paciente, con búsqueda por número, DNI o nombre.
- **Consultas:** triaje, anamnesis, exámenes, diagnósticos CIE-10 y hasta seis imágenes opcionales.
- **Citas:** reserva con autocompletado del paciente por DNI, filtro por fecha y cambio de estado (Pendiente / Atendida).
- **Reportes:** exportación de cada consulta a PDF, con sus imágenes.

| Inicio de sesión | Reserva de cita |
|---|---|
| ![Login](docs/login.png) | ![Reservar cita](docs/reservar-cita.png) |

## Tecnologías

- Java 21, Swing y FlatLaf
- MariaDB / MySQL con procedimientos almacenados (JDBC)
- iTextPDF
- Maven

## Decisiones técnicas

- **Consultas en una transacción:** la consulta, sus diagnósticos y sus imágenes se guardan juntos. Si un paso falla, se revierte todo y se borran las imágenes copiadas.
- **Horarios sin duplicar:** un índice único sobre fecha y hora impide dos citas simultáneas, aunque se registren desde dos equipos a la vez.
- **Imágenes con nombre único (UUID):** dos archivos con el mismo nombre nunca se reemplazan entre sí.
- **Llamadas parametrizadas:** los datos se envían con `CallableStatement`, sin concatenar SQL.

## Instalación

Requisitos: JDK 21, Maven y MariaDB o MySQL (por ejemplo, el de XAMPP). Probado en Windows.

1. Crea la base de datos ejecutando [`sql/registro.sql`](sql/registro.sql) en MySQL Workbench o desde la terminal:

   ```
   mysql -u root --default-character-set=utf8mb4 -e "source sql/registro.sql"
   ```

   Incluye las tablas, los procedimientos, el catálogo CIE-10 y pacientes inventados.

2. Si tu MySQL no usa `root` sin contraseña en el puerto 3306, ajusta los datos en `src/main/java/Conexion/Conexion.java`.

3. Compila y ejecuta desde la carpeta del proyecto:

   ```
   mvn package
   java -jar target/ProyectoFinalRegistro-jar-with-dependencies.jar
   ```

4. Ingresa con el usuario de demostración: `Jair1156` / `123456`.

Las imágenes se guardan en `C:\imagenes` y los reportes en `C:\Reportes_PDF`.

## Estructura

```
src/main/java
├── Presentacion   Ventanas y paneles Swing
├── Metodos        Acceso a datos
├── Entidad        Clases del modelo
└── Conexion       Conexión a la base de datos
sql/registro.sql   Script de la base de datos
```

## Limitaciones

Es un proyecto de demostración. El usuario de acceso y la conexión a la base están definidos en el código, por lo que no debe usarse con datos reales de pacientes.
