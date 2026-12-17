BEGIN;

UPDATE productos p
SET pro_ord_cat = 1
FROM tipos_articulo t
WHERE t.emp_id = p.emp_id AND t.tia_pro_base_id = p.pro_id
  AND t.tia_cla = 'PRODUCTO' AND t.tia_act = true AND p.pro_act = true
  AND p.pro_ord_cat IS DISTINCT FROM 1;

COMMIT;
