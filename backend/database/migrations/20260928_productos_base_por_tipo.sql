BEGIN;

ALTER TABLE tipos_articulo ADD COLUMN IF NOT EXISTS tia_pro_base_id BIGINT;

-- Se reutiliza la Pizza base ya configurada para la promoción del jueves.
UPDATE tipos_articulo t
SET tia_pro_base_id = p.pro_id
FROM productos p
WHERE t.tia_cla = 'PRODUCTO' AND t.tia_act = true AND t.tia_pro_base_id IS NULL
  AND p.emp_id = t.emp_id AND p.pro_tip_pro = t.tia_nom AND p.pro_act = true
  AND lower(p.pro_nom) = 'pizza base' AND lower(t.tia_nom) = 'pizzas';

WITH pendientes AS (
  SELECT t.tia_id, t.emp_id, t.tia_nom,
         (SELECT COALESCE(MAX(pro_id), 0) FROM productos)
           + row_number() OVER (ORDER BY t.emp_id, t.tia_id) AS nuevo_id,
         CASE lower(t.tia_nom)
           WHEN 'bocadillos' THEN 'Bocadillo Base'
           WHEN 'hamburguesas' THEN 'Hamburguesa Base'
           WHEN 'ensaladas' THEN 'Ensalada Base'
           WHEN 'guarniciones' THEN 'Guarnición Base'
           WHEN 'kebabs' THEN 'Kebab Base'
           WHEN 'pollos asados' THEN 'Pollo asado Base'
           WHEN 'raciones' THEN 'Ración Base'
           WHEN 'sandwiches' THEN 'Sándwich Base'
           WHEN 'repuestos' THEN 'Repuesto Base'
           WHEN 'bebidas' THEN 'Bebida Base'
           WHEN 'carnes' THEN 'Carne Base'
           WHEN 'entrantes' THEN 'Entrante Base'
           WHEN 'pastas' THEN 'Pasta Base'
           WHEN 'pescados' THEN 'Pescado Base'
           WHEN 'postres' THEN 'Postre Base'
           WHEN 'vinos' THEN 'Vino Base'
           WHEN 'ingredientes' THEN 'Ingrediente Base'
           WHEN 'consumibles' THEN 'Consumible Base'
           WHEN 'limpieza' THEN 'Limpieza Base'
           WHEN 'productos' THEN 'Producto Base'
           ELSE initcap(t.tia_nom) || ' Base'
         END AS nombre_base
  FROM tipos_articulo t
  WHERE t.tia_cla = 'PRODUCTO' AND t.tia_act = true AND t.tia_pro_base_id IS NULL
), insertados AS (
  INSERT INTO productos (
    pro_id, pro_id_his, emp_id, pro_tip_mov, pro_cau_mov, pro_tip_pro, pro_nom,
    pro_cat, pro_sub_cat, pro_mar, pro_pre_com, pro_iva_com, pro_tot_com,
    pro_pre_ven, pro_pre_iva, pro_pre_fin, pro_sto_act, pro_sto_min,
    pro_uni_med, pro_con_sto, pro_vis_cat, pro_ord_cat, pro_ima, pro_dur_min,
    pro_usu_mov, pro_fec_mov, pro_act
  )
  SELECT nuevo_id, 1, emp_id, 'A', 'Alta automática del producto Base del tipo ' || tia_nom,
         tia_nom, nombre_base, tia_nom, tia_nom, 'Propio', 0, 0, 0,
         10, 0, 10, 0, 0, 'unidad', false, true, 1,
         'producto-predeterminado.png', 0, 'MIGRACION', CURRENT_TIMESTAMP, true
  FROM pendientes
  RETURNING pro_id
)
UPDATE tipos_articulo t
SET tia_pro_base_id = p.nuevo_id
FROM pendientes p
WHERE t.tia_id = p.tia_id AND EXISTS (SELECT 1 FROM insertados i WHERE i.pro_id = p.nuevo_id);

INSERT INTO mallas (mal_id, emp_id, mal_ent, mal_tip, mal_ref_id, mal_des,
                    mal_act, mal_usu_mov, mal_fec_mov)
SELECT nextval('mallas_mal_id_seq'), t.emp_id, 'PRODUCTOS', 'PRODUCTO',
       t.tia_pro_base_id, p.pro_des, true, 'MIGRACION', CURRENT_TIMESTAMP
FROM tipos_articulo t
JOIN productos p ON p.emp_id = t.emp_id AND p.pro_id = t.tia_pro_base_id AND p.pro_act = true
WHERE t.tia_cla = 'PRODUCTO' AND t.tia_act = true
  AND NOT EXISTS (SELECT 1 FROM mallas m WHERE m.emp_id = t.emp_id
                  AND m.mal_ent = 'PRODUCTOS' AND m.mal_ref_id = t.tia_pro_base_id);

COMMIT;
