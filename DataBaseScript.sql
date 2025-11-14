
CREATE DATABASE IF NOT EXISTS pokemon_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE pokemon_db;

CREATE TABLE IF NOT EXISTS pokemon_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    codigo_registro VARCHAR(50) UNIQUE NOT NULL,
    pokemon_id INT,
    nombre VARCHAR(100) NOT NULL,
    nombre_japones VARCHAR(100),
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
    nombre_entrenador VARCHAR(100) NOT NULL,
    email_entrenador VARCHAR(150) NOT NULL,
    apodo VARCHAR(100),
    nivel INT,
    es_capturado BOOLEAN DEFAULT FALSE,
    fecha_captura DATE,
    observaciones TEXT,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_nombre (nombre),
    INDEX idx_entrenador (nombre_entrenador),
    INDEX idx_tipo1 (tipo1),
    INDEX idx_fecha_registro (fecha_registro)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar datos de ejemplo
INSERT INTO pokemon_records (
    codigo_registro, pokemon_id, nombre, tipo1, tipo2, altura, peso,
    habilidad1, habilidad2, habilidad_oculta,
    hp, ataque, defensa, ataque_especial, defensa_especial, velocidad,
    sprite_url, nombre_entrenador, email_entrenador, apodo, nivel, es_capturado, fecha_captura, observaciones
) VALUES 
(
    'POKE-7A3B9C1D', 25, 'Pikachu', 'Electric', NULL, 0.4, 6.0,
    'Static', NULL, 'Lightning-rod',
    35, 55, 40, 50, 50, 90,
    'https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png',
    'Ash Ketchum', 'ash.pokemon@example.com', 'Chispitas', 50, TRUE, '2024-01-15', 'Mi primer Pokémon, muy leal y fuerte.'
);