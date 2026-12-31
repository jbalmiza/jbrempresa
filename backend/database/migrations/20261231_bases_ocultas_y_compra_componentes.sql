-- Decisiones del 31/12/2026:
-- 1) Los productos Base creados automáticamente por cada tipo nacen ocultos en el catálogo; se ocultan los existentes salvo
--    la Pizza base de la Pizzería, que se publica para su promoción de los jueves.
-- 2) Las líneas de compra admiten un componente (compras_detalle.cmp_id); al recibirse entran en su stock.
BEGIN;

ALTER TABLE compras_detalle ADD COLUMN IF NOT EXISTS cmp_id BIGINT;

UPDATE productos p SET pro_vis_cat = FALSE, pro_usu_mov = 'SISTEMA', pro_fec_mov = CURRENT_TIMESTAMP
  FROM tipos_articulo t
 WHERE t.tia_pro_base_id = p.pro_id AND t.emp_id = p.emp_id AND p.pro_act AND p.pro_vis_cat
   AND LOWER(p.pro_nom) <> 'pizza base';

COMMIT;
