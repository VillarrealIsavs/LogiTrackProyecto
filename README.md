# 📦 LogiTrack

Sistema de gestión de inventario desarrollado con **Java y Spring Boot**, que permite administrar productos, bodegas, inventarios, movimientos y ventas.

## 📝 Descripción

LogiTrack es una aplicación diseñada para facilitar el control de inventario de una empresa, permitiendo gestionar los productos almacenados en diferentes bodegas y llevar un registro de las operaciones realizadas.

## ⚙️ Funcionalidades

- Registro y gestión de productos.
- Administración de bodegas.
- Control de inventario por bodega.
- Registro de entradas, salidas y transferencias.
- Gestión de ventas.
- Registro y administración de empleados y clientes.
- Autenticación y permisos según el rol.
- Generación de reportes.
- Registro de auditoría.

## 🛠️ Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Security
- JWT
- Spring Data JPA
- MySQL 8
- Maven
- Swagger
- HTML, CSS y JavaScript

## 📁 Estructura del proyecto

```text
proyectoLogiTrack/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/isabella/proyectoLogiTrack/
│       │       ├── auth/
│       │       ├── controller/
│       │       ├── dto/
│       │       ├── mapper/
│       │       ├── model/
│       │       ├── repository/
│       │       └── service/
│       │
│       └── resources/
│           └── application.properties
│
├── pom.xml
└── README.md
```

## 🚀 Instalación y ejecución

1. Clonar el repositorio:

```bash
git clone URL_DEL_REPOSITORIO
```

2. Abrir el proyecto en IntelliJ IDEA.
3. Crear la base de datos `logitrack` en MySQL.
4. Configurar las credenciales en `application.properties`.
5. Ejecutar el proyecto desde la clase principal.

## 🔗 Documentación

Una vez iniciada la aplicación, puedes acceder a Swagger desde:

```text
http://localhost:8080/swagger-ui/index.html
```

