# Búnker Pacífico - Sistema de Gestión de Reservas

Aplicación de escritorio desarrollada en Java y JavaFX para la administración de clientes, salas de ensayo y sesiones de grabación del estudio musical Búnker Pacífico, conectada a una base de datos relacional MySQL.

## Contexto y problemática

El estudio musical **Búnker Pacífico**, arrienda espacios equipados y ofrece sesiones de grabación a músicos y bandas. Actualmente, las reservas se llevan en planillas manuales y se agendan a través de mensajes, lo que causa cobros mal calculados y confusión para ver si una sala sigue disponible para reservar o no.

Esta aplicación de escritorio fue creada para gestionar de manera ordenada y eficiente la reserva de distintos tipos de salas y el costo total de cada reserva.

---

## 1. Funcionalidades principales
- Autenticación y Control de Acceso: Inicio de sesión y registro de usuarios administradores mediante credenciales almacenadas en base de datos.
- Gestión de Clientes: Registro y validación de clientes mediante RUT (formato 12345678-9), nombre completo y teléfono de contacto.
- Administración de Reservas: Creación, consulta y control de estados (Agendada, En curso, Por pagar, Finalizada) diferenciando entre:
- Sala de Ensayo: Selección de tamaño de sala (mediana, grande) y uso de backline.
- Sesión de Grabación: Configuración de cantidad de pistas (4 a 32) y asistencia de un ingeniero de sonido.

## 2. Tecnologías utilizadas
- Lenguaje: Java (JDK 17+)
- Interfaz Gráfica: JavaFX / Scene Builder (FXML)
- Base de Datos: MySQL / MariaDB
- Control de Versiones: Git & GitHub

## 3. Modelo de Base de Datos (bunker_fx)
La base de datos está normalizada hasta Tercera Forma Normal (3FN) y se compone de tres tablas:
- clientes: Almacena la información única de cada cliente (rut como PK).
- reservas_estudio: Registra las reservas asociadas a un cliente mediante relación 1:N (codigo_reserva como PK, cliente_rut como FK).
- usuarios: Gestiona las cuentas con acceso al sistema.

## 4. Instalación y ejecución
### 4.1 Requisitos previos
- Tener instalado JDK 17 o superior y que soporte JavaFX .
- Tener instalado un servidor MySQL activo (ejemplo, XAMPP)

### 4.2 Configurar la Base de Datos
- Iniciar los servicios MySQL acorde al servidor MySQL activo.
- Abrir cliente SQL a elección.
- Ejecutar el script incluido para crear el esquema bunker_fx y las tablas necesarias.

### 4.3 Ejecutar la Aplicación
- Clonar este repositorio en un equipo por git bash, aplicación de escritorio u otro método.

URL: https://github.com/vallira-dot/Examen.git

- Una vez clonado, se debe abrir el proyecto en un IDE a elección (como IntelliJ IDEA o similares).
- Verificar que las credenciales de conexión a MySQL en la clase de conexión coincidan con el entorno local (usuario y contraseña según el tipo de conexión).
- Ejecutar la clase principal de la aplicación (mainApp.java)

--- 
## Credenciales de prueba:
Si se ejecutó el bloque SQL disponible, ingresar con los siguientes datos:
- Correo: admin@bunkerpacifico.cl
- Contraseña: 1234

## Autores:
- Valter Lira
- Emilia Neira
- Cristian Ponce

## Licencia:
Este proyecto fue desarrollado con fines académicos para la asignatura Desarrollo Orientado a Objetos a cargo del profesor Hernán Saavedra.
Asimismo, elementos de esta versión del proyecto, incluyendo la entidad ficticia Búnker Pacífico y la totalidad de los datos de prueba utilizados (RUT, nombres, teléfonos y credenciales), han sido desarrollados exclusivamente con fines académicos y educativos para la asignatura. Duoc UC (2026).   
