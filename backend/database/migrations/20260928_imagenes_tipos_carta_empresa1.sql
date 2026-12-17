-- Seis fotografías de tipos nuevos de la carta de Pizzería La Esquina.
-- Archivos bajo data/imagenes/empresa-1/tipos; también quedan registrados
-- como Adjuntos principales para su consulta/gestión con el componente común.
BEGIN;

CREATE TEMP TABLE imagenes_carta_tipo (
  nombre text PRIMARY KEY,
  archivo text NOT NULL,
  bytes bigint NOT NULL
) ON COMMIT DROP;
INSERT INTO imagenes_carta_tipo VALUES
 ('ENSALADAS','ensaladas.png',2346860),
 ('GUARNICIONES','guarniciones.png',2351567),
 ('KEBABS','kebabs.png',2353810),
 ('POLLOS ASADOS','pollos-asados.png',2490947),
 ('RACIONES','raciones.png',2438269),
 ('SANDWICHES','sandwiches.png',2332723);

DO $$ BEGIN
 IF (SELECT count(*) FROM tipos_articulo t JOIN imagenes_carta_tipo i ON t.tia_nom=i.nombre
     WHERE t.emp_id=1 AND t.tia_cla='PRODUCTO' AND t.tia_act=true) <> 6 THEN
   RAISE EXCEPTION 'Falta algún tipo de producto de la carta de empresa 1';
 END IF;
END $$;

UPDATE adjuntos a SET adj_pri=false
FROM tipos_articulo t JOIN imagenes_carta_tipo i ON t.tia_nom=i.nombre
WHERE t.emp_id=1 AND t.tia_cla='PRODUCTO' AND t.tia_act=true
  AND a.emp_id=1 AND a.adj_mod='PRODUCTOS' AND a.adj_tip_reg='TIPO_PRODUCTO'
  AND a.adj_reg_id=t.tia_id;

INSERT INTO adjuntos(emp_id,adj_mod,adj_tip_reg,adj_reg_id,adj_nom,adj_tip,
                     adj_nom_arc,adj_rut_rel,adj_mime,adj_tam,adj_usu_mov,
                     adj_fec_mov,adj_act,adj_pri)
SELECT 1,'PRODUCTOS','TIPO_PRODUCTO',t.tia_id,'Imagen de '||t.tia_nom,'ORIGINAL',
       i.archivo,'empresa-1/tipos/'||i.archivo,'image/png',i.bytes,
       'carga_carta',CURRENT_TIMESTAMP,true,true
FROM tipos_articulo t JOIN imagenes_carta_tipo i ON t.tia_nom=i.nombre
WHERE t.emp_id=1 AND t.tia_cla='PRODUCTO' AND t.tia_act=true
 AND NOT EXISTS (SELECT 1 FROM adjuntos a WHERE a.emp_id=1 AND a.adj_mod='PRODUCTOS'
                 AND a.adj_tip_reg='TIPO_PRODUCTO' AND a.adj_reg_id=t.tia_id
                 AND a.adj_rut_rel='empresa-1/tipos/'||i.archivo);

UPDATE adjuntos a SET adj_pri=true
FROM tipos_articulo t JOIN imagenes_carta_tipo i ON t.tia_nom=i.nombre
WHERE t.emp_id=1 AND t.tia_cla='PRODUCTO' AND t.tia_act=true
 AND a.emp_id=1 AND a.adj_mod='PRODUCTOS' AND a.adj_tip_reg='TIPO_PRODUCTO'
 AND a.adj_reg_id=t.tia_id AND a.adj_rut_rel='empresa-1/tipos/'||i.archivo;

UPDATE tipos_articulo t SET tia_ima=i.archivo
FROM imagenes_carta_tipo i
WHERE t.emp_id=1 AND t.tia_cla='PRODUCTO' AND t.tia_act=true AND t.tia_nom=i.nombre;

COMMIT;
