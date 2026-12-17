
# Proyecto ParkSpot

**Estudiante:** Daniel López Barrientos

## Descripción del proyecto

ParkSpot es una aplicación móvil que permite registrar, consultar, modificar y eliminar parqueos.

La idea del proyecto es facilitar la búsqueda de parqueos según su ubicación, precio, horario y tipo de vehículo.

## Objetivo

Desarrollar una aplicación que permita administrar parqueos y facilitar la búsqueda de estos según las necesidades del usuario.

## Funcionalidades implementadas

### Inicio de sesión

La aplicación cuenta con dos tipos de usuarios:

- Administrador: puede registrar, consultar, modificar y eliminar parqueos.
- Cliente: puede consultar los parqueos y utilizar los filtros de búsqueda.

### CRUD de parqueos

Se pueden realizar las siguientes acciones desde una misma pantalla:

- Registrar un parqueo.
- Buscar un parqueo por su ID.
- Actualizar la información.
- Eliminar un parqueo.
- Limpiar los campos del formulario.

Al buscar un parqueo, se cargan sus datos y se habilitan las opciones de actualizar y eliminar.

### Lista de parqueos

Se muestran todos los parqueos registrados con su nombre, dirección, tipo de vehículo y precio.

También se puede seleccionar un parqueo para consultar sus detalles.

### Filtros

El cliente puede buscar y filtrar los parqueos según:

- Nombre o dirección.
- Tipo de vehículo.
- Tipo de parqueo.
- Rango de precios.
- Ubicación.
- Días y horarios de apertura.

### Horarios

Al registrar un parqueo se pueden seleccionar los días de apertura, la hora de entrada y salida, o indicar que está abierto las 24 horas.

### Cuadros de diálogo

Se solicita una confirmación antes de actualizar o eliminar un parqueo y al cerrar sesión.

### Base de datos

Se implementó Room para guardar la información de los parqueos.

Anteriormente, los datos se perdían al cerrar completamente la aplicación. Ahora los registros se mantienen guardados aunque se cierre y se vuelva a abrir.

### Idiomas

La aplicación está disponible en español e inglés, según el idioma del dispositivo.

### Mapa

Se cuenta con una pantalla que muestra una referencia visual de un mapa y una lista de los parqueos registrados.

## Mockups

### 1. Lista de parqueos

![Lista de parqueos](docs/mockups/1%20Park.png)

### 2. Registrar parqueo

![Registrar parqueo](docs/mockups/2%20Park.png)

### 3. Detalle del parqueo

![Detalle del parqueo](docs/mockups/3%20Park.png)

### 4. Editar parqueo

![Editar parqueo](docs/mockups/4%20Park.png)

### 5. Filtros

![Filtros](docs/mockups/5.%20Park.png)

### 6. Mapa de parqueos

![Mapa de parqueos](docs/mockups/6.%20Park.png)

## Cambios realizados en la tarea 6

- Se implementó la base de datos Room.
- Se completó el CRUD en una misma pantalla.
- Se agregó la búsqueda por ID.
- Se agregó el botón para limpiar el formulario.
- Se agregaron validaciones para evitar IDs duplicados.
- Se verificó el funcionamiento de los cuadros de diálogo.
- Se comprobó que los datos se mantienen al cerrar la aplicación.

## Funcionalidades pendientes

- Tomar fotografías desde la cámara.
- Seleccionar fotografías desde la galería.
- Implementar un mapa interactivo.
- Mostrar la ubicación real de los parqueos en el mapa.

Por el momento se utilizan imágenes predeterminadas y un mapa de referencia.

## Video demostrativo

En el siguiente video se muestran las funcionalidades de ParkSpot.

[Ver video demostrativo de ParkSpot](https://www.loom.com/share/b18ae57a52f74ce5bf8facc0c8109ed1)