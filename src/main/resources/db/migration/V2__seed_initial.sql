-- Datos iniciales minimos para operar. Cada insercion es idempotente para poder
-- aplicarse tambien sobre bases existentes (baseline en V1).

INSERT INTO school (NAME, NIT, CREATED_AT)
SELECT 'Institucion Educativa Scoolfy', '000000000-0', NOW(6) FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM school);

INSERT INTO campus (ID_SCHOOL, NAME, SHORT_NAME, NIT, OPERATIVE_STATUS)
SELECT s.ID, 'Sede principal', 'Principal', s.NIT, 'ACTIVE'
FROM school s
WHERE NOT EXISTS (SELECT 1 FROM campus)
ORDER BY s.ID
LIMIT 1;

INSERT INTO grade (GRADE_UNIT, GROUP_UNIT)
SELECT g.grade_unit, gr.group_unit
FROM (SELECT '6' AS grade_unit UNION ALL SELECT '7' UNION ALL SELECT '8'
      UNION ALL SELECT '9' UNION ALL SELECT '10' UNION ALL SELECT '11') g
CROSS JOIN (SELECT '1' AS group_unit UNION ALL SELECT '2' UNION ALL SELECT '3' UNION ALL SELECT '4') gr
WHERE NOT EXISTS (
    SELECT 1 FROM grade x WHERE x.GRADE_UNIT = g.grade_unit AND x.GROUP_UNIT = gr.group_unit
);

INSERT INTO role (NAME, DESCRIPTION)
SELECT 'ADMIN', 'Administrador: registro de estudiantes, asistencia y reportes' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM role WHERE NAME = 'ADMIN');

INSERT INTO role (NAME, DESCRIPTION)
SELECT 'GATE', 'Porteria: control de ingreso' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM role WHERE NAME = 'GATE');
