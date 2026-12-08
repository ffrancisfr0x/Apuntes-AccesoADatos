-- Lo ejecuta Hibernate SOLO con hbm2ddl.auto = create / create-drop, justo después de crear las tablas.
-- Los nombres de tablas y columnas son los de las anotaciones @Table / @Column / @JoinTable.
INSERT INTO dueno (nombre, telefono) VALUES ('Laura Gómez', '600111222'), ('Carlos Ruiz', '600333444'), ('Elena Martín', '600555666');
INSERT INTO mascota (nombre, especie, fecha_nacimiento, peso, dueno_id) VALUES ('Toby', 'PERRO', '2019-03-10', 12.5, 1), ('Misha', 'GATO', '2021-07-22', 4.2, 1), ('Rocky', 'PERRO', '2015-11-02', 30.0, 2), ('Nube', 'CONEJO', '2023-02-14', 1.8, 3), ('Luna', 'GATO', '2020-05-30', 3.9, 3);
INSERT INTO vacuna (nombre) VALUES ('Rabia'), ('Moquillo'), ('Leucemia felina');
INSERT INTO mascota_vacuna (mascota_id, vacuna_id) VALUES (1, 1), (1, 2), (3, 1), (2, 3);
