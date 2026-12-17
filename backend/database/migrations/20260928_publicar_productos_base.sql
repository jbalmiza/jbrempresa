BEGIN;

-- Las Bases creadas en la carga inicial se publican desde el alta del tipo.
-- Solo se modifica la versión activa de productos cuyo vínculo pertenece a un tipo activo.
UPDATE productos p
SET pro_vis_cat = true
FROM tipos_articulo t
WHERE t.emp_id = p.emp_id AND t.tia_pro_base_id = p.pro_id
  AND t.tia_cla = 'PRODUCTO' AND t.tia_act = true AND p.pro_act = true
  AND p.pro_vis_cat = false;

COMMIT;
