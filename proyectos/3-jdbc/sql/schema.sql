-- =============================================================
--  Base de datos "agenda" para los apuntes de JDBC
--  Relación 1-N: un GRUPO tiene muchos CONTACTOS
--  (un contacto puede no tener grupo: grupo_id NULL)
-- =============================================================
USE agenda;

CREATE TABLE IF NOT EXISTS grupo (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS contacto (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    fecha_alta DATE         NOT NULL,
    grupo_id   INT          NULL,
    CONSTRAINT fk_contacto_grupo FOREIGN KEY (grupo_id) REFERENCES grupo (id)
);

INSERT INTO grupo (nombre) VALUES ('Clase'), ('Familia'), ('Trabajo');

INSERT INTO contacto (nombre, email, fecha_alta, grupo_id) VALUES
    ('Ana López',  'ana@mail.com',   '2026-09-15', 1),
    ('Luis Pérez', 'luis@mail.com',  '2026-10-01', 1),
    ('Marta Ruiz', 'marta@mail.com', '2026-10-20', 2),
    ('Pablo Gil',  'pablo@mail.com', '2026-11-05', 3),
    ('Sara Mena',  'sara@mail.com',  '2026-11-20', NULL);

-- Procedimiento almacenado (teoria/T8): cuántos contactos tiene un grupo
DELIMITER $$
CREATE PROCEDURE contar_por_grupo(IN p_grupo VARCHAR(50), OUT p_total INT)
BEGIN
    SELECT COUNT(*) INTO p_total
    FROM contacto c JOIN grupo g ON c.grupo_id = g.id
    WHERE g.nombre = p_grupo;
END$$
DELIMITER ;
