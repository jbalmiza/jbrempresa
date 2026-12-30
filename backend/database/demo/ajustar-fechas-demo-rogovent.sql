-- Coloca en fechas reales las tareas que la demo de Rogovent ha marcado como terminadas o en curso. La asignación automática
-- siempre planifica hacia el futuro; este ajuste sitúa el trabajo de los pedidos finalizados el primer día laborable después
-- de su fecha y el trabajo en curso hoy, desde el inicio del horario de cada agenda. Como en la asignación, los servicios
-- empiezan cuando termina la fabricación de los productos del mismo pedido. Recalcula ocupación y reservas.
BEGIN;
CREATE TEMP TABLE ajuste ON COMMIT DROP AS
WITH tareas AS (
  SELECT t.tar_id, t.res_id, t.rag_id, t.tar_dur_min, t.tar_est, t.tar_tip, d.dov_id, t.tar_ini_pre,
         CASE WHEN d.dov_est = 'FINALIZADO'
              THEN d.dov_fec + 1 + CASE EXTRACT(ISODOW FROM d.dov_fec + 1) WHEN 6 THEN 2 WHEN 7 THEN 1 ELSE 0 END
              ELSE CURRENT_DATE END AS dia
    FROM tareas_reserva t
    JOIN reservas r ON r.res_id = t.res_id AND r.emp_id = t.emp_id
    JOIN documentos_venta d ON d.dov_id = r.dov_id AND d.emp_id = r.emp_id
   WHERE t.emp_id = 5 AND d.dov_tip = 'PED' AND t.tar_est IN ('FINALIZADO', 'EN_CURSO')
), con_inicio AS (
  SELECT x.*, x.dia + COALESCE((SELECT MIN(h.hor_ini) FROM horarios_recurso h WHERE h.emp_id = 5 AND h.rag_id = x.rag_id
                                 AND h.hor_dia = EXTRACT(ISODOW FROM x.dia) AND h.hor_act), TIME '08:00') AS apertura
    FROM tareas x
), productos AS (
  SELECT c.*, c.apertura + make_interval(mins => COALESCE(SUM(c.tar_dur_min) OVER (PARTITION BY c.dov_id, c.rag_id
           ORDER BY c.tar_ini_pre, c.tar_id ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING), 0)::int) AS ini
    FROM con_inicio c WHERE c.tar_tip = 'PRODUCTO'
), fin_fabricacion AS (
  SELECT dov_id, MAX(ini + make_interval(mins => tar_dur_min)) AS fin FROM productos GROUP BY dov_id
), servicios AS (
  SELECT c.*, GREATEST(c.apertura, COALESCE(f.fin, c.apertura))
           + make_interval(mins => COALESCE(SUM(c.tar_dur_min) OVER (PARTITION BY c.dov_id, c.rag_id
           ORDER BY c.tar_ini_pre, c.tar_id ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING), 0)::int) AS ini
    FROM con_inicio c LEFT JOIN fin_fabricacion f ON f.dov_id = c.dov_id WHERE c.tar_tip <> 'PRODUCTO'
)
SELECT tar_id, res_id, rag_id, tar_est, ini, ini + make_interval(mins => tar_dur_min) AS fin FROM productos
UNION ALL
SELECT tar_id, res_id, rag_id, tar_est, ini, ini + make_interval(mins => tar_dur_min) AS fin FROM servicios;

UPDATE reserva_recursos r SET rer_ini_ocu = a.ini, rer_fin_ocu = a.fin
  FROM ajuste a WHERE r.emp_id = 5 AND r.res_id = a.res_id AND r.rag_id = a.rag_id;
UPDATE tareas_reserva t SET tar_ini_pre = a.ini, tar_fin_pre = a.fin, tar_ini_rea = a.ini,
       tar_fin_rea = CASE WHEN a.tar_est = 'FINALIZADO' THEN a.fin END
  FROM ajuste a WHERE t.tar_id = a.tar_id;
UPDATE reservas r SET res_ini = x.ini, res_fin = x.fin
  FROM (SELECT res_id, MIN(tar_ini_pre) ini, MAX(tar_fin_pre) fin FROM tareas_reserva WHERE emp_id = 5 GROUP BY res_id) x
 WHERE r.emp_id = 5 AND r.res_id = x.res_id;
COMMIT;
