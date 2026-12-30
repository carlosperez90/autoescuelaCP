-- Datos iniciales: se ejecutan al crear la base de datos (después de que
-- Hibernate cree las tablas). Las contraseñas están hasheadas con BCrypt
-- ($2a$10$...); las contraseñas en claro son:
--   admin   -> admin123   (ROLE_ADMIN)
--   usuario -> usuario123 (ROLE_USER)
-- Los INSERT son idempotentes: solo añaden el usuario si aún no existe,
-- por lo que pueden ejecutarse en cada arranque sin duplicar datos.
INSERT INTO usuario (username, password, rol, enabled)
SELECT 'admin', '$2a$10$R9RvzAL1WMB/Ta/rYs89lu4i/YX7hOhoVoBBeF/pdTuffuIOZTDku', 'ADMIN', 1
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'admin');

INSERT INTO usuario (username, password, rol, enabled)
SELECT 'usuario', '$2a$10$GwKT/btKdGtd2nFFE03xyOjRCRyMpFEWBox.JbvJdet53ZubflcHS', 'USER', 1
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'usuario');

-- Especialidades: todas las combinaciones posibles de TipoEspecialidad
-- (TEORIA, PRACTICO) x TipoCarnet (B1, C1, A2, A4) = 8 filas.
-- Idempotentes: solo se insertan las parejas que aún no existen.
INSERT INTO especialidad (nombre, carnet)
SELECT 'TEORIA', 'B1'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'TEORIA' AND carnet = 'B1');

INSERT INTO especialidad (nombre, carnet)
SELECT 'TEORIA', 'C1'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'TEORIA' AND carnet = 'C1');

INSERT INTO especialidad (nombre, carnet)
SELECT 'TEORIA', 'A2'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'TEORIA' AND carnet = 'A2');

INSERT INTO especialidad (nombre, carnet)
SELECT 'TEORIA', 'A4'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'TEORIA' AND carnet = 'A4');

INSERT INTO especialidad (nombre, carnet)
SELECT 'PRACTICO', 'B1'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'PRACTICO' AND carnet = 'B1');

INSERT INTO especialidad (nombre, carnet)
SELECT 'PRACTICO', 'C1'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'PRACTICO' AND carnet = 'C1');

INSERT INTO especialidad (nombre, carnet)
SELECT 'PRACTICO', 'A2'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'PRACTICO' AND carnet = 'A2');

INSERT INTO especialidad (nombre, carnet)
SELECT 'PRACTICO', 'A4'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'PRACTICO' AND carnet = 'A4');

