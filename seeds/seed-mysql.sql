-- ====================================================================
-- DonaTrack - Script de Seed SQL Integral para MySQL 8.0
-- Base de datos unificada: donatrack_db (Auth, Donaciones, Notificaciones e Incentivos)
-- Contraseñas BCrypt:
--   admin123    -> $2a$10$XVpVkPFMy1xdQXKVW0SpNOGuMfsccPNnGvMgkVDYNx8Q65n3ESXo6
--   password123 -> $2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC
-- ====================================================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- --------------------------------------------------------------------
-- 1. BASE DE DATOS: donatrack_db
-- --------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS `donatrack_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `donatrack_db`;

-- Limpieza preventiva
DROP TABLE IF EXISTS `necesidad_material_por_ranking`;
DROP TABLE IF EXISTS `ranking_necesidad_item`;
DROP TABLE IF EXISTS `ranking_necesidades`;
DROP TABLE IF EXISTS `registro_estado`;
DROP TABLE IF EXISTS `donacion_segmentada_fotos`;
DROP TABLE IF EXISTS `bien`;
DROP TABLE IF EXISTS `donacion_segmentada`;
DROP TABLE IF EXISTS `donacion_entrante`;
DROP TABLE IF EXISTS `necesidad_material`;
DROP TABLE IF EXISTS `subcategoria`;
DROP TABLE IF EXISTS `categoria`;
DROP TABLE IF EXISTS `entidad_beneficiaria`;
DROP TABLE IF EXISTS `donante`;
DROP TABLE IF EXISTS `donante_pendiente`;
DROP TABLE IF EXISTS `registro_sesion`;
DROP TABLE IF EXISTS `notificacion`;
DROP TABLE IF EXISTS `medio_contacto`;
DROP TABLE IF EXISTS `usuario`;

-- --------------------------------------------------------------------
-- Estructuras de tablas (por si Hibernate ddl-auto no las creó aún)
-- --------------------------------------------------------------------
CREATE TABLE `usuario` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(255) NOT NULL UNIQUE,
  `email` VARCHAR(255) NOT NULL UNIQUE,
  `password` VARCHAR(255) DEFAULT NULL,
  `rol` ENUM('ADMIN','DONANTE','ENTIDAD_BENEFICIARIA','CHOFER') NOT NULL,
  `cuenta_bloqueada` BOOLEAN DEFAULT FALSE,
  `intentos_fallidos` INT DEFAULT 0,
  `fecha_desbloqueo` TIMESTAMP NULL DEFAULT NULL,
  `fecha_ultima_donacion` DATETIME NULL DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `registro_sesion` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_usuario` BIGINT NOT NULL,
  `fecha_ingreso` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `exitoso` BOOLEAN NOT NULL,
  `ip_adress` VARCHAR(255) DEFAULT NULL,
  `user_agent` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_registro_sesion_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `donante` (
  `id` BIGINT NOT NULL,
  `nombre` VARCHAR(50) DEFAULT NULL,
  `apellido` VARCHAR(50) DEFAULT NULL,
  `fecha_nacimiento` DATE DEFAULT NULL,
  `documento` BIGINT DEFAULT NULL,
  `genero` VARCHAR(50) DEFAULT NULL,
  `latitud` DOUBLE DEFAULT 0,
  `longitud` DOUBLE DEFAULT 0,
  `barrio` VARCHAR(50) DEFAULT NULL,
  `direccion` TEXT DEFAULT NULL,
  `razon_social` VARCHAR(50) DEFAULT NULL,
  `rubro` VARCHAR(50) DEFAULT NULL,
  `tipo` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_donante_usuario` FOREIGN KEY (`id`) REFERENCES `usuario` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `donante_pendiente` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(255) DEFAULT NULL,
  `apellido` VARCHAR(255) DEFAULT NULL,
  `documento` BIGINT DEFAULT NULL,
  `genero` VARCHAR(255) DEFAULT NULL,
  `razon_social` VARCHAR(255) DEFAULT NULL,
  `rubro` VARCHAR(255) DEFAULT NULL,
  `tipo_donante` VARCHAR(255) DEFAULT NULL,
  `email` VARCHAR(255) DEFAULT NULL,
  `telefono` VARCHAR(255) DEFAULT NULL,
  `password_generada` VARCHAR(255) DEFAULT NULL,
  `origen_masivo` BIT(1) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_donante_pendiente_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `entidad_beneficiaria` (
  `id` BIGINT NOT NULL,
  `id_usuario` BIGINT DEFAULT NULL,
  `razon_social` VARCHAR(50) NOT NULL,
  `latitud` DOUBLE DEFAULT 0,
  `longitud` DOUBLE DEFAULT 0,
  `barrio` VARCHAR(50) DEFAULT NULL,
  `direccion` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_entidad_usuario` (`id_usuario`),
  CONSTRAINT `fk_entidad_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `categoria` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `subcategoria` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(50) NOT NULL,
  `id_categoria` BIGINT DEFAULT NULL,
  `unidad_medida` VARCHAR(50) NOT NULL DEFAULT 'unidades',
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_subcategoria_categoria` FOREIGN KEY (`id_categoria`) REFERENCES `categoria` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `necesidad_material` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_entidad_beneficiaria` BIGINT DEFAULT NULL,
  `id_subcategoria` BIGINT DEFAULT NULL,
  `nombre` VARCHAR(120) DEFAULT NULL,
  `descripcion` TEXT DEFAULT NULL,
  `motivo` TEXT DEFAULT NULL,
  `cantidad_requerida` INT NOT NULL DEFAULT 0,
  `cantidad_recibida` INT NOT NULL DEFAULT 0,
  `es_recurrente` BOOLEAN NOT NULL DEFAULT FALSE,
  `es_urgente` BOOLEAN NOT NULL DEFAULT FALSE,
  `fecha` DATE DEFAULT NULL,
  `periodicidad` VARCHAR(30) DEFAULT NULL,
  `fecha_inicio_periodo` DATE DEFAULT NULL,
  `fecha_fin_periodo` DATE DEFAULT NULL,
  `fecha_proximo_periodo` DATE DEFAULT NULL,
  `fecha_limite` DATE DEFAULT NULL,
  `periodos_renovados` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_necesidad_entidad` FOREIGN KEY (`id_entidad_beneficiaria`) REFERENCES `entidad_beneficiaria` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_necesidad_subcategoria` FOREIGN KEY (`id_subcategoria`) REFERENCES `subcategoria` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `donacion_entrante` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_donante` BIGINT NOT NULL,
  `fecha_ingreso` DATE NOT NULL,
  `descripcion` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_donacion_entrante_donante` FOREIGN KEY (`id_donante`) REFERENCES `donante` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `donacion_segmentada` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_donacion_entrante` BIGINT DEFAULT NULL,
  `id_subcategoria` BIGINT DEFAULT NULL,
  `id_entidad_beneficiaria` BIGINT DEFAULT NULL,
  `id_necesidad_material` BIGINT DEFAULT NULL,
  `fecha_ingreso` DATE NOT NULL,
  `estado` VARCHAR(255) NOT NULL,
  `justificacion` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_segmentada_entrante` FOREIGN KEY (`id_donacion_entrante`) REFERENCES `donacion_entrante` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_segmentada_subcategoria` FOREIGN KEY (`id_subcategoria`) REFERENCES `subcategoria` (`id`),
  CONSTRAINT `fk_segmentada_entidad` FOREIGN KEY (`id_entidad_beneficiaria`) REFERENCES `entidad_beneficiaria` (`id`),
  CONSTRAINT `fk_segmentada_necesidad` FOREIGN KEY (`id_necesidad_material`) REFERENCES `necesidad_material` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `donacion_segmentada_fotos` (
  `id_donacion_segmentada` BIGINT NOT NULL,
  `foto_url` VARCHAR(255) NOT NULL,
  KEY `fk_fotos_donacion_idx` (`id_donacion_segmentada`),
  CONSTRAINT `fk_fotos_donacion` FOREIGN KEY (`id_donacion_segmentada`) REFERENCES `donacion_segmentada` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `bien` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_donacion_segmentada` BIGINT DEFAULT NULL,
  `id_subcategoria` BIGINT DEFAULT NULL,
  `descripcion` TEXT DEFAULT NULL,
  `foto` MEDIUMTEXT DEFAULT NULL,
  `magnitud` VARCHAR(50) DEFAULT NULL,
  `cantidad` INT NOT NULL DEFAULT 1,
  `perecedero` BOOLEAN NOT NULL DEFAULT FALSE,
  `es_nuevo` BOOLEAN NOT NULL DEFAULT TRUE,
  `fecha_vencimiento` DATE DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_bien_segmentada` FOREIGN KEY (`id_donacion_segmentada`) REFERENCES `donacion_segmentada` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_bien_subcategoria` FOREIGN KEY (`id_subcategoria`) REFERENCES `subcategoria` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `registro_estado` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_donacion_segmentada` BIGINT DEFAULT NULL,
  `estado` VARCHAR(255) NOT NULL,
  `fecha` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_registro_estado_segmentada` FOREIGN KEY (`id_donacion_segmentada`) REFERENCES `donacion_segmentada` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ranking_necesidades` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_donacion_segmentada` BIGINT NOT NULL,
  `tipo_algoritmo` VARCHAR(50) DEFAULT NULL,
  `fecha_calculo` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_ranking_donacion` FOREIGN KEY (`id_donacion_segmentada`) REFERENCES `donacion_segmentada` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ranking_necesidad_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_ranking` BIGINT NOT NULL,
  `id_necesidad_material` BIGINT NOT NULL,
  `posicion` INT NOT NULL,
  `puntaje` DOUBLE NOT NULL,
  `detalle` VARCHAR(255) DEFAULT NULL,
  `en_consenso` BIT(1) NOT NULL DEFAULT b'0',
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_ranking_item_cabecera` FOREIGN KEY (`id_ranking`) REFERENCES `ranking_necesidades` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ranking_item_necesidad` FOREIGN KEY (`id_necesidad_material`) REFERENCES `necesidad_material` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `medio_contacto` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_usuario` BIGINT NOT NULL,
  `medio` VARCHAR(255) NOT NULL,
  `tipo` VARCHAR(50) NOT NULL,
  `predeterminado` BIT(1) NOT NULL DEFAULT b'0',
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_medio_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `notificacion` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_usuario` BIGINT NOT NULL,
  `id_medio` BIGINT DEFAULT NULL,
  `titulo_mensaje` VARCHAR(255) DEFAULT NULL,
  `contenido_mensaje` TEXT DEFAULT NULL,
  `completada` BIT(1) NOT NULL DEFAULT b'0',
  `leida` BIT(1) NOT NULL DEFAULT b'0',
  `fecha_creacion` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_notificacion_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_notificacion_medio` FOREIGN KEY (`id_medio`) REFERENCES `medio_contacto` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------------
-- INSERCIÓN: CATEGORÍAS Y SUBCATEGORÍAS
-- --------------------------------------------------------------------
INSERT INTO `categoria` (`id`, `nombre`) VALUES
(1, 'Alimentos'),
(2, 'Indumentaria'),
(3, 'Mobiliario'),
(4, 'Higiene Personal'),
(5, 'Educación y Librería');

INSERT INTO `subcategoria` (`id`, `nombre`, `id_categoria`, `unidad_medida`) VALUES
-- Alimentos
(10, 'No perecederos', 1, 'paquetes'),
(11, 'Frescos y Lácteos', 1, 'unidades'),
(12, 'Legumbres y Granos', 1, 'kilogramos'),
-- Indumentaria
(20, 'Ropa de invierno', 2, 'prendas'),
(21, 'Calzado', 2, 'pares'),
(22, 'Ropa infantil', 2, 'prendas'),
-- Mobiliario
(30, 'Sillas y Bancos', 3, 'unidades'),
(31, 'Mesas y Pupitres', 3, 'unidades'),
(32, 'Armarios y Estanterías', 3, 'unidades'),
-- Higiene Personal
(40, 'Kits de limpieza e higiene', 4, 'kits'),
(41, 'Jabones y Cuidado personal', 4, 'unidades'),
-- Educación
(50, 'Útiles escolares y libros', 5, 'kits');

-- --------------------------------------------------------------------
-- INSERCIÓN: 31 USUARIOS (Auth Service)
-- Password para admin: admin123  ($2a$10$XVpVkPFMy1xdQXKVW0SpNOGuMfsccPNnGvMgkVDYNx8Q65n3ESXo6)
-- Password para otros: password123 ($2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC)
-- --------------------------------------------------------------------
INSERT INTO `usuario` (`id`, `username`, `email`, `password`, `rol`, `cuenta_bloqueada`, `intentos_fallidos`, `fecha_ultima_donacion`) VALUES
-- 2 Administradores
(1, 'admin', 'admin@donatrack.org', '$2a$10$XVpVkPFMy1xdQXKVW0SpNOGuMfsccPNnGvMgkVDYNx8Q65n3ESXo6', 'ADMIN', 0, 0, NULL),
(2, 'coordinador.deposito', 'deposito@donatrack.org', '$2a$10$XVpVkPFMy1xdQXKVW0SpNOGuMfsccPNnGvMgkVDYNx8Q65n3ESXo6', 'ADMIN', 0, 0, NULL),

-- 10 Donantes Personas Humanas
(3, 'laura.gomez', 'laura.gomez@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 1 DAY),
(4, 'martin.rodriguez', 'martin.rodriguez@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 2 DAY),
(5, 'sofia.lopez', 'sofia.lopez@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 3 DAY),
(6, 'lucas.fernandez', 'lucas.fernandez@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 4 DAY),
(7, 'valentina.garcia', 'valentina.garcia@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 6 DAY),
(8, 'diego.ramirez', 'diego.ramirez@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 8 DAY),
(9, 'camila.torres', 'camila.torres@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 15 DAY),
(10, 'facundo.diaz', 'facundo.diaz@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 20 DAY),
(11, 'florencia.ruiz', 'florencia.ruiz@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 25 DAY),
(12, 'matias.benitez', 'matias.benitez@mail.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 30 DAY),

-- 4 Donantes Personas Jurídicas
(13, 'techcorp.sa', 'donaciones@techcorp.com.ar', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 3 DAY),
(14, 'supermercados.elahorro', 'rsolidaria@elahorro.com.ar', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 1 DAY),
(15, 'arcos.plateados', 'contacto@arcosplateados.com', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 5 DAY),
(16, 'fundacion.solidaria', 'ayuda@fundacionsolidaria.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'DONANTE', 0, 0, NOW() - INTERVAL 10 DAY),

-- 4 Entidades Beneficiarias principales (con acceso al frontend)
(17, 'comedor.escobar', 'contacto@escobarsonrisas.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(18, 'escuela.rural10', 'direccion@escuelarural10.edu.ar', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(19, 'hospital.gandulfo', 'donaciones@hospitalgandulfo.gob.ar', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(20, 'hogar.sanmartin', 'hogarsanmartin@solidaridad.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),

-- 2 Choferes de flota logística (Flujo 5 y Flujo de Error 3)
(21, 'carlos.chofer', 'carlos.chofer@donatrack.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'CHOFER', 0, 0, NULL),
(22, 'maria.chofer', 'maria.chofer@donatrack.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'CHOFER', 0, 0, NULL),

-- 9 Usuarios adicionales de Entidades Beneficiarias (entidades 5..13)
(23, 'centro.piletones', 'contacto@lospiletones.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(24, 'comedor.rinconcito', 'hola@rinconcitodeluz.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(25, 'biblioteca.rivadavia', 'bibliotecarivadavia@cultura.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(26, 'hogar.sanjose', 'contacto@hogarsanjose.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(27, 'centro.esperanza', 'esperanzaviva@comunidad.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(28, 'merendero.bajo', 'contacto@chicosdelbajo.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(29, 'fundacion.huellas', 'huellasdelsur@solidaridad.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(30, 'hogar.santaclara', 'santaclara@hogarmaternal.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL),
(31, 'centro.quilmes', 'contacto@centroquilmes.org', '$2a$10$atHVZCY6qJ2GQ2acs0PI7umWGVDPKTNlwtCtj6f4yO5b9Nd3l3CaC', 'ENTIDAD_BENEFICIARIA', 0, 0, NULL);

-- --------------------------------------------------------------------
-- INSERCIÓN: PERFILES DE DONANTES (Servicio de Donaciones)
-- El ID corresponde exactamente al usuario.id de Auth
-- --------------------------------------------------------------------
INSERT INTO `donante` (`id`, `nombre`, `apellido`, `fecha_nacimiento`, `documento`, `genero`, `latitud`, `longitud`, `barrio`, `direccion`, `razon_social`, `rubro`, `tipo`) VALUES
-- Personas humanas
(3, 'Laura', 'Gómez', '1992-05-14', 36845120, 'Femenino', -34.5885, -58.4305, 'Palermo', 'Honduras 4820, CABA', NULL, NULL, 'PERSONA'),
(4, 'Martín', 'Rodríguez', '1988-11-23', 34125890, 'Masculino', -34.6180, -58.3680, 'San Telmo', 'Defensa 850, CABA', NULL, NULL, 'PERSONA'),
(5, 'Sofía', 'López', '1995-03-30', 39112456, 'Femenino', -34.5610, -58.4560, 'Belgrano', 'Av. Cabildo 2140, CABA', NULL, NULL, 'PERSONA'),
(6, 'Lucas', 'Fernández', '1990-08-19', 35441203, 'Masculino', -34.6037, -58.3816, 'Centro', 'Av. Corrientes 1250, CABA', NULL, NULL, 'PERSONA'),
(7, 'Valentina', 'García', '1997-12-05', 40789654, 'Femenino', -34.6200, -58.4400, 'Caballito', 'Av. Rivadavia 5400, CABA', NULL, NULL, 'PERSONA'),
(8, 'Diego', 'Ramírez', '1985-04-12', 31965874, 'Masculino', -34.5450, -58.4780, 'Núñez', 'Av. del Libertador 7200, CABA', NULL, NULL, 'PERSONA'),
(9, 'Camila', 'Torres', '1999-07-22', 42100874, 'Femenino', -34.6300, -58.4600, 'Flores', 'Av. Directorio 2800, CABA', NULL, NULL, 'PERSONA'),
(10, 'Facundo', 'Díaz', '1983-09-17', 30456123, 'Masculino', -34.5900, -58.3900, 'Recoleta', 'Av. Santa Fe 1900, CABA', NULL, NULL, 'PERSONA'),
(11, 'Florencia', 'Ruiz', '1994-01-28', 38221549, 'Femenino', -34.6400, -58.3700, 'Barracas', 'Montes de Oca 900, CABA', NULL, NULL, 'PERSONA'),
(12, 'Matías', 'Benítez', '1996-06-11', 39885412, 'Masculino', -34.6080, -58.4200, 'Almagro', 'Medrano 951, CABA (Sede UTN)', NULL, NULL, 'PERSONA'),

-- Personas jurídicas
(13, 'Carlos', 'Gutiérrez', NULL, 30712345678, NULL, -34.5850, -58.4100, 'Palermo Soho', 'Guatemala 5120, CABA', 'TechCorp S.A.', 'Tecnología', 'EMPRESA'),
(14, 'Mariana', 'Silva', NULL, 30654321980, NULL, -34.6500, -58.4800, 'Mataderos', 'Av. Emilio Castro 6200, CABA', 'Supermercados El Ahorro', 'Retail y Alimentos', 'EMPRESA'),
(15, 'Roberto', 'Arcos', NULL, 30554433221, NULL, -34.5990, -58.3720, 'Retiro', 'Alem 1050, CABA', 'Arcos Plateados S.A.', 'Gastronomía y Corporativo', 'EMPRESA'),
(16, 'Estela', 'Morales', NULL, 30889977665, NULL, -34.6150, -58.4350, 'Parque Centenario', 'Díaz Vélez 4200, CABA', 'Fundación Solidaria', 'Acción Social', 'ONG');

-- --------------------------------------------------------------------
-- INSERCIÓN: 13 ENTIDADES BENEFICIARIAS
-- Las 4 entidades principales (17..20) comparten ID 1:1 con usuario.id.
-- Las entidades adicionales (21..29) vinculan explícitamente id_usuario 23..31 (choferes son 21..22).
-- --------------------------------------------------------------------
INSERT INTO `entidad_beneficiaria` (`id`, `id_usuario`, `razon_social`, `latitud`, `longitud`, `barrio`, `direccion`) VALUES
(17, 17, 'Comedor Escobar Sonrisas', -34.35115, -58.78980, 'Escobar', 'Calle Asborno 840, Belén de Escobar'),
(18, 18, 'Escuela Rural N° 10', -34.57030, -59.10500, 'Luján', 'Ruta Provincial 47 Km 12, Luján'),
(19, 19, 'Hospital Gandulfo', -34.76030, -58.40640, 'Lomas de Zamora', 'Balcarce 351, Lomas de Zamora'),
(20, 20, 'Hogar de Niños San Martín', -34.57070, -58.53700, 'General San Martín', 'Calle 54 (Mitre) 3420, San Martín'),
(21, 23, 'Centro Comunitario Los Piletones', -34.66480, -58.44220, 'Villa Soldati', 'Plumerillo 3995, CABA'),
(22, 24, 'Comedor Infantil Rinconcito de Luz', -34.64200, -58.37500, 'Barracas', 'Av. Iriarte 2540, CABA'),
(23, 25, 'Biblioteca Popular Bernardino Rivadavia', -34.61520, -58.43200, 'Caballito', 'Av. La Plata 750, CABA'),
(24, 26, 'Hogar de Ancianos San José', -34.56210, -58.45900, 'Belgrano', 'Juramento 2850, CABA'),
(25, 27, 'Centro Comunitario Esperanza Viva', -34.67800, -58.52300, 'La Matanza', 'Av. San Martín 1420, San Justo'),
(26, 28, 'Merendero Los Chicos del Bajo', -34.54200, -58.47100, 'Núñez', 'Quesada 1540, CABA'),
(27, 29, 'Fundación Huellas del Sur', -34.72100, -58.39200, 'Lanús', 'Hipólito Yrigoyen 4120, Lanús'),
(28, 30, 'Hogar Maternal Santa Clara', -34.60500, -58.41800, 'Almagro', 'Castro Barros 830, CABA'),
(29, 31, 'Centro Recreativo y Social Quilmes', -34.72400, -58.25600, 'Quilmes', 'Mitre 650, Quilmes');

-- --------------------------------------------------------------------
-- INSERCIÓN: NECESIDADES MATERIALES
-- Cubre extraordinarias (urgentes y cerradas) y recurrentes (semanal/quincenal/mensual)
-- --------------------------------------------------------------------
INSERT INTO `necesidad_material` (`id`, `id_entidad_beneficiaria`, `id_subcategoria`, `nombre`, `descripcion`, `motivo`, `cantidad_requerida`, `cantidad_recibida`, `es_recurrente`, `es_urgente`, `fecha`, `periodicidad`, `fecha_inicio_periodo`, `fecha_fin_periodo`, `fecha_proximo_periodo`, `fecha_limite`, `periodos_renovados`) VALUES
-- 1. Extraordinaria urgente (Parcialmente cubierta: 15 de 30) - Escuela Rural N° 10 (18)
(1, 18, 30, 'Sillas escolares para aula inundada', 'Sillas para aula inundada tras fuerte temporal', 'Reposición de mobiliario escolar tras inundación del aula sur', 30, 15, FALSE, TRUE, CURDATE() - INTERVAL 10 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 20 DAY, 0),
-- 2. Extraordinaria urgente (Totalmente satisfecha y cerrada: 20 de 20) - Escuela Rural N° 10 (18)
(2, 18, 31, 'Bancos y pupitres para aula primaria', 'Bancos y pupitres de estudio para reemplazar mobiliario dañado', 'Reconstrucción integral de 2 aulas dañadas', 20, 20, FALSE, TRUE, CURDATE() - INTERVAL 15 DAY, NULL, NULL, NULL, NULL, CURDATE() - INTERVAL 1 DAY, 0),
-- 3. Extraordinaria urgente (Pendiente: 0 de 50) - Hospital Gandulfo (19)
(3, 19, 20, 'Camperas de abrigo para guardia', 'Camperas de abrigo y frazadas para pacientes internados en guardia', 'Campaña sanitaria de invierno en guardia externa', 50, 0, FALSE, TRUE, CURDATE() - INTERVAL 5 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 25 DAY, 0),
-- 4. Recurrente SEMANAL - Comedor Escobar Sonrisas (17)
(4, 17, 10, 'Fideos secos para almuerzos', 'Fideos secos y tallarines para menú semanal del comedor', NULL, 100, 60, TRUE, FALSE, CURDATE() - INTERVAL 8 DAY, 'SEMANAL', CURDATE() - INTERVAL 2 DAY, CURDATE() + INTERVAL 4 DAY, CURDATE() + INTERVAL 5 DAY, NULL, 1),
-- 5. Recurrente SEMANAL - Comedor Escobar Sonrisas (17)
(5, 17, 11, 'Leche y yogures para meriendas', 'Sachets de leche y yogures para meriendas de 150 chicos', NULL, 40, 20, TRUE, FALSE, CURDATE() - INTERVAL 3 DAY, 'SEMANAL', CURDATE() - INTERVAL 3 DAY, CURDATE() + INTERVAL 3 DAY, CURDATE() + INTERVAL 4 DAY, NULL, 0),
-- 6. Recurrente MENSUAL - Hogar de Niños San Martín (20)
(6, 20, 21, 'Calzado escolar infantil', 'Zapatillas y calzado deportivo escolar talle 28 al 36', NULL, 35, 10, TRUE, FALSE, CURDATE() - INTERVAL 12 DAY, 'MENSUAL', CURDATE() - INTERVAL 12 DAY, CURDATE() + INTERVAL 18 DAY, CURDATE() + INTERVAL 19 DAY, NULL, 0),
-- 7. Extraordinaria urgente - Centro Los Piletones (21)
(7, 21, 40, 'Kits sanitarios y desinfección', 'Kits de desinfección y artículos de higiene personal familiar', 'Jornada sanitaria preventiva en Villa Soldati', 45, 0, FALSE, TRUE, CURDATE() - INTERVAL 4 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 15 DAY, 0),
-- 8. Recurrente QUINCENAL - Comedor Rinconcito de Luz (22)
(8, 22, 10, 'Arroz y fideos secos', 'Arroz y fideos secos para almuerzo comunitario de 120 familias', NULL, 120, 40, TRUE, FALSE, CURDATE() - INTERVAL 5 DAY, 'QUINCENAL', CURDATE() - INTERVAL 5 DAY, CURDATE() + INTERVAL 9 DAY, CURDATE() + INTERVAL 10 DAY, NULL, 0),
-- 9. Extraordinaria urgente - Comedor Rinconcito de Luz (22)
(9, 22, 11, 'Leche en polvo y chocolatada', 'Leche entera en polvo y chocolatada para merienda infantil', 'Refuerzo nutricional urgente para merienda comunitaria', 50, 15, FALSE, TRUE, CURDATE() - INTERVAL 2 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 14 DAY, 0),
-- 10. Extraordinaria - Biblioteca Rivadavia (23)
(10, 23, 50, 'Libros y útiles escolares', 'Libros de texto secundarios, enciclopedias y diccionarios escolares', 'Ampliación de biblioteca escolar barrial', 80, 25, FALSE, FALSE, CURDATE() - INTERVAL 14 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 30 DAY, 0),
-- 11. Extraordinaria urgente - Hogar San José (24)
(11, 24, 20, 'Frazadas térmicas y mantas', 'Frazadas térmicas y mantas de lana para dormitorios de abuelos', 'Ola de frío polar para 40 residentes', 40, 10, FALSE, TRUE, CURDATE() - INTERVAL 6 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 10 DAY, 0),
-- 12. Recurrente MENSUAL - Centro Esperanza Viva (25)
(12, 25, 40, 'Insumos de limpieza comunitaria', 'Jabón líquido, lavandina y alcohol para desinfección comunitaria', NULL, 60, 20, TRUE, FALSE, CURDATE() - INTERVAL 7 DAY, 'MENSUAL', CURDATE() - INTERVAL 7 DAY, CURDATE() + INTERVAL 23 DAY, CURDATE() + INTERVAL 24 DAY, NULL, 0),
-- 13. Recurrente SEMANAL - Merendero Los Chicos del Bajo (26)
(13, 26, 10, 'Galletitas y cereales desayuno', 'Galletitas, cereales y mermeladas para desayuno de 90 niños', NULL, 70, 30, TRUE, FALSE, CURDATE() - INTERVAL 3 DAY, 'SEMANAL', CURDATE() - INTERVAL 3 DAY, CURDATE() + INTERVAL 3 DAY, CURDATE() + INTERVAL 4 DAY, NULL, 0),
-- 14. Extraordinaria urgente - Fundación Huellas del Sur (27)
(14, 27, 21, 'Zapatillas y medias escolares', 'Zapatillas y medias para niños en edad escolar primaria', 'Campaña vuelta a clases primaria', 45, 12, FALSE, TRUE, CURDATE() - INTERVAL 9 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 21 DAY, 0),
-- 15. Extraordinaria urgente - Hogar Santa Clara (28)
(15, 28, 22, 'Ropa de bebé y pañales', 'Ropa de bebé y pañales descartables talles M y G para recién nacidos', 'Asistencia inmediata para 18 recién nacidos ingresados', 100, 45, FALSE, TRUE, CURDATE() - INTERVAL 1 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 12 DAY, 0),
-- 16. Extraordinaria - Centro Recreativo Quilmes (29)
(16, 29, 30, 'Mesas y bancos para talleres', 'Mesas plegables y bancos para talleres de oficios comunitarios', 'Equipamiento del nuevo salón de capacitaciones', 15, 5, FALSE, FALSE, CURDATE() - INTERVAL 11 DAY, NULL, NULL, NULL, NULL, CURDATE() + INTERVAL 40 DAY, 0);

-- --------------------------------------------------------------------
-- INSERCIÓN: DONACIONES Y SU TRAZABILIDAD (Cubre los 7 estados)
-- Uso dinámico de fechas: las donaciones entregadas usan el mes anterior
-- (LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL X DAY) para que
-- la Landing Page (pedirEntregadas para mesAnterior = LocalDate.now().minusMonths(1))
-- las encuentre y muestre siempre en el mapa y en las donaciones destacadas.
-- Las donaciones activas/en traslado usan el mes actual para seguimiento en vivo.
-- --------------------------------------------------------------------
-- Donaciones entrantes madre
INSERT INTO `donacion_entrante` (`id`, `id_donante`, `fecha_ingreso`, `descripcion`) VALUES
(1, 3, CURDATE() - INTERVAL 2 DAY, 'Donación de lácteos y alimentos frescos'),
(2, 4, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 12 DAY, 'Mobiliario de oficina en desuso tras renovación'),
(3, 13, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 15 DAY, 'Lote de abrigo corporativo donado por empleados'),
(4, 14, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 10 DAY, 'Pallet de fideos secos de primera marca'),
(5, 15, CURDATE() - INTERVAL 7 DAY, 'Mobiliario de comedor empresarial: pupitres y mesas'),
(6, 5, CURDATE() - INTERVAL 16 DAY, 'Cajas de leche entera pasteurizada'),
(7, 6, CURDATE() - INTERVAL 5 DAY, 'Lote de frazadas y abrigo para campaña solidaria'),
(8, 7, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 22 DAY, 'Mochilas y útiles escolares completos'),
(9, 8, CURDATE() - INTERVAL 10 DAY, 'Alimentos secos y legumbres varias'),
(10, 3, CURDATE() - INTERVAL 3 DAY, 'Alimentos frescos: quesos cremosos y manteca'),
(11, 3, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 18 DAY, 'Kits de higiene y desinfección familiar'),
(12, 4, CURDATE() - INTERVAL 3 DAY, 'Bancos individuales para aula escolar'),
(13, 5, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 20 DAY, 'Legumbres secas: lentejas y garbanzos'),
(14, 5, CURDATE() - INTERVAL 2 DAY, 'Prendas de abrigo infantil'),
(15, 9, CURDATE() - INTERVAL 2 DAY, 'Insumos médicos e higiene hospitalaria'),
(16, 7, CURDATE() - INTERVAL 1 DAY, 'Ropa de abrigo y frazadas para guardia hospitalaria'),
(17, 8, CURDATE() - INTERVAL 1 DAY, 'Calzado escolar y zapatillas para el hogar'),
(18, 14, CURDATE() - INTERVAL 1 DAY, 'Fideos y arroz no perecederos para comedores');

-- Donaciones segmentadas hijas
INSERT INTO `donacion_segmentada` (`id`, `id_donacion_entrante`, `id_subcategoria`, `id_entidad_beneficiaria`, `id_necesidad_material`, `fecha_ingreso`, `estado`, `justificacion`) VALUES
-- 1. EN_DEPOSITO (Laura Gómez - Donante 3)
(1, 1, 11, NULL, NULL, CURDATE() - INTERVAL 2 DAY, 'EN_DEPOSITO', NULL),

-- 2. EN_DEPOSITO (Martín Rodríguez - Donante 4)
(2, 2, 30, NULL, NULL, CURDATE() - INTERVAL 4 DAY, 'EN_DEPOSITO', NULL),

-- 3. ASIGNACION_REALIZADA (TechCorp - Donante 13 -> Hospital Gandulfo 19)
(3, 3, 20, 19, 3, CURDATE() - INTERVAL 5 DAY, 'ASIGNACION_REALIZADA', NULL),

-- 4. LISTA_PARA_ENTREGAR (El Ahorro - Donante 14 -> Comedor Escobar 17)
(4, 4, 10, 17, 4, CURDATE() - INTERVAL 6 DAY, 'LISTA_PARA_ENTREGAR', NULL),

-- 5. EN_TRASLADO (Arcos Plateados - Donante 15 -> Escuela Rural 10 [18], Camión 1)
(5, 5, 31, 18, NULL, CURDATE() - INTERVAL 7 DAY, 'EN_TRASLADO', NULL),

-- 6. ENTREGADA (El Ahorro - Donante 14 -> Comedor Escobar 17) - DESTACADA EN LANDING #1
(6, 4, 10, 17, NULL, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 10 DAY, 'ENTREGADA', NULL),

-- 7. ENTREGADA (Martín Rodríguez - Donante 4 -> Escuela Rural 10 [18]) - DESTACADA EN LANDING #2 Y MIS DONACIONES
(7, 2, 30, 18, 1, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 12 DAY, 'ENTREGADA', NULL),

-- 8. ENTREGADA (TechCorp - Donante 13 -> Hospital Gandulfo 19) - DESTACADA EN LANDING #3
(8, 3, 20, 19, NULL, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 15 DAY, 'ENTREGADA', NULL),

-- 9. VENCIDA (Sofía López - Donante 5)
(9, 6, 11, NULL, NULL, CURDATE() - INTERVAL 16 DAY, 'VENCIDA', 'Fecha de vencimiento superada en depósito antes de poder ser distribuidos'),

-- 10. ENTREGA_FALLIDA (Lucas Fernández - Donante 6 -> Hogar San Martín 20)
(10, 7, 20, 20, NULL, CURDATE() - INTERVAL 5 DAY, 'ENTREGA_FALLIDA', 'El móvil se presentó en el horario pactado (14:30 hs) pero la institución se encontraba cerrada'),

-- 11. EN_TRASLADO (Laura Gómez - Donante 3 -> Comedor Escobar 17, Camión 1 AB 123 CD) - SEGUIMIENTO EN VIVO EN MIS DONACIONES
(11, 10, 11, 17, 5, CURDATE() - INTERVAL 3 DAY, 'EN_TRASLADO', NULL),

-- 12. ENTREGADA (Laura Gómez - Donante 3 -> Hogar San Martín 20) - DESTACADA EN LANDING Y MIS DONACIONES
(12, 11, 40, 20, NULL, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 18 DAY, 'ENTREGADA', NULL),

-- 13. EN_TRASLADO (Martín Rodríguez - Donante 4 -> Escuela Rural 10 [18], Camión 2 EF 456 GH) - SEGUIMIENTO EN VIVO EN MIS DONACIONES
(13, 12, 30, 18, 1, CURDATE() - INTERVAL 3 DAY, 'EN_TRASLADO', NULL),

-- 14. ENTREGADA (Sofía López - Donante 5 -> Centro Los Piletones 21) - DESTACADA EN LANDING Y MIS DONACIONES
(14, 13, 12, 21, NULL, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 20 DAY, 'ENTREGADA', NULL),

-- 15. ENTREGADA (Valentina García - Donante 7 -> Escuela Rural 10 [18]) - DESTACADA EN LANDING
(15, 8, 50, 18, NULL, LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 22 DAY, 'ENTREGADA', NULL),

-- 16. EN_TRASLADO (Sofía López - Donante 5 -> Comedor Escobar 17, Camión 3 IJ 789 KL) - SEGUIMIENTO EN VIVO EN MIS DONACIONES
(16, 14, 22, 17, NULL, CURDATE() - INTERVAL 2 DAY, 'EN_TRASLADO', NULL),

-- 17. EN_TRASLADO (Camila Torres - Donante 9 -> Hospital Gandulfo 19, Camión 4 MN 012 OP)
(17, 15, 40, 19, NULL, CURDATE() - INTERVAL 2 DAY, 'EN_TRASLADO', NULL),

-- 18. EN_TRASLADO (Camila Torres - Donante 9 -> Hogar San Martín 20, Camión 4 MN 012 OP)
(18, 15, 41, 20, NULL, CURDATE() - INTERVAL 2 DAY, 'EN_TRASLADO', NULL),

-- 19. EN_TRASLADO (Valentina García - Donante 7 -> Hospital Gandulfo 19, Camión 3 IJ 789 KL)
(19, 16, 20, 19, NULL, CURDATE() - INTERVAL 1 DAY, 'EN_TRASLADO', NULL),

-- 20. EN_TRASLADO (Diego Ramírez - Donante 8 -> Hogar San Martín 20, Camión 3 IJ 789 KL)
(20, 17, 21, 20, NULL, CURDATE() - INTERVAL 1 DAY, 'EN_TRASLADO', NULL),

-- 21. EN_DEPOSITO (El Ahorro - Donante 14, Alimentos no perecederos)
(21, 18, 10, NULL, NULL, CURDATE() - INTERVAL 1 DAY, 'EN_DEPOSITO', NULL);

-- --------------------------------------------------------------------
-- INSERCIÓN: BIENES DONADOS (Con fotos de Unsplash y magnitudes)
-- --------------------------------------------------------------------
INSERT INTO `bien` (`id`, `id_donacion_segmentada`, `id_subcategoria`, `descripcion`, `foto`, `magnitud`, `cantidad`, `perecedero`, `es_nuevo`, `fecha_vencimiento`) VALUES
-- Donación 1: Frescos en depósito (Laura Gómez)
(1, 1, 11, 'Sachets de leche entera 1L', 'https://images.unsplash.com/photo-1550583724-b2692b85b150?q=80&w=800', 'unidades', 25, TRUE, TRUE, CURDATE() + INTERVAL 15 DAY),
(2, 1, 11, 'Potes de dulce de leche 400g', 'https://images.unsplash.com/photo-1589301760014-d929f3979dbc?q=80&w=800', 'unidades', 15, TRUE, TRUE, CURDATE() + INTERVAL 30 DAY),

-- Donación 2: Mobiliario en depósito (Martín Rodríguez)
(3, 2, 30, 'Sillas ergonómicas de oficina tapizadas', 'https://images.unsplash.com/photo-1503602642458-232111445657?q=80&w=800', 'unidades', 10, FALSE, FALSE, NULL),

-- Donación 3: Asignación realizada (Abrigo TechCorp)
(4, 3, 20, 'Camperas de pluma e impermeables talle L/XL', 'https://images.unsplash.com/photo-1544022613-e87ca75a784a?q=80&w=800', 'unidades', 30, FALSE, TRUE, NULL),

-- Donación 4: Lista para entregar (Fideos El Ahorro)
(5, 4, 10, 'Paquetes de fideos spaghetti 500g', 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=800', 'paquetes', 30, FALSE, TRUE, CURDATE() + INTERVAL 180 DAY),

-- Donación 5: En traslado (Pupitres Arcos Plateados)
(6, 5, 31, 'Pupitres dobles de madera reforzada', 'https://images.unsplash.com/photo-1524758631624-e2822e304c36?q=80&w=800', 'unidades', 12, FALSE, FALSE, NULL),

-- Donación 6: Entregada (Fideos El Ahorro -> Comedor Escobar) -> DESTACADA EN LANDING #1
(7, 6, 10, '100 paquetes de fideos', 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=800', 'paquetes', 100, FALSE, TRUE, CURDATE() + INTERVAL 150 DAY),

-- Donación 7: Entregada (Sillas Martín Rodríguez -> Escuela Rural 10) -> DESTACADA EN LANDING #2
(8, 7, 30, 'Lote de 15 sillas escolares', 'https://images.unsplash.com/photo-1524758631624-e2822e304c36?q=80&w=800', 'unidades', 15, FALSE, FALSE, NULL),

-- Donación 8: Entregada (Camperas TechCorp -> Hospital Gandulfo) -> DESTACADA EN LANDING #3
(9, 8, 20, '50 camperas de abrigo', 'https://images.unsplash.com/photo-1544022613-e87ca75a784a?q=80&w=800', 'unidades', 50, FALSE, TRUE, NULL),

-- Donación 9: Vencida
(10, 9, 11, 'Yogures bebibles sabor frutilla', 'https://images.unsplash.com/photo-1488477181946-6428a0291777?q=80&w=800', 'unidades', 30, TRUE, TRUE, CURDATE() - INTERVAL 5 DAY),

-- Donación 10: Entrega fallida
(11, 10, 20, 'Frazadas polares de 1 plaza y media', 'https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?q=80&w=800', 'unidades', 25, FALSE, TRUE, NULL),

-- Donación 11: En traslado (Laura Gómez -> Comedor Escobar)
(12, 11, 11, 'Hormas de queso cremoso y panes de manteca', 'https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?q=80&w=800', 'unidades', 20, TRUE, TRUE, CURDATE() + INTERVAL 20 DAY),

-- Donación 12: Entregada (Laura Gómez -> Hogar San Martín)
(13, 12, 40, 'Kits familiares de higiene y desinfección completa', 'https://images.unsplash.com/photo-1583947215259-38e31be8751f?q=80&w=800', 'unidades', 40, FALSE, TRUE, NULL),

-- Donación 13: En traslado (Martín Rodríguez -> Escuela Rural 10)
(14, 13, 30, 'Bancos individuales de estudio escolar de madera', 'https://images.unsplash.com/photo-1503602642458-232111445657?q=80&w=800', 'unidades', 15, FALSE, FALSE, NULL),

-- Donación 14: Entregada (Sofía López -> Centro Los Piletones)
(15, 14, 12, 'Bolsas de legumbres secas: lentejas y garbanzos 1kg', 'https://images.unsplash.com/photo-1515543237350-b3eea1ec8082?q=80&w=800', 'unidades', 60, FALSE, TRUE, CURDATE() + INTERVAL 200 DAY),

-- Donación 15: Entregada (Valentina García -> Escuela Rural 10)
(16, 15, 50, 'Mochilas escolares con kits de útiles y cuadernos', 'https://images.unsplash.com/photo-1546776310-eef45dd6d63c?q=80&w=800', 'unidades', 35, FALSE, TRUE, NULL),

-- Donación 16: En traslado (Sofía López -> Comedor Escobar)
(17, 16, 22, 'Lote de camperas y buzos infantiles de algodón', 'https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?q=80&w=800', 'unidades', 25, FALSE, TRUE, NULL),

-- Donación 17: En traslado (Camila Torres -> Hospital Gandulfo)
(18, 17, 40, 'Kits de insumos médicos e higiene hospitalaria', 'https://images.unsplash.com/photo-1583947215259-38e31be8751f?q=80&w=800', 'unidades', 30, FALSE, TRUE, NULL),

-- Donación 18: En traslado (Camila Torres -> Hogar San Martín)
(19, 18, 41, 'Jabones y productos de cuidado personal', 'https://images.unsplash.com/photo-1607611004199-6d9ff68ba973?q=80&w=800', 'unidades', 20, FALSE, TRUE, NULL),

-- Donación 19: En traslado (Valentina García -> Hospital Gandulfo)
(20, 19, 20, 'Frazadas térmicas y camperas para guardia hospitalaria', 'https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?q=80&w=800', 'unidades', 55, FALSE, TRUE, NULL),

-- Donación 20: En traslado (Diego Ramírez -> Hogar San Martín)
(21, 20, 21, 'Zapatillas deportivas escolares talles 28 al 36', 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?q=80&w=800', 'pares', 18, FALSE, TRUE, NULL),

-- Donación 21: En depósito (Supermercados El Ahorro - No perecederos)
(22, 21, 10, 'Paquetes de fideos y arroz 1kg para comedor', 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=800', 'paquetes', 80, FALSE, TRUE, CURDATE() + INTERVAL 240 DAY);

-- --------------------------------------------------------------------
-- INSERCIÓN: FOTOS DE DONACIONES ENTREGADAS (Para Landing Page)
-- Permite que destacar() y fotos() muestren la grilla visual de 3 fotos
-- --------------------------------------------------------------------
INSERT INTO `donacion_segmentada_fotos` (`id_donacion_segmentada`, `foto_url`) VALUES
(6, 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=800'),
(6, 'https://images.unsplash.com/photo-1612927601601-6638404737ce?q=80&w=800'),
(7, 'https://images.unsplash.com/photo-1503602642458-232111445657?q=80&w=800'),
(8, 'https://images.unsplash.com/photo-1539533018447-63fcce2678e3?q=80&w=800'),
(12, 'https://images.unsplash.com/photo-1583947215259-38e31be8751f?q=80&w=800'),
(14, 'https://images.unsplash.com/photo-1515543237350-b3eea1ec8082?q=80&w=800'),
(15, 'https://images.unsplash.com/photo-1546776310-eef45dd6d63c?q=80&w=800');

-- --------------------------------------------------------------------
-- INSERCIÓN: TRAZABILIDAD DE ESTADOS (Auditoría cronológica)
-- Las donaciones ENTREGADAS usan fechas del mes actual para que la query
-- de la Landing (YEAR(h.fecha) = :anio AND MONTH(h.fecha) = :mes) las encuentre.
-- --------------------------------------------------------------------
INSERT INTO `registro_estado` (`id_donacion_segmentada`, `estado`, `fecha`) VALUES
-- Donación 1 (EN_DEPOSITO - Laura Gómez)
(1, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY),

-- Donación 2 (EN_DEPOSITO - Martín Rodríguez)
(2, 'EN_DEPOSITO', NOW() - INTERVAL 4 DAY),

-- Donación 3 (ASIGNACION_REALIZADA - TechCorp)
(3, 'EN_DEPOSITO', NOW() - INTERVAL 5 DAY),
(3, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 3 DAY),

-- Donación 4 (LISTA_PARA_ENTREGAR - El Ahorro)
(4, 'EN_DEPOSITO', NOW() - INTERVAL 6 DAY),
(4, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 4 DAY),
(4, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 1 DAY),

-- Donación 5 (EN_TRASLADO - Arcos Plateados)
(5, 'EN_DEPOSITO', NOW() - INTERVAL 7 DAY),
(5, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 5 DAY),
(5, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 2 DAY),
(5, 'EN_TRASLADO', NOW() - INTERVAL 3 HOUR),

-- Donación 6 (ENTREGADA - Comedor Escobar Sonrisas) -> DESTACADA #1
(6, 'EN_DEPOSITO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 10 DAY),
(6, 'ASIGNACION_REALIZADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 8 DAY),
(6, 'LISTA_PARA_ENTREGAR', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 4 DAY),
(6, 'EN_TRASLADO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 3 DAY),
(6, 'ENTREGADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 2 DAY + INTERVAL 2 HOUR),

-- Donación 7 (ENTREGADA - Escuela Rural N° 10 - Martín Rodríguez) -> DESTACADA #2
(7, 'EN_DEPOSITO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 12 DAY),
(7, 'ASIGNACION_REALIZADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 9 DAY),
(7, 'LISTA_PARA_ENTREGAR', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 6 DAY),
(7, 'EN_TRASLADO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 5 DAY),
(7, 'ENTREGADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 4 DAY + INTERVAL 3 HOUR),

-- Donación 8 (ENTREGADA - Hospital Gandulfo - TechCorp) -> DESTACADA #3
(8, 'EN_DEPOSITO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 15 DAY),
(8, 'ASIGNACION_REALIZADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 12 DAY),
(8, 'LISTA_PARA_ENTREGAR', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 9 DAY),
(8, 'EN_TRASLADO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 8 DAY),
(8, 'ENTREGADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 7 DAY + INTERVAL 4 HOUR),

-- Donación 9 (VENCIDA)
(9, 'EN_DEPOSITO', NOW() - INTERVAL 16 DAY),
(9, 'VENCIDA', NOW() - INTERVAL 5 DAY),

-- Donación 10 (ENTREGA_FALLIDA - Hogar San Martín)
(10, 'EN_DEPOSITO', NOW() - INTERVAL 5 DAY),
(10, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 4 DAY),
(10, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 3 DAY),
(10, 'EN_TRASLADO', NOW() - INTERVAL 2 DAY),
(10, 'ENTREGA_FALLIDA', NOW() - INTERVAL 2 DAY + INTERVAL 5 HOUR),

-- Donación 11 (EN_TRASLADO - Laura Gómez -> Comedor Escobar con Camión 1)
(11, 'EN_DEPOSITO', NOW() - INTERVAL 3 DAY),
(11, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 2 DAY),
(11, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 1 DAY),
(11, 'EN_TRASLADO', NOW() - INTERVAL 2 HOUR),

-- Donación 12 (ENTREGADA - Hogar San Martín - Laura Gómez) -> DESTACADA #4
(12, 'EN_DEPOSITO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 18 DAY),
(12, 'ASIGNACION_REALIZADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 15 DAY),
(12, 'LISTA_PARA_ENTREGAR', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 13 DAY),
(12, 'EN_TRASLADO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 12 DAY),
(12, 'ENTREGADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 11 DAY + INTERVAL 5 HOUR),

-- Donación 13 (EN_TRASLADO - Martín Rodríguez -> Escuela Rural 10 con Camión 2)
(13, 'EN_DEPOSITO', NOW() - INTERVAL 3 DAY),
(13, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 2 DAY),
(13, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 1 DAY),
(13, 'EN_TRASLADO', NOW() - INTERVAL 1 HOUR),

-- Donación 14 (ENTREGADA - Centro Los Piletones - Sofía López) -> DESTACADA #5
(14, 'EN_DEPOSITO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 20 DAY),
(14, 'ASIGNACION_REALIZADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 17 DAY),
(14, 'LISTA_PARA_ENTREGAR', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 16 DAY),
(14, 'EN_TRASLADO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 15 DAY),
(14, 'ENTREGADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 14 DAY + INTERVAL 4 HOUR),

-- Donación 15 (ENTREGADA - Escuela Rural N° 10 - Valentina García)
(15, 'EN_DEPOSITO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 22 DAY),
(15, 'ASIGNACION_REALIZADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 20 DAY),
(15, 'LISTA_PARA_ENTREGAR', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 19 DAY),
(15, 'EN_TRASLADO', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 18 DAY),
(15, 'ENTREGADA', LAST_DAY(NOW() - INTERVAL 1 MONTH) - INTERVAL 17 DAY + INTERVAL 5 HOUR),

-- Donación 16 (EN_TRASLADO - Sofía López -> Comedor Escobar con Camión 3)
(16, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY),
(16, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 1 DAY),
(16, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 12 HOUR),
(16, 'EN_TRASLADO', NOW() - INTERVAL 45 MINUTE),

-- Donación 17 (EN_TRASLADO - Camila Torres -> Hospital Gandulfo con Camión 4)
(17, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY),
(17, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 1 DAY),
(17, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 10 HOUR),
(17, 'EN_TRASLADO', NOW() - INTERVAL 3 HOUR),

-- Donación 18 (EN_TRASLADO - Camila Torres -> Hogar San Martín con Camión 4)
(18, 'EN_DEPOSITO', NOW() - INTERVAL 2 DAY),
(18, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 1 DAY),
(18, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 10 HOUR),
(18, 'EN_TRASLADO', NOW() - INTERVAL 3 HOUR),

-- Donación 19 (EN_TRASLADO - Valentina García -> Hospital Gandulfo con Camión 3)
(19, 'EN_DEPOSITO', NOW() - INTERVAL 1 DAY),
(19, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 18 HOUR),
(19, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 8 HOUR),
(19, 'EN_TRASLADO', NOW() - INTERVAL 1 HOUR),

-- Donación 20 (EN_TRASLADO - Diego Ramírez -> Hogar San Martín con Camión 3)
(20, 'EN_DEPOSITO', NOW() - INTERVAL 1 DAY),
(20, 'ASIGNACION_REALIZADA', NOW() - INTERVAL 18 HOUR),
(20, 'LISTA_PARA_ENTREGAR', NOW() - INTERVAL 8 HOUR),
(20, 'EN_TRASLADO', NOW() - INTERVAL 1 HOUR),

-- Donación 21 (EN_DEPOSITO - Supermercados El Ahorro)
(21, 'EN_DEPOSITO', NOW() - INTERVAL 1 DAY);

-- --------------------------------------------------------------------
-- INSERCIÓN: MEDIOS DE CONTACTO Y NOTIFICACIONES
-- Cada notificación apunta OBLIGATORIAMENTE a un id_medio válido.
-- --------------------------------------------------------------------
INSERT INTO `medio_contacto` (`id`, `id_usuario`, `medio`, `tipo`, `predeterminado`) VALUES
-- Administradores (alertas operativas e incidencias logisticas)
(30, 1, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(31, 2, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
-- Donantes Personas Humanas (todos los EMAIL apuntan al correo real de pruebas/demo)
(1, 3, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(2, 3, '+54 11 5555-1234', 'WHATSAPP', b'0'),
(3, 4, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(4, 4, '+54 11 5555-5678', 'WHATSAPP', b'0'),
(5, 5, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(6, 6, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(7, 7, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(8, 8, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(9, 9, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(10, 10, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(11, 11, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(12, 12, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
-- Donantes Empresas
(13, 13, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(14, 14, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(15, 15, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(16, 16, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
-- Entidades Beneficiarias
(17, 17, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(18, 18, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(19, 19, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(20, 20, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(21, 23, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(22, 24, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(23, 25, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(24, 26, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(25, 27, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(26, 28, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(27, 29, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(28, 30, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1'),
(29, 31, 'lucasarielrodriguez2019@gmail.com', 'EMAIL', b'1');

INSERT INTO `notificacion` (`id`, `id_usuario`, `id_medio`, `titulo_mensaje`, `contenido_mensaje`, `completada`, `fecha_creacion`) VALUES
-- Notificaciones para Laura Gómez (ID 3)
(1, 3, 1, '¡Misión Cumplida!', 'Felicitaciones Laura, has completado la misión "Primera Donación" y sumaste una nueva insignia a tu perfil.', b'1', NOW() - INTERVAL 6 DAY),
(2, 3, 1, 'Donación entregada con éxito', '¡Gran noticia! Tu donación #12 de kits de higiene fue recibida y agradecida por el Hogar de Niños San Martín.', b'1', NOW() - INTERVAL 4 DAY),
(3, 3, 1, 'Donación ingresada al depósito', 'Tu donación #11 de alimentos frescos fue clasificada y almacenada en el depósito central.', b'1', NOW() - INTERVAL 3 DAY),
(4, 3, 2, 'Donación en traslado en tiempo real', 'Tu donación #11 está en camino hacia Comedor Escobar Sonrisas a bordo del camión AB 123 CD. ¡Podés ver el recorrido en vivo desde Mis Donaciones!', b'1', NOW() - INTERVAL 2 HOUR),
(5, 3, 1, '¡Puesto #1 en el Ranking Mensual!', '¡Increíble impacto solidario! Actualmente lideras el Ranking de Donantes con 8 misiones cumplidas.', b'1', NOW() - INTERVAL 1 HOUR),

-- Notificaciones para Martín Rodríguez (ID 4)
(6, 4, 3, '¡Misión Cumplida!', 'Completaste con éxito la misión "Primera Ayuda". ¡Gracias por ser parte del cambio!', b'1', NOW() - INTERVAL 5 DAY),
(7, 4, 3, 'Donación entregada', 'Las 20 sillas escolares (donación #7) llegaron a la Escuela Rural N° 10 de Luján.', b'1', NOW() - INTERVAL 2 DAY),
(8, 4, 4, 'Camión en camino', 'Tu donación #13 de bancos escolares está viajando a destino en el camión EF 456 GH. Consultá su posición en el mapa interactivo.', b'1', NOW() - INTERVAL 1 HOUR),
(9, 4, 3, 'Donación en depósito', 'Tu donación #2 de sillas tapizadas se encuentra en el depósito lista para asignación.', b'1', NOW() - INTERVAL 4 DAY),

-- Notificaciones para Sofía López (ID 5)
(10, 5, 5, 'Donación entregada con éxito', 'Tu donación #14 de legumbres secas llegó exitosamente al Centro Comunitario Los Piletones.', b'1', NOW() - INTERVAL 5 DAY),
(11, 5, 5, '¡Racha Imparable de Donaciones!', 'Has alcanzado 3 meses consecutivos donando en DonaTrack. ¡Desbloqueaste la insignia Donante Frecuente!', b'1', NOW() - INTERVAL 3 DAY),
(12, 5, 5, 'Donación en camino', 'El camión IJ 789 KL ya partió con tu donación #16 de abrigo infantil hacia Comedor Escobar Sonrisas.', b'1', NOW() - INTERVAL 40 MINUTE),

-- Notificaciones para Lucas Fernández (ID 6)
(13, 6, 6, '¡Top 3 en el Ranking!', 'Felicitaciones Lucas, te encuentras en el podio mensual en la posición #3 con 5 misiones completadas.', b'1', NOW() - INTERVAL 1 DAY),
(14, 6, 6, 'Aviso sobre entrega', 'El móvil se presentó en el Hogar San Martín pero la institución se encontraba cerrada. Reprogramaremos el envío a la brevedad.', b'1', NOW() - INTERVAL 2 DAY),

-- Notificaciones para TechCorp S.A. (ID 13)
(15, 13, 13, 'Donación entregada en Hospital Gandulfo', 'El lote corporativo de 50 camperas invernales (donación #8) fue entregado para abrigar a los pacientes.', b'1', NOW() - INTERVAL 3 DAY),
(16, 13, 13, 'Asignación de donación corporativa', 'Tu donación #3 fue asignada para suplir la necesidad prioritaria del Hospital Gandulfo.', b'1', NOW() - INTERVAL 2 DAY),
(17, 13, 13, 'Reconocimiento Empresa Transformadora', 'TechCorp S.A. ha alcanzado la categoría máxima del programa de incentivos por su continuo compromiso comunitario.', b'1', NOW() - INTERVAL 1 DAY),

-- Notificaciones para Entidades Beneficiarias
(18, 17, 17, 'Nuevo envío en camino', 'El camión patente AB 123 CD está en viaje hacia tu sede con donaciones de alimentos frescos.', b'0', NOW() - INTERVAL 2 HOUR),
(19, 18, 18, 'Donación recibida confirmada', 'Se ha registrado la entrega exitosa de 20 sillas para aula en la Escuela Rural N° 10.', b'1', NOW() - INTERVAL 2 DAY),
(20, 19, 19, 'Donación asignada a tu institución', 'Se han asignado 30 camperas invernales donadas por TechCorp S.A.', b'0', NOW() - INTERVAL 3 DAY),
(21, 20, 20, 'Donación entregada con fotos', 'La donación #12 de kits familiares de higiene ha sido recibida satisfactoriamente.', b'1', NOW() - INTERVAL 4 DAY),

-- Nuevas notificaciones para Laura Gómez (ID 3) para pruebas de scroll y paginación
(22, 3, 1, '¡Ascenso a categoría Transformador!', '¡Enhorabuena Laura! Gracias a tu dedicación y consistencia has ascendido al nivel máximo de donante.', b'1', NOW() - INTERVAL 30 MINUTE),
(23, 3, 2, 'Confirmación de recepción en depósito', 'Tu donación de abrigo infantil ha sido recibida y revisada por nuestro equipo de logística.', b'1', NOW() - INTERVAL 5 HOUR),
(24, 3, 1, 'Nueva necesidad urgente publicada', 'El Comedor Escobar Sonrisas ha publicado una necesidad urgente de alimentos frescos. ¡Tu ayuda es clave!', b'1', NOW() - INTERVAL 12 HOUR),
(25, 3, 1, 'Nueva misión disponible: Manos a la obra', 'Se ha habilitado una nueva misión mensual: realiza 2 donaciones antes de fin de mes para ganar una insignia exclusiva.', b'1', NOW() - INTERVAL 1 DAY),
(26, 3, 2, 'Reporte de impacto solidario', 'Este mes tus donaciones beneficiaron a más de 120 personas en 3 comedores comunitarios. ¡Gracias por ser parte!', b'1', NOW() - INTERVAL 2 DAY),
(27, 3, 1, 'Recordatorio de seguimiento', 'La entrega de tu donación anterior cuenta con fotos de los beneficiarios disponibles para ver en tu panel.', b'1', NOW() - INTERVAL 5 DAY),

-- Notificaciones para los restantes donantes del seed (para que todos tengan contenido en la campanita)
(28, 7, 7, 'Entrega en camino', 'Tu donación #19 de frazadas y abrigo está en camino hacia Hospital Gandulfo a bordo del camión IJ 789 KL.', b'1', NOW() - INTERVAL 1 HOUR),
(29, 8, 8, 'Entrega en camino', 'Tu donación #20 de zapatillas escolares está en viaje hacia Hogar de Niños San Martín en el camión IJ 789 KL.', b'1', NOW() - INTERVAL 1 HOUR),
(30, 9, 9, 'Envíos en traslado', 'Tus donaciones #17 y #18 ya salieron en el camión MN 012 OP hacia Hospital Gandulfo y Hogar San Martín.', b'1', NOW() - INTERVAL 3 HOUR),
(31, 10, 10, '¡Bienvenido a DonaTrack!', 'Gracias por sumarte como donante. Desde tu panel podés registrar donaciones y seguir su impacto.', b'1', NOW() - INTERVAL 4 DAY),
(32, 11, 11, '¡Bienvenido a DonaTrack!', 'Tu cuenta de donante está activa. Consultá tus misiones disponibles para ganar tu primera insignia.', b'1', NOW() - INTERVAL 5 DAY),
(33, 12, 12, '¡Bienvenido a DonaTrack!', 'Ya podés publicar donaciones y ver el mapa de entregas realizadas por la comunidad.', b'1', NOW() - INTERVAL 6 DAY),
(34, 14, 14, 'Donación lista para entregar', 'Tu donación #4 de 80 paquetes de fideos fue asignada al Comedor Escobar Sonrisas y está lista para despacho.', b'1', NOW() - INTERVAL 1 DAY),
(35, 15, 15, 'Entrega en camino', 'Tu donación #5 de pupitres escolares está en traslado hacia Escuela Rural N° 10 en el camión AB 123 CD.', b'1', NOW() - INTERVAL 3 HOUR),
(36, 16, 16, '¡Bienvenido a DonaTrack!', 'Gracias Fundación Solidaria por sumarse. Desde Mis Incentivos pueden seguir el impacto mensual.', b'1', NOW() - INTERVAL 7 DAY);

-- --------------------------------------------------------------------
-- 2. TABLAS Y DATOS DE INCENTIVOS Y GAMIFICACIÓN (dentro de donatrack_db)
-- La entidad Donante de servicio-incentivos mapea a `donante_incentivo`
-- para convivir con `donante` de servicio-donaciones sin colisiones.
-- --------------------------------------------------------------------

DROP TABLE IF EXISTS `ranking_item`;
DROP TABLE IF EXISTS `ranking`;
DROP TABLE IF EXISTS `donacion`;
DROP TABLE IF EXISTS `insignia`;
DROP TABLE IF EXISTS `mision`;
DROP TABLE IF EXISTS `donante_incentivo`;
DROP TABLE IF EXISTS `categoria_donante`;

CREATE TABLE `categoria_donante` (
  `id_categoria` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(50) NOT NULL,
  `orden` INT NOT NULL,
  `activa` BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (`id_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `insignia` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(255) NOT NULL,
  `descripcion` TEXT NOT NULL,
  `foto` TEXT NOT NULL,
  `fecha` DATE DEFAULT NULL,
  `id_donante` BIGINT DEFAULT NULL,
  `url_publicacion` VARCHAR(512) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `mision` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `nombre` VARCHAR(50) NOT NULL,
  `descripcion` VARCHAR(255) NOT NULL,
  `id_insignia` BIGINT NOT NULL UNIQUE,
  `cantidad_total` INT NOT NULL,
  `tipo_mision` VARCHAR(30) NOT NULL,
  `sig_mision` BIGINT DEFAULT NULL,
  `id_categoria_donante` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_mision_insignia` FOREIGN KEY (`id_insignia`) REFERENCES `insignia` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_mision_categoria` FOREIGN KEY (`id_categoria_donante`) REFERENCES `categoria_donante` (`id_categoria`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `donante_incentivo` (
  `id` BIGINT NOT NULL,
  `nombre` VARCHAR(50) NOT NULL,
  `comienzo_racha` DATE DEFAULT NULL,
  `id_categoria` BIGINT DEFAULT NULL,
  `insignias_visibles` BOOLEAN NOT NULL DEFAULT TRUE,
  `ultimo_mes_donacion` DATE DEFAULT NULL,
  `id_mision_actual` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_donante_incentivos_cat` FOREIGN KEY (`id_categoria`) REFERENCES `categoria_donante` (`id_categoria`),
  CONSTRAINT `fk_donante_mision_actual` FOREIGN KEY (`id_mision_actual`) REFERENCES `mision` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `donacion` (
  `id` BIGINT NOT NULL,
  `id_donante` BIGINT DEFAULT NULL,
  `donante_id` BIGINT DEFAULT NULL,
  `categoria` VARCHAR(50) DEFAULT NULL,
  `estado` VARCHAR(50) DEFAULT NULL,
  `fecha` DATE DEFAULT NULL,
  `cantidad_items` INT NOT NULL DEFAULT 1,
  `en_mision_actual` BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_donacion_incentivos_donante` FOREIGN KEY (`id_donante`) REFERENCES `donante_incentivo` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ranking` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `fecha` DATE NOT NULL UNIQUE,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ranking_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `id_ranking` BIGINT NOT NULL,
  `posicion` INT NOT NULL,
  `donante_id` BIGINT NOT NULL,
  `nombre` VARCHAR(50) NOT NULL,
  `misiones_completadas` INT NOT NULL,
  `es_top3` BOOLEAN NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_ranking_item_ranking` FOREIGN KEY (`id_ranking`) REFERENCES `ranking` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------------
-- INSERCIÓN: INCENTIVOS - CATEGORÍAS, INSIGNIAS Y MISIONES
-- --------------------------------------------------------------------
INSERT INTO `categoria_donante` (`id_categoria`, `nombre`, `orden`, `activa`) VALUES
(1, 'Colaborador', 1, TRUE),
(2, 'Sostenedor', 2, TRUE),
(3, 'Transformador', 3, TRUE);

-- Insignias molde para las misiones
INSERT INTO `insignia` (`id`, `nombre`, `descripcion`, `foto`, `fecha`, `id_donante`, `url_publicacion`) VALUES
(1, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', NULL, NULL, NULL),
(2, 'Donante Frecuente', 'Otorgada por donar durante 3 meses consecutivos', 'https://api.dicebear.com/7.x/icons/svg?icon=heart&backgroundColor=ef4444', NULL, NULL, NULL),
(3, 'Hábil Donador', 'Otorgada por realizar una donación individual de 50 o más bienes', 'https://api.dicebear.com/7.x/icons/svg?icon=box&backgroundColor=10b981', NULL, NULL, NULL),
(4, 'Donaciones Exitosas', 'Otorgada cuando 10 donaciones son recibidas con éxito por entidades', 'https://api.dicebear.com/7.x/icons/svg?icon=check&backgroundColor=3b82f6', NULL, NULL, NULL),
(5, 'Completitud Solidaria', 'Otorgada por realizar donaciones en 3 categorías diferentes', 'https://api.dicebear.com/7.x/icons/svg?icon=layers&backgroundColor=8b5cf6', NULL, NULL, NULL);

-- Misiones asociadas a categorías
INSERT INTO `mision` (`id`, `nombre`, `descripcion`, `id_insignia`, `cantidad_total`, `tipo_mision`, `sig_mision`, `id_categoria_donante`) VALUES
(1, 'Primera Ayuda', 'Realiza tu primera donación en DonaTrack', 1, 1, 'DONACIONES_EXITOSAS', 2, 1),
(2, 'Gran Aporte', 'Dona 50 o más artículos en una misma entrega', 3, 50, 'HABIL_DONADOR', 3, 1),
(3, 'Racha Constante', 'Realiza al menos una donación por 3 meses consecutivos', 2, 3, 'RACHA', 4, 2),
(4, 'Variedad Solidaria', 'Realiza donaciones en 3 categorías distintas', 5, 3, 'COMPLETITUD', 5, 2),
(5, 'Impacto Transformador', 'Logra 10 donaciones entregadas exitosamente', 4, 10, 'DONACIONES_EXITOSAS', NULL, 3);

-- Donantes en el servicio de incentivos con sus niveles
INSERT INTO `donante_incentivo` (`id`, `nombre`, `comienzo_racha`, `id_categoria`, `insignias_visibles`, `ultimo_mes_donacion`) VALUES
(3, 'Laura Gómez', DATE_SUB(CURDATE(), INTERVAL 3 MONTH), 3, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),         -- Transformadora (Top 1)
(4, 'Martín Rodríguez', DATE_SUB(CURDATE(), INTERVAL 1 MONTH), 2, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),    -- Sostenedor (Racha 2/3)
(5, 'Sofía López', DATE_SUB(CURDATE(), INTERVAL 3 MONTH), 3, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),         -- Transformadora (Top 2)
(6, 'Lucas Fernández', DATE_SUB(CURDATE(), INTERVAL 1 MONTH), 2, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),     -- Sostenedor (Racha 2/3)
(7, 'Valentina García', NULL, 1, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),                                     -- Colaboradora
(8, 'Diego Ramírez', NULL, 1, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),                                        -- Colaborador
(9, 'Camila Torres', NULL, 1, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),
(10, 'Facundo Díaz', NULL, 1, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),
(11, 'Florencia Ruiz', NULL, 1, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),
(12, 'Matías Benítez', NULL, 1, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),
(13, 'TechCorp S.A.', DATE_SUB(CURDATE(), INTERVAL 4 MONTH), 3, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),      -- Empresa Transformadora (Top 3)
(14, 'Supermercados El Ahorro', DATE_SUB(CURDATE(), INTERVAL 4 MONTH), 3, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),
(15, 'Arcos Plateados S.A.', DATE_SUB(CURDATE(), INTERVAL 1 MONTH), 2, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01')),
(16, 'Fundación Solidaria', NULL, 1, TRUE, DATE_FORMAT(CURDATE(), '%Y-%m-01'));

-- Misión actual de cada donante (Flujo 8): Valentina queda en "Gran Aporte" para mostrar el ascenso a Sostenedor
UPDATE `donante_incentivo` SET `id_mision_actual` = 2 WHERE `id` = 7;
UPDATE `donante_incentivo` SET `id_mision_actual` = 1 WHERE `id` IN (8, 9, 10, 11, 12, 16);
UPDATE `donante_incentivo` SET `id_mision_actual` = 3 WHERE `id` IN (4, 6, 15);
UPDATE `donante_incentivo` SET `id_mision_actual` = 5 WHERE `id` IN (3, 5, 13, 14);

-- Insignias obtenidas por los donantes (fechas consistentes con el ranking del mes actual)
INSERT INTO `insignia` (`id`, `nombre`, `descripcion`, `foto`, `fecha`, `id_donante`, `url_publicacion`) VALUES
(101, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 3, NULL),
(102, 'Hábil Donador', 'Otorgada por realizar una donación individual de 50 o más bienes', 'https://api.dicebear.com/7.x/icons/svg?icon=box&backgroundColor=10b981', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 3, NULL),
(103, 'Donante Frecuente', 'Otorgada por donar durante 3 meses consecutivos', 'https://api.dicebear.com/7.x/icons/svg?icon=heart&backgroundColor=ef4444', CURDATE(), 3, NULL),
(104, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 4, NULL),
(105, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 5, NULL),
(106, 'Donante Frecuente', 'Otorgada por donar durante 3 meses consecutivos', 'https://api.dicebear.com/7.x/icons/svg?icon=heart&backgroundColor=ef4444', CURDATE(), 5, NULL),
(107, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 6, NULL),
(108, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 13, NULL),
(109, 'Hábil Donador', 'Otorgada por aporte corporativo masivo', 'https://api.dicebear.com/7.x/icons/svg?icon=box&backgroundColor=10b981', CURDATE(), 13, NULL),
(110, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 14, NULL),
(111, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 15, NULL),
(112, 'Primera Donación', 'Otorgada por realizar la primera donación en la plataforma', 'https://api.dicebear.com/7.x/icons/svg?icon=star&backgroundColor=f59e0b', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-15'), 7, NULL);

-- Donaciones registradas en incentivos (correlacionadas con donacion_segmentada.id reales de donatrack_db)
INSERT INTO `donacion` (`id`, `id_donante`, `donante_id`, `categoria`, `estado`, `fecha`, `cantidad_items`) VALUES
(1, 3, NULL, 'Alimentos', 'EN_DEPOSITO', CURDATE() - INTERVAL 2 DAY, 40),
(2, 4, NULL, 'Mobiliario', 'EN_DEPOSITO', CURDATE() - INTERVAL 4 DAY, 10),
(6, 14, 17, 'Alimentos', 'ENTREGADA', LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 10 DAY, 100),
(7, 4, 18, 'Mobiliario', 'ENTREGADA', LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 12 DAY, 20),
(8, 13, 19, 'Indumentaria', 'ENTREGADA', LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 15 DAY, 50),
(10, 6, 20, 'Indumentaria', 'FALLIDA', CURDATE() - INTERVAL 5 DAY, 25),
(12, 3, 20, 'Higiene Personal', 'ENTREGADA', LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 18 DAY, 40),
(14, 5, 21, 'Alimentos', 'ENTREGADA', LAST_DAY(CURDATE() - INTERVAL 1 MONTH) - INTERVAL 20 DAY, 60),
(11, 3, 17, 'Alimentos', 'EN_DEPOSITO', CURDATE() - INTERVAL 3 DAY, 20),
(13, 4, 18, 'Mobiliario', 'EN_DEPOSITO', CURDATE() - INTERVAL 3 DAY, 15),
(16, 5, 17, 'Indumentaria', 'EN_DEPOSITO', CURDATE() - INTERVAL 2 DAY, 25),
(17, 9, 19, 'Higiene Personal', 'EN_DEPOSITO', CURDATE() - INTERVAL 2 DAY, 30),
(18, 9, 20, 'Higiene Personal', 'EN_DEPOSITO', CURDATE() - INTERVAL 2 DAY, 20),
(19, 7, 19, 'Indumentaria', 'EN_DEPOSITO', CURDATE() - INTERVAL 1 DAY, 55),
(20, 8, 20, 'Indumentaria', 'EN_DEPOSITO', CURDATE() - INTERVAL 1 DAY, 18),
(21, 14, NULL, 'Alimentos', 'EN_DEPOSITO', CURDATE() - INTERVAL 1 DAY, 80);

-- Historial entregado adicional para métricas consistentes en múltiples meses (incl. Lucas con entrega previa y falla #10)
INSERT INTO `donacion` (`id`, `id_donante`, `donante_id`, `categoria`, `estado`, `fecha`, `cantidad_items`, `en_mision_actual`) VALUES
(15, 7, 18, 'Educación y Librería', 'ENTREGADA', CURDATE() - INTERVAL 8 DAY, 12, FALSE),
(9001, 7, 21, 'Alimentos', 'ENTREGADA', DATE_SUB(CURDATE(), INTERVAL 2 MONTH), 20, FALSE),
(9002, 6, 18, 'Indumentaria', 'ENTREGADA', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-12'), 15, FALSE),
(9003, 3, 17, 'Alimentos', 'ENTREGADA', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 30, FALSE),
(9004, 5, 17, 'Indumentaria', 'ENTREGADA', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 18, FALSE),
(9005, 4, 18, 'Mobiliario', 'ENTREGADA', DATE_FORMAT(CURDATE(), '%Y-%m-01'), 12, FALSE);

-- --------------------------------------------------------------------
-- INSERCIÓN: RANKINGS MENSUALES CONSISTENTES
-- El backend busca por el primer día del mes: LocalDate.of(anio, mes, 1)
-- --------------------------------------------------------------------
INSERT INTO `ranking` (`id`, `fecha`) VALUES
(1, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '%Y-%m-01')),
(2, DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 MONTH), '%Y-%m-01')),
(3, DATE_FORMAT(CURDATE(), '%Y-%m-01'));

-- Ranking Actual (Mes en curso) - 100% consistente con insignias y cálculo determinístico
INSERT INTO `ranking_item` (`id_ranking`, `posicion`, `donante_id`, `nombre`, `misiones_completadas`, `es_top3`) VALUES
(3, 1, 3, 'Laura Gómez', 3, TRUE),
(3, 2, 5, 'Sofía López', 2, TRUE),
(3, 3, 13, 'TechCorp S.A.', 2, TRUE),
(3, 4, 4, 'Martín Rodríguez', 1, FALSE),
(3, 5, 6, 'Lucas Fernández', 1, FALSE),
(3, 6, 14, 'Supermercados El Ahorro', 1, FALSE),
(3, 7, 15, 'Arcos Plateados S.A.', 1, FALSE);

-- Ranking Anterior (Mes pasado - M-1)
INSERT INTO `ranking_item` (`id_ranking`, `posicion`, `donante_id`, `nombre`, `misiones_completadas`, `es_top3`) VALUES
(2, 1, 5, 'Sofía López', 7, TRUE),
(2, 2, 3, 'Laura Gómez', 6, TRUE),
(2, 3, 14, 'Supermercados El Ahorro', 5, TRUE),
(2, 4, 4, 'Martín Rodríguez', 3, FALSE),
(2, 5, 6, 'Lucas Fernández', 3, FALSE),
(2, 6, 13, 'TechCorp S.A.', 2, FALSE);

-- Ranking Histórico (Dos meses atrás - M-2)
INSERT INTO `ranking_item` (`id_ranking`, `posicion`, `donante_id`, `nombre`, `misiones_completadas`, `es_top3`) VALUES
(1, 1, 3, 'Laura Gómez', 5, TRUE),
(1, 2, 13, 'TechCorp S.A.', 4, TRUE),
(1, 3, 5, 'Sofía López', 3, TRUE),
(1, 4, 4, 'Martín Rodríguez', 2, FALSE);

SET FOREIGN_KEY_CHECKS = 1;

-- ====================================================================
-- FIN DEL SCRIPT SEED MYSQL
-- ====================================================================
