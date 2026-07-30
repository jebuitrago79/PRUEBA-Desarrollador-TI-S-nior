-- Datos de prueba. Se ejecuta después de que Hibernate crea el esquema
-- (spring.jpa.defer-datasource-initialization = true).
--
-- No se fijan ids explícitos: las columnas son IDENTITY y forzarlas desincroniza
-- el contador, de modo que el primer INSERT posterior falla por clave duplicada.
-- Las llaves foráneas se resuelven por número de póliza.

INSERT INTO poliza (numero_poliza, tipo, estado, vigencia_inicio, vigencia_fin, meses_vigencia,
                    canon_mensual, prima, numero_renovaciones)
VALUES ('POL-IND-0001', 'INDIVIDUAL', 'VIGENTE',   DATE '2026-01-01', DATE '2027-01-01', 12, 1800000.00, 21600000.00, 0),
       ('POL-IND-0002', 'INDIVIDUAL', 'CANCELADA', DATE '2025-06-01', DATE '2026-06-01', 12, 1200000.00, 14400000.00, 0),
       ('POL-COL-0001', 'COLECTIVA',  'VIGENTE',   DATE '2026-02-01', DATE '2027-02-01', 12, 3500000.00, 42000000.00, 0),
       ('POL-COL-0002', 'COLECTIVA',  'RENOVADA',  DATE '2026-03-01', DATE '2026-09-01',  6, 4500000.00, 27000000.00, 1);

INSERT INTO riesgo (poliza_id, documento_arrendatario, nombre_arrendatario, direccion_inmueble,
                    canon_mensual, estado, fecha_inclusion, fecha_cancelacion)
VALUES ((SELECT id FROM poliza WHERE numero_poliza = 'POL-IND-0001'),
        '1020304050', 'Laura Gomez Rincon', 'Calle 45 # 12-30, Bogota',
        1800000.00, 'ACTIVO', DATE '2026-01-01', NULL),

       ((SELECT id FROM poliza WHERE numero_poliza = 'POL-IND-0002'),
        '1098765432', 'Andres Parra Molina', 'Carrera 7 # 80-15, Bogota',
        1200000.00, 'CANCELADO', DATE '2025-06-01', DATE '2025-11-15'),

       ((SELECT id FROM poliza WHERE numero_poliza = 'POL-COL-0001'),
        '52147896', 'Marcela Ruiz Ortega', 'Transversal 22 # 100-40, Bogota',
        900000.00, 'ACTIVO', DATE '2026-02-01', NULL),

       ((SELECT id FROM poliza WHERE numero_poliza = 'POL-COL-0001'),
        '79856214', 'Julian Castro Peña', 'Avenida 68 # 40-12, Bogota',
        1100000.00, 'ACTIVO', DATE '2026-02-01', NULL),

       ((SELECT id FROM poliza WHERE numero_poliza = 'POL-COL-0001'),
        '1015478963', 'Paola Nieto Cardenas', 'Calle 134 # 9-50, Bogota',
        1500000.00, 'ACTIVO', DATE '2026-02-15', NULL),

       ((SELECT id FROM poliza WHERE numero_poliza = 'POL-COL-0002'),
        '80123456', 'Ricardo Salazar Vega', 'Calle 26 # 68-35, Bogota',
        2000000.00, 'ACTIVO', DATE '2026-03-01', NULL),

       ((SELECT id FROM poliza WHERE numero_poliza = 'POL-COL-0002'),
        '41258963', 'Sandra Betancur Lopez', 'Carrera 15 # 93-60, Bogota',
        2500000.00, 'ACTIVO', DATE '2026-03-01', NULL);
