-- Datos de ejemplo cargados al iniciar (H2 en memoria)
-- Prima = canon mensual x meses de vigencia

-- Póliza 1: INDIVIDUAL activa con su único riesgo
INSERT INTO polizas (id, numero, tipo, estado, tomador, fecha_inicio, fecha_fin, meses_vigencia, valor_canon, valor_prima, version)
VALUES (1, 'IND-0001', 'INDIVIDUAL', 'ACTIVA', 'Carlos Pérez', DATE '2026-01-01', DATE '2027-01-01', 12, 1500000.00, 18000000.00, 0);

-- Póliza 2: COLECTIVA activa (inmobiliaria) con dos riesgos
INSERT INTO polizas (id, numero, tipo, estado, tomador, fecha_inicio, fecha_fin, meses_vigencia, valor_canon, valor_prima, version)
VALUES (2, 'COL-0001', 'COLECTIVA', 'ACTIVA', 'Inmobiliaria Andes S.A.S.', DATE '2026-03-01', DATE '2027-03-01', 12, 2000000.00, 24000000.00, 0);

-- Póliza 3: COLECTIVA cancelada (para probar la regla de no renovación)
INSERT INTO polizas (id, numero, tipo, estado, tomador, fecha_inicio, fecha_fin, meses_vigencia, valor_canon, valor_prima, version)
VALUES (3, 'COL-0002', 'COLECTIVA', 'CANCELADA', 'Administración Torres del Parque', DATE '2025-06-01', DATE '2026-06-01', 12, 1800000.00, 21600000.00, 0);

-- Póliza 4: INDIVIDUAL activa, 6 meses
INSERT INTO polizas (id, numero, tipo, estado, tomador, fecha_inicio, fecha_fin, meses_vigencia, valor_canon, valor_prima, version)
VALUES (4, 'IND-0002', 'INDIVIDUAL', 'ACTIVA', 'Laura Gómez', DATE '2026-07-01', DATE '2027-01-01', 6, 1200000.00, 7200000.00, 0);

INSERT INTO riesgos (id, poliza_id, direccion_inmueble, arrendatario, arrendador, estado, fecha_creacion)
VALUES (1, 1, 'Cra 7 # 72-10 Apto 301, Bogotá', 'Carlos Pérez', 'María Rodríguez', 'ACTIVO', TIMESTAMP '2026-01-01 08:00:00');

INSERT INTO riesgos (id, poliza_id, direccion_inmueble, arrendatario, arrendador, estado, fecha_creacion)
VALUES (2, 2, 'Calle 100 # 15-20 Apto 502, Bogotá', 'Andrés Torres', 'Jorge Silva', 'ACTIVO', TIMESTAMP '2026-03-01 08:00:00');

INSERT INTO riesgos (id, poliza_id, direccion_inmueble, arrendatario, arrendador, estado, fecha_creacion)
VALUES (3, 2, 'Av 19 # 120-45 Casa 3, Bogotá', 'Paula Moreno', 'Jorge Silva', 'ACTIVO', TIMESTAMP '2026-03-01 08:00:00');

INSERT INTO riesgos (id, poliza_id, direccion_inmueble, arrendatario, arrendador, estado, fecha_creacion, fecha_cancelacion)
VALUES (4, 3, 'Calle 53 # 24-30 Apto 201, Bogotá', 'Diego Ramírez', 'Ana Castro', 'CANCELADO', TIMESTAMP '2025-06-01 08:00:00', TIMESTAMP '2026-02-01 10:00:00');

INSERT INTO riesgos (id, poliza_id, direccion_inmueble, arrendatario, arrendador, estado, fecha_creacion)
VALUES (5, 4, 'Cra 15 # 85-12 Apto 1102, Bogotá', 'Laura Gómez', 'Pedro Niño', 'ACTIVO', TIMESTAMP '2026-07-01 08:00:00');

-- Reinicia las secuencias para que los nuevos registros no choquen con los de ejemplo
ALTER TABLE polizas ALTER COLUMN id RESTART WITH 100;
ALTER TABLE riesgos ALTER COLUMN id RESTART WITH 100;
