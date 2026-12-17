-- Sustituye exclusivamente el catálogo de prueba de Pizzería La Esquina (emp_id=1).
-- Ejecutar después de decidir qué hacer con los documentos de prueba que referencian
-- productos anteriores. Los precios proceden del folleto; los costes son estimaciones.
BEGIN;

ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_cmp_adi_incl integer;

CREATE TEMP TABLE carta_la_esquina (
  orden integer PRIMARY KEY,
  tipo text NOT NULL,
  nombre text NOT NULL,
  descripcion text NOT NULL DEFAULT '',
  precio numeric(12,2) NOT NULL,
  precio_media numeric(12,2),
  precio_entera numeric(12,2),
  solo_dia text,
  max_adicionales integer,
  ingredientes text NOT NULL DEFAULT ''
) ON COMMIT DROP;

INSERT INTO carta_la_esquina (orden,tipo,nombre,descripcion,precio,precio_media,precio_entera,solo_dia,max_adicionales,ingredientes) VALUES
 (1,'HAMBURGUESAS','Hamburguesa Simple','',4,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de vaca'),
 (2,'HAMBURGUESAS','Hamburguesa Completa','Tomate, cebolla caramelizada y lechuga.',5,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de vaca;Tomate fresco;Cebolla caramelizada;Lechuga'),
 (3,'HAMBURGUESAS','Hamburguesa de la Casa','Queso, huevo y bacon.',5,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de vaca;Queso;Huevo;Bacon'),
 (4,'HAMBURGUESAS','Hamburguesa Super','Tomate, cebolla caramelizada, lechuga, queso y bacon.',5,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de vaca;Tomate fresco;Cebolla caramelizada;Lechuga;Queso;Bacon'),
 (5,'HAMBURGUESAS','Hamburguesa Doble','Dos hamburguesas completas.',6,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de vaca;Tomate fresco;Cebolla caramelizada;Lechuga'),
 (6,'HAMBURGUESAS','Hamburguesa Pinchito Simple','',4,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de pinchito'),
 (7,'HAMBURGUESAS','Hamburguesa Pinchito Completa','Tomate, pimiento y bacon.',5,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de pinchito;Tomate fresco;Pimiento;Bacon'),
 (8,'HAMBURGUESAS','Hamburguesa XL Buey','Tomate, cebolla caramelizada, lechuga, queso y bacon.',6.50,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de buey;Tomate fresco;Cebolla caramelizada;Lechuga;Queso;Bacon'),
 (9,'HAMBURGUESAS','Hamburguesa Cheddar','Lechuga, tomate, cebolla caramelizada, pepinillo y queso cheddar.',6,NULL,NULL,NULL,NULL,'Pan de hamburguesa;Carne de vaca;Lechuga;Tomate fresco;Cebolla caramelizada;Pepinillo;Queso cheddar'),
 (10,'ENSALADAS','Ensalada mixta','',4,NULL,NULL,NULL,NULL,''),
 (11,'ENSALADAS','Ensalada tropical','',4.50,NULL,NULL,NULL,NULL,''),
 (12,'ENSALADAS','Ensaladilla rusa','',4,NULL,NULL,NULL,NULL,''),
 (13,'ENSALADAS','Ensaladilla de cangrejo','',4.50,NULL,NULL,NULL,NULL,''),
 (14,'ENSALADAS','Alioli','',2.50,NULL,NULL,NULL,NULL,''),
 (15,'ENSALADAS','Salsa de yogur','',2.50,NULL,NULL,NULL,NULL,''),
 (16,'ENSALADAS','Salsa picante','',1.50,NULL,NULL,NULL,NULL,''),
 (17,'POLLOS ASADOS','Pollo asado','Disponible los domingos.',6,6,10,'DOM',NULL,'Pollo'),
 (18,'GUARNICIONES','Patatas fritas','Media o entera.',3,3,5,NULL,NULL,'Patatas'),
 (19,'GUARNICIONES','Patatas con pimientos','Media o entera.',5.50,5.50,7,NULL,NULL,'Patatas;Pimiento'),
 (20,'GUARNICIONES','Berenjenas con miel','Media o entera.',5,5,7,NULL,NULL,'Berenjena;Miel'),
 (21,'GUARNICIONES','Pimientos fritos','Media o entera.',5,5,7,NULL,NULL,'Pimiento'),
 (22,'GUARNICIONES','Patatas cheddar','',5,NULL,NULL,NULL,NULL,'Patatas;Queso cheddar'),
 (23,'GUARNICIONES','Salchipapas','Patatas con salchicha.',5,NULL,NULL,NULL,NULL,'Patatas;Salchicha'),
 (24,'RACIONES','Flamenquín con patatas','',9,NULL,NULL,NULL,NULL,'Patatas'),
 (25,'RACIONES','San jacobo con patatas','',9,NULL,NULL,NULL,NULL,'Patatas'),
 (26,'RACIONES','Serranito empanado con patatas','',9,NULL,NULL,NULL,NULL,'Patatas'),
 (27,'RACIONES','Croquetas con patatas','',9,NULL,NULL,NULL,NULL,'Patatas'),
 (28,'RACIONES','Rollitos de salchichas con queso y patatas','',6,NULL,NULL,NULL,NULL,'Salchicha;Queso;Patatas'),
 (29,'RACIONES','Filete empanado con patatas','',9,NULL,NULL,NULL,NULL,'Patatas'),
 (30,'RACIONES','Alitas fritas','',6,NULL,NULL,NULL,NULL,'Pollo'),
 (31,'RACIONES','Muslitos fritos','',6,NULL,NULL,NULL,NULL,'Pollo'),
 (32,'KEBABS','Kebab Completo','',5,NULL,NULL,NULL,NULL,'Carne kebab'),
 (33,'KEBABS','Kebab Carne','',6,NULL,NULL,NULL,NULL,'Carne kebab'),
 (34,'KEBABS','Rollo Completo','',6,NULL,NULL,NULL,NULL,'Carne kebab'),
 (35,'KEBABS','Rollo Carne','',6,NULL,NULL,NULL,NULL,'Carne kebab'),
 (36,'KEBABS','Kebab Plato Completo','',9,NULL,NULL,NULL,NULL,'Carne kebab'),
 (37,'KEBABS','Kebab Plato Carne + Patatas','',9,NULL,NULL,NULL,NULL,'Carne kebab;Patatas'),
 (38,'BOCADILLOS','Montado de lomo','',4.50,NULL,NULL,NULL,NULL,'Pan de bocadillo;Lomo de cerdo'),
 (39,'BOCADILLOS','Serranito','Lomo, jamón y pimiento.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Lomo de cerdo;Jamón serrano;Pimiento'),
 (40,'BOCADILLOS','Campero','Lomo, jamón y mayonesa.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Lomo de cerdo;Jamón serrano;Mayonesa'),
 (41,'BOCADILLOS','Pepito','Pollo, lechuga, tomate y cebolla caramelizada.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Pollo;Lechuga;Tomate fresco;Cebolla caramelizada'),
 (42,'BOCADILLOS','Cohete','York, lechuga, tomate, atún y mayonesa.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Jamón cocido;Lechuga;Tomate fresco;Atún;Mayonesa'),
 (43,'BOCADILLOS','Luciano','Lomo, jamón, pimiento y tortilla.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Lomo de cerdo;Jamón serrano;Pimiento;Tortilla de patatas'),
 (44,'BOCADILLOS','Picanuca','Lomo, jamón, queso, tortilla y salchicha.',5.50,NULL,NULL,NULL,NULL,'Pan de bocadillo;Lomo de cerdo;Jamón serrano;Queso;Tortilla de patatas;Salchicha'),
 (45,'BOCADILLOS','Cocologo','Bacon, huevo y queso.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Bacon;Huevo;Queso'),
 (46,'BOCADILLOS','Malagueño','Pollo, York, queso y tomate.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Pollo;Jamón cocido;Queso;Tomate fresco'),
 (47,'BOCADILLOS','Alameato','Lomo, bacon y salchicha.',5,NULL,NULL,NULL,NULL,'Pan de bocadillo;Lomo de cerdo;Bacon;Salchicha'),
 (48,'BOCADILLOS','Nueva York','Lomo, bacon, tomate, queso cheddar y pepinillo.',5.50,NULL,NULL,NULL,NULL,'Pan de bocadillo;Lomo de cerdo;Bacon;Tomate fresco;Queso cheddar;Pepinillo'),
 (49,'PIZZAS','Margarita','Tomate, mozzarella y orégano.',7,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Orégano'),
 (50,'PIZZAS','Bacon','',7.50,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Bacon'),
 (51,'PIZZAS','Génova','York.',7.50,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón cocido'),
 (52,'PIZZAS','Romana','Jamón, champiñón y atún.',9,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón serrano;Champiñón;Atún'),
 (53,'PIZZAS','Pepperoni','',9,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Pepperoni'),
 (54,'PIZZAS','Turquía','Atún, carne kebab y champiñón.',9.50,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Atún;Carne kebab;Champiñón'),
 (55,'PIZZAS','Viena','Bacon, salchichas y champiñón.',9,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Bacon;Salchicha;Champiñón'),
 (56,'PIZZAS','Cuatro Quesos','Cuatro clases de queso.',9,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Gorgonzola;Parmesano;Emmental'),
 (57,'PIZZAS','Danubio','Salmón, gambas y aceitunas.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Salmón;Gambas;Aceitunas'),
 (58,'PIZZAS','Marinera','Atún, gambas y anchoas.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Atún;Gambas;Anchoas'),
 (59,'PIZZAS','Tropical','York, gambas, piña y maíz.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón cocido;Gambas;Piña;Maíz'),
 (60,'PIZZAS','Manolito','York, atún y aceitunas.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón cocido;Atún;Aceitunas'),
 (61,'PIZZAS','Fantasía','York, champiñón, bacon, anchoas y aceitunas.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón cocido;Champiñón;Bacon;Anchoas;Aceitunas'),
 (62,'PIZZAS','Pompeya','Jamón, bacon, gambas y maíz.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón serrano;Bacon;Gambas;Maíz'),
 (63,'PIZZAS','Especial','York, espárragos, atún y aceitunas.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón cocido;Espárragos;Atún;Aceitunas'),
 (64,'PIZZAS','Capricho','Jamón, pimientos rojos, cebolla y huevo.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Jamón serrano;Pimiento rojo;Cebolla;Huevo'),
 (65,'PIZZAS','Diablo','Bacon, carne kebab y tomate natural.',11,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Bacon;Carne kebab;Tomate fresco'),
 (66,'PIZZAS','Vegetal','Cebolla, pimientos rojos y verdes y champiñón.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Cebolla;Pimiento rojo;Pimiento verde;Champiñón'),
 (67,'PIZZAS','La Esquina','Huevo, bacon y atún.',10,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Huevo;Bacon;Atún'),
 (68,'PIZZAS','A su gusto','Máximo cinco ingredientes adicionales.',12,NULL,NULL,NULL,5,'Masa de pizza;Tomate triturado;Mozzarella'),
 (69,'PIZZAS','Carbonara','Nata, cebolla, bacon y champiñón.',12,NULL,NULL,NULL,NULL,'Masa de pizza;Mozzarella;Nata;Cebolla;Bacon;Champiñón'),
 (70,'PIZZAS','Boloñesa','Carne picada.',12,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Carne picada'),
 (71,'PIZZAS','Pizza Burguer','Pepinillo, hamburguesa, cebolla y salsa americana.',12,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Pepinillo;Carne de vaca;Cebolla;Salsa americana'),
 (72,'PIZZAS','Morenito','Atún, cebolla, roquefort, piña y maíz.',12,NULL,NULL,NULL,NULL,'Masa de pizza;Tomate triturado;Mozzarella;Atún;Cebolla;Roquefort;Piña;Maíz'),
 (73,'PIZZAS','Pizza XL','Cuatro ingredientes adicionales. Solo sábados.',20,NULL,NULL,'SAB',4,'Masa de pizza;Tomate triturado;Mozzarella'),
 (74,'PIZZAS','Chapata Pizza','Máximo tres ingredientes adicionales.',5.50,NULL,NULL,NULL,3,'Pan de bocadillo;Tomate triturado;Mozzarella'),
 (75,'PIZZAS','Pizza base','Base para la oferta de dos pizzas con dos ingredientes cada una, los jueves.',8.50,NULL,NULL,'JUE',2,'Masa de pizza;Tomate triturado;Mozzarella'),
 (76,'SANDWICHES','Sandwich Mixto','York y queso.',4,NULL,NULL,NULL,NULL,'Pan de sándwich;Jamón cocido;Queso'),
 (77,'SANDWICHES','Sandwich Vegetal','York, queso, tomate, cebolla y lechuga.',4.50,NULL,NULL,NULL,NULL,'Pan de sándwich;Jamón cocido;Queso;Tomate fresco;Cebolla;Lechuga'),
 (78,'SANDWICHES','Sandwich de Pollo','Pollo, queso, tomate y lechuga.',5,NULL,NULL,NULL,NULL,'Pan de sándwich;Pollo;Queso;Tomate fresco;Lechuga'),
 (79,'SANDWICHES','Sandwich Doble','Doble de York, queso, tomate, lechuga y huevo.',6,NULL,NULL,NULL,NULL,'Pan de sándwich;Jamón cocido;Queso;Tomate fresco;Lechuga;Huevo'),
 (80,'SANDWICHES','Sandwich Especial','Lechuga, tomate, pepinillo, atún, York, queso y salsa yogur.',6,NULL,NULL,NULL,NULL,'Pan de sándwich;Lechuga;Tomate fresco;Pepinillo;Atún;Jamón cocido;Queso;Salsa yogur'),
 (81,'RACIONES','Alitas picantes','',6,NULL,NULL,NULL,NULL,'Pollo'),
 (82,'RACIONES','Muslitos empanados','',6,NULL,NULL,NULL,NULL,'Pollo'),
 (83,'BOCADILLOS','Montado de pollo','',4.50,NULL,NULL,NULL,NULL,'Pan de bocadillo;Pollo');

-- Protección para no borrar datos de empresas ajenas ni ejecutar dos veces por error.
DO $$ BEGIN
  IF EXISTS (SELECT 1 FROM productos WHERE emp_id=1 AND pro_act AND pro_cau_mov='Carga carta La Esquina 2026-09-28') THEN
    RAISE EXCEPTION 'La carta del folleto ya está cargada para la empresa 1';
  END IF;
  IF EXISTS (SELECT 1 FROM documentos_venta_detalle WHERE emp_id=1 AND pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1))
     OR EXISTS (SELECT 1 FROM compras_detalle WHERE emp_id=1 AND pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1))
     OR EXISTS (SELECT 1 FROM tareas_reserva WHERE emp_id=1 AND pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1)) THEN
    RAISE EXCEPTION 'Hay documentos de prueba que referencian productos anteriores; resolverlos antes de cargar la carta';
  END IF;
END $$;

DELETE FROM productos_componentes WHERE emp_id=1;
DELETE FROM mallas WHERE emp_id=1 AND mal_tip='PRODUCTO';
DELETE FROM productos WHERE emp_id=1;

INSERT INTO tipos_articulo(tia_id,emp_id,tia_cla,tia_nom,tia_ima,tia_act,tia_usu_mov,tia_fec_mov)
SELECT (SELECT COALESCE(MAX(tia_id),0) FROM tipos_articulo)+row_number() OVER (ORDER BY c.tipo),
       1,'PRODUCTO',c.tipo,'productos.svg',true,'carga_carta',CURRENT_TIMESTAMP
FROM (SELECT DISTINCT tipo FROM carta_la_esquina) c
WHERE NOT EXISTS (SELECT 1 FROM tipos_articulo t WHERE t.emp_id=1 AND t.tia_cla='PRODUCTO' AND t.tia_nom=c.tipo);

CREATE TEMP TABLE nuevos_componentes(nombre text PRIMARY KEY, precio numeric(12,2) NOT NULL) ON COMMIT DROP;
INSERT INTO nuevos_componentes VALUES
 ('Cebolla caramelizada',0),('Carne de pinchito',0),('Carne de buey',0),('Pepinillo',0),
 ('Patatas',0),('Berenjena',0),('Miel',0),('Salchicha',0),('Carne kebab',0),
 ('Salmón',0),('Maíz',0),('Espárragos',0),('Pimiento rojo',0),('Pimiento verde',0),
 ('Carne picada',0),('Salsa americana',0),('Roquefort',0),('Pan de sándwich',0),('Salsa yogur',0);
INSERT INTO componentes(cmp_id,cmp_id_his,emp_id,cmp_tip,cmp_nom,cmp_des,cmp_pre_adi,cmp_iva,cmp_act,cmp_tip_mov,cmp_cau_mov,cmp_usu_mov,cmp_fec_mov)
SELECT (SELECT COALESCE(MAX(cmp_id),0) FROM componentes)+row_number() OVER (ORDER BY n.nombre),
       1,1,'INGREDIENTE',n.nombre,'Ingrediente de la carta de La Esquina',n.precio,10,true,'A','Carga carta La Esquina 2026-09-28','carga_carta',CURRENT_TIMESTAMP
FROM nuevos_componentes n
WHERE NOT EXISTS (SELECT 1 FROM componentes c WHERE c.emp_id=1 AND c.cmp_act AND lower(c.cmp_nom)=lower(n.nombre));

CREATE TEMP TABLE ids_carta AS
SELECT c.*, (SELECT COALESCE(MAX(pro_id),0) FROM productos)+row_number() OVER (ORDER BY c.orden) AS nuevo_id
FROM carta_la_esquina c;

INSERT INTO productos(
 pro_id,pro_id_his,emp_id,pro_tip_mov,pro_cau_mov,pro_tip_pro,pro_nom,pro_des,
 pro_cat,pro_sub_cat,pro_mar,pro_mod,pro_pro,pro_pre_com,pro_pre_ven,pro_pre_iva,
 pro_pre_des,pro_pre_fin,pro_sto_act,pro_sto_min,pro_uni_med,pro_con_sto,pro_obs,
 pro_dur_min,pro_act,pro_usu_mov,pro_fec_mov,pro_vis_cat,pro_ima,
 pro_pre_com_est,pro_ord_cat,pro_max_cmp_adi,pro_cmp_adi_incl,pro_pre_media,pro_pre_entera,
 pro_dis_lun,pro_dis_mar,pro_dis_mie,pro_dis_jue,pro_dis_vie,pro_dis_sab,pro_dis_dom)
SELECT nuevo_id,1,1,'A','Carga carta La Esquina 2026-09-28',tipo,nombre,descripcion,
       'Carta',tipo,'Cocina propia',NULL,NULL,
       round(precio/1.10*0.55,2),round(precio/1.10,4),10,0,precio,
       0,0,'unidad',false,'Precio y descripción según folleto.',15,true,'carga_carta',CURRENT_TIMESTAMP,true,'producto-predeterminado.png',
       true,orden,max_adicionales,
       CASE WHEN nombre IN ('A su gusto','Pizza XL','Chapata Pizza','Pizza base') THEN max_adicionales ELSE NULL END,
       precio_media,precio_entera,
       solo_dia IS NULL,solo_dia IS NULL,solo_dia IS NULL,solo_dia IS NULL OR solo_dia='JUE',
       solo_dia IS NULL,solo_dia IS NULL OR solo_dia='SAB',solo_dia IS NULL OR solo_dia='DOM'
FROM ids_carta;

INSERT INTO productos_componentes(prc_id,cmp_id,emp_id,prc_can,pro_id,pro_id_his)
SELECT (SELECT COALESCE(MAX(prc_id),0) FROM productos_componentes)+row_number() OVER (ORDER BY p.orden,i.pos),
       c.cmp_id,1,
       CASE WHEN (p.nombre='Hamburguesa Doble' AND i.nombre='Carne de vaca')
             OR (p.nombre='Sandwich Doble' AND i.nombre='Jamón cocido') THEN 2 ELSE 1 END,
       p.nuevo_id,1
FROM ids_carta p
CROSS JOIN LATERAL unnest(string_to_array(p.ingredientes,';')) WITH ORDINALITY AS i(nombre,pos)
JOIN componentes c ON c.emp_id=1 AND c.cmp_act AND lower(c.cmp_nom)=lower(i.nombre)
WHERE p.ingredientes<>'';

DO $$ BEGIN
  IF EXISTS (
    SELECT 1 FROM ids_carta p
    CROSS JOIN LATERAL unnest(string_to_array(p.ingredientes,';')) AS i(nombre)
    WHERE p.ingredientes<>'' AND NOT EXISTS (
      SELECT 1 FROM componentes c WHERE c.emp_id=1 AND c.cmp_act AND lower(c.cmp_nom)=lower(i.nombre))) THEN
    RAISE EXCEPTION 'Falta algún componente de la carta';
  END IF;
END $$;

-- Nueva versión de la promoción existente: dos pizzas base con dos ingredientes
-- adicionales cada una por 16 €, exclusivamente los jueves.
UPDATE promociones SET prm_act=false WHERE emp_id=1 AND prm_act AND prm_nom='Jueves de Pizzas';
INSERT INTO promociones(emp_id,prm_id,prm_id_his,prm_tip_mov,prm_cau_mov,prm_nom,prm_des,
 prm_tip,prm_acu,prm_lun,prm_mar,prm_mie,prm_jue,prm_vie,prm_sab,prm_dom,
 prm_can,prm_amb,prm_ref,prm_canales,prm_val,prm_rep,prm_usu_mov,prm_fec_mov,prm_act)
SELECT 1,COALESCE((SELECT MAX(prm_id) FROM promociones WHERE emp_id=1 AND prm_nom='Jueves de Pizzas'),
                  (SELECT COALESCE(MAX(prm_id),0)+1 FROM promociones WHERE emp_id=1)),
       COALESCE((SELECT MAX(prm_id_his)+1 FROM promociones WHERE emp_id=1 AND prm_nom='Jueves de Pizzas'),1),
       'M','Carta La Esquina 2026-09-28','Jueves de Pizzas',
       'Dos pizzas base con dos ingredientes adicionales cada una por 16 €, solo jueves.',
       'PRECIO_FIJO',false,false,false,false,true,false,false,false,
       2,'PRODUCTOS',nuevo_id::text,'TODOS',16,true,'carga_carta',CURRENT_TIMESTAMP,true
FROM ids_carta WHERE nombre='Pizza base';

COMMIT;
