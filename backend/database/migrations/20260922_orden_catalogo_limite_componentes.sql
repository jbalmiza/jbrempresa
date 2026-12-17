ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_ord_cat INTEGER;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_max_cmp_adi INTEGER;
ALTER TABLE productos DROP CONSTRAINT IF EXISTS ck_productos_orden_catalogo;
ALTER TABLE productos ADD CONSTRAINT ck_productos_orden_catalogo CHECK (pro_ord_cat IS NULL OR pro_ord_cat >= 1);
ALTER TABLE productos DROP CONSTRAINT IF EXISTS ck_productos_max_componentes;
ALTER TABLE productos ADD CONSTRAINT ck_productos_max_componentes CHECK (pro_max_cmp_adi IS NULL OR pro_max_cmp_adi >= 0);

DO $$
DECLARE t RECORD; origen productos%ROWTYPE; nuevo_id BIGINT; nombre_base TEXT; descripcion_base TEXT;
BEGIN
  FOR t IN SELECT tia_nom FROM tipos_articulo WHERE emp_id=1 AND tia_cla='PRODUCTO' AND tia_act=TRUE ORDER BY tia_id LOOP
    IF NOT EXISTS (SELECT 1 FROM productos WHERE emp_id=1 AND pro_act=TRUE AND pro_tip_pro=t.tia_nom AND LOWER(pro_nom) LIKE '% base') THEN
      SELECT * INTO origen FROM productos WHERE emp_id=1 AND pro_act=TRUE AND pro_tip_pro=t.tia_nom ORDER BY pro_pre_fin,pro_id LIMIT 1;
      IF FOUND THEN
        SELECT COALESCE(MAX(pro_id),0)+1 INTO nuevo_id FROM productos;
        nombre_base:=CASE UPPER(t.tia_nom) WHEN 'PIZZAS' THEN 'Pizza base' WHEN 'BOCADILLOS' THEN 'Bocadillo base' WHEN 'HAMBURGUESAS' THEN 'Hamburguesa base' ELSE INITCAP(t.tia_nom)||' base' END;
        descripcion_base:=CASE UPPER(t.tia_nom) WHEN 'PIZZAS' THEN 'Base con tomate y mozzarella para personalizar' WHEN 'BOCADILLOS' THEN 'Pan de bocadillo para personalizar' WHEN 'HAMBURGUESAS' THEN 'Pan y carne de vaca para personalizar' ELSE 'Producto base para personalizar' END;
        INSERT INTO productos SELECT (jsonb_populate_record(NULL::productos,to_jsonb(origen)||jsonb_build_object('pro_id',nuevo_id,'pro_id_his',1,'pro_tip_mov','A','pro_cau_mov','Alta de producto base','pro_nom',nombre_base,'pro_des',descripcion_base,'pro_sub_cat','Productos base','pro_ord_cat',1,'pro_max_cmp_adi',2,'pro_iva_com',COALESCE(origen.pro_iva_com,0),'pro_des_com',COALESCE(origen.pro_des_com,0),'pro_tot_com',ROUND(origen.pro_pre_com*(1-COALESCE(origen.pro_des_com,0)/100)*(1+COALESCE(origen.pro_iva_com,0)/100),2),'pro_obs','Producto base configurable','pro_usu_mov','SISTEMA','pro_fec_mov',CURRENT_TIMESTAMP))).*;
        INSERT INTO productos_componentes(emp_id,pro_id,pro_id_his,cmp_id,prc_can)
        SELECT 1,nuevo_id,1,c.cmp_id,1 FROM componentes c
        WHERE c.emp_id=1 AND c.cmp_act=TRUE AND ((UPPER(t.tia_nom)='PIZZAS' AND c.cmp_nom IN ('Masa de pizza','Tomate triturado','Mozzarella')) OR (UPPER(t.tia_nom)='BOCADILLOS' AND c.cmp_nom='Pan de bocadillo') OR (UPPER(t.tia_nom)='HAMBURGUESAS' AND c.cmp_nom IN ('Pan de hamburguesa','Carne de vaca')));
      END IF;
    END IF;
  END LOOP;
END $$;

UPDATE productos SET pro_iva_com=COALESCE(pro_iva_com,0),pro_des_com=COALESCE(pro_des_com,0),
 pro_tot_com=ROUND(pro_pre_com*(1-COALESCE(pro_des_com,0)/100)*(1+COALESCE(pro_iva_com,0)/100),2)
WHERE emp_id=1 AND pro_act=TRUE AND LOWER(pro_nom) IN ('bocadillo base','hamburguesa base','pizza base');
