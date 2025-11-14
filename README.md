🐉 Sistema de Registro de Pokémon - Pokédex Personal
📋 Descripción
Sistema web completo para registrar y gestionar una colección personal de Pokémon usando la PokéAPI.

🚀 Características
✅ Consumo de PokéAPI en tiempo real

✅ CRUD completo (Crear, Leer, Actualizar, Eliminar)

✅ Interfaz responsive con Bootstrap 5

✅ Base de datos MySQL

✅ Validaciones en cliente y servidor

🛠️ Tecnologías
Backend: Java, Servlets, MySQL, Maven
Frontend: JSP, Bootstrap 5, JavaScript, jQuery
API: PokéAPI (https://pokeapi.co/)

📥 Instalación Rápida
1. Base de Datos (XAMPP)
sql
-- Ejecutar en MySQL (puerto 3308)
CREATE DATABASE pokemon_db;
USE pokemon_db;

CREATE TABLE pokemon_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    codigo_registro VARCHAR(50) UNIQUE,
    pokemon_id INT,
    nombre VARCHAR(100),
    tipo1 VARCHAR(50),
    tipo2 VARCHAR(50),
    altura DECIMAL(5,2),
    peso DECIMAL(5,2),
    habilidad1 VARCHAR(100),
    habilidad2 VARCHAR(100),
    habilidad_oculta VARCHAR(100),
    hp INT,
    ataque INT,
    defensa INT,
    ataque_especial INT,
    defensa_especial INT,
    velocidad INT,
    sprite_url VARCHAR(500),
    nombre_entrenador VARCHAR(100),
    email_entrenador VARCHAR(150),
    apodo VARCHAR(100),
    nivel INT,
    es_capturado BOOLEAN DEFAULT FALSE,
    fecha_captura DATE,
    observaciones TEXT,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
2. Configuración
Editar DatabaseConnection.java:

java
private static final String URL = "jdbc:mysql://localhost:3308/pokemon_db?useSSL=false&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "";
3. Compilar y Ejecutar
bash
mvn clean package
Copiar target/PokemonApi.war a webapps de Tomcat

4. Acceder
http://localhost:8080/PokemonApi

📊 Endpoints API
GET /pokemon?action=getAll - Listar todos

GET /pokemon?action=getExternal&param=pikachu - Buscar en PokéAPI

POST /pokemon?action=create - Crear registro

POST /pokemon?action=update&id=1 - Actualizar

DELETE /pokemon?id=1 - Eliminar

🎮 Uso
Buscar Pokémon: Ingresa nombre o ID en la barra de búsqueda

Registrar: Completa datos del entrenador y guarda

Gestionar: Edita o elimina registros desde la tabla

Filtrar: Usa la barra de búsqueda para encontrar Pokémon

🐛 Solución de Problemas
Error de conexión BD: Verificar puerto 3308 en XAMPP
Alertas bloqueadas: Actualizar app.js con Swal.close()
API no responde: Verificar conexión a internet

👤 Autor
Desarrollado como proyecto educativo - Análisis y Desarrollo de Software