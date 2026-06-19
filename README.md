# Gym Desktop App (DDSI_Proyecto)

> **Nota Académica:** Esta aplicación es la práctica final de la asignatura de **Diseño y Desarrollo de Sistemas de Información** – Grado en Ingeniería Informática (2010) – Curso 2023/24 (Universidad de Huelva).

Una aplicación de escritorio para la gestión integral de un gimnasio, desarrollada en **Java Swing** e **Hibernate**. Sigue una arquitectura Modelo-Vista-Controlador (MVC) y cuenta con una interfaz moderna en modo oscuro gracias a la librería **FlatLaf**.

## 🚀 Características Principales

- **Gestión de Socios**: Registro de nuevos socios, consulta de datos y visualización de cuotas.
- **Gestión de Monitores**: Alta de instructores, visualización y actualización de sus categorías.
- **Gestión de Actividades**: Consulta de las actividades ofrecidas por el gimnasio y asignación de socios a dichas actividades.
- **Soporte Multi-Base de Datos**: La aplicación puede conectarse tanto a **MariaDB** como a **Oracle Database**.

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: Java (JDK 20)
- **Gestor de Dependencias**: Maven
- **Interfaz Gráfica**: Java Swing + [FlatLaf](https://www.formdev.com/flatlaf/) (Darcula Look and Feel)
- **ORM**: Hibernate 5.6
- **Bases de Datos**: MariaDB, Oracle Database
- **Contenedores**: Docker y Docker Compose para el entorno local de bases de datos.

## 📦 Instalación y Configuración

### 1. Requisitos Previos
- Tener instalado Java JDK 20 o superior.
- Tener Apache Maven instalado (si se compila desde terminal).
- **Docker** y **Docker Compose** instalados para levantar las bases de datos.

### 2. Levantar las Bases de Datos
El proyecto incluye un entorno Docker preconfigurado para ejecutar localmente MariaDB y Oracle Database.

Abre una terminal en la raíz del proyecto y ejecuta:
```bash
docker compose up -d
```

Esto desplegará:
- Un contenedor `gym_mariadb` en el puerto `3306`
- Un contenedor `gym_oracle` en el puerto `1521`

### 3. Ejecutar la Aplicación
Puedes abrir el proyecto con tu IDE favorito (como Apache NetBeans, IntelliJ IDEA o Eclipse):

1. Abre el proyecto como un proyecto **Maven**.
2. Las dependencias se descargarán automáticamente (Hibernate, FlatLaf, drivers JDBC, etc.).
3. Ejecuta la clase principal ubicada en `src/main/java/Aplicacion/DDSI_Proyecto.java`.

### 4. Configuración de Conexión
La aplicación está configurada para conectarse a las instancias locales de Docker a través de los siguientes archivos en `src/main/resources/`:
- `hibernateMariaDB.cfg.xml`
- `hibernateOracle.cfg.xml`

Desde la vista de Login de la aplicación, podrás escoger a qué base de datos deseas conectarte de manera dinámica.

## 🗂️ Estructura del Proyecto

El proyecto sigue el patrón **MVC**:
- `Aplicacion`: Contiene la clase principal para arrancar el sistema.
- `Controlador`: Lógica de negocio y conexión entre vistas y modelos.
- `Modelo`: Entidades (Monitor, Socio, Actividad) y clases DAO para el acceso a datos mediante Hibernate.
- `Vista`: Interfaces gráficas (Formularios y Paneles en Swing).
- `Config`: Utilidades y configuración del ORM.