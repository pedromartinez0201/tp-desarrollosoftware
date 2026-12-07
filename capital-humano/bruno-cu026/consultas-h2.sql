-- =====================================================================
-- CU026 - Consultas para la consola H2 (http://localhost:8080/h2-console)
-- JDBC URL: jdbc:h2:mem:capitalhumanodb   Usuario: sa   Contraseña: (vacía)
--
-- Cambiá el id del cuestionario según la ronda de Bruno:
--   01 -> 10   02 -> 1   03 -> 2   04 -> 7   05 -> 8   06 -> 9
-- Para seleccionar una sola consulta: marcala con el mouse y Run Selected.
-- =====================================================================

-- A. Estado de todos los cuestionarios
SELECT c.id, ca.numero_candidato, ca.apellido, ca.nombre, c.estado, c.cantidad_accesos,
       c.cantidad_preguntas_por_bloque, c.fecha_creacion, c.fecha_inicio, c.fecha_fin, c.fecha_cambio_estado
FROM cuestionarios c JOIN candidatos ca ON ca.id = c.candidato_id
ORDER BY c.id;

-- B. Opciones y ponderación de cada pregunta
SELECT p.id_pregunta, p.nombre AS pregunta, i.id AS item_opcion_id, i.descripcion, po.ponderacion
FROM ponderacion_opcion po
JOIN pregunta p ON p.id_pregunta = po.id_pregunta
JOIN items_opcion i ON i.id = po.id_item_opcion
ORDER BY p.nombre, i.orden;

-- C. Bloques generados y sus preguntas (pasos 3, 1.C)
SELECT b.id AS bloque_id, b.numero, b.completado, bp.orden, p.nombre, p.enunciado
FROM bloques_cuestionario b
JOIN bloque_preguntas bp ON bp.bloque_id = b.id
JOIN pregunta p ON p.id_pregunta = bp.pregunta_id
WHERE b.cuestionario_id = 10
ORDER BY b.numero, bp.orden;

-- D. Respuestas del candidato (paso 7)
SELECT b.numero AS bloque, p.nombre AS pregunta, i.descripcion AS respuesta,
       po.ponderacion, r.fecha_respuesta
FROM respuestas_candidato r
JOIN bloques_cuestionario b ON b.id = r.bloque_id
JOIN ponderacion_opcion po ON po.id_ponderacion_opcion = r.ponderacion_opcion_id
JOIN pregunta p ON p.id_pregunta = po.id_pregunta
JOIN items_opcion i ON i.id = po.id_item_opcion
WHERE b.cuestionario_id = 10
ORDER BY b.numero, p.nombre;

-- E. Nota (3) calculada a mano: total de cada factor = suma / 2
SELECT co.nombre AS competencia, f.nombre AS factor,
       CAST(SUM(po.ponderacion) AS DECIMAL(6, 2)) AS suma,
       CAST(SUM(po.ponderacion) / 2 AS DECIMAL(6, 2)) AS total_factor
FROM respuestas_candidato r
JOIN bloques_cuestionario b ON b.id = r.bloque_id
JOIN ponderacion_opcion po ON po.id_ponderacion_opcion = r.ponderacion_opcion_id
JOIN pregunta p ON p.id_pregunta = po.id_pregunta
JOIN factores f ON f.id = p.id_factor
JOIN competencias co ON co.id = f.competencia_id
WHERE b.cuestionario_id = 10
GROUP BY co.nombre, f.nombre
ORDER BY co.nombre;

-- F. Resultados guardados por competencia (paso 8)
SELECT co.nombre AS competencia, r.puntaje_obtenido, r.puntaje_requerido, r.fecha_calculo
FROM resultados r JOIN competencias co ON co.id = r.competencia_id
WHERE r.cuestionario_id = 10;
