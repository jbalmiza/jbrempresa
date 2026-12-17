BEGIN;

-- El folleto no detalla todos los platos. Las descripciones se limitan a lo
-- indicado por su nombre o a componentes que constan en el registro.
WITH textos(tipo, nombre, descripcion) AS (
  VALUES
    ('HAMBURGUESAS','Hamburguesa Simple','Pan de hamburguesa con carne de vaca.'),
    ('HAMBURGUESAS','Hamburguesa Pinchito Simple','Pan de hamburguesa con carne de pinchito.'),
    ('ENSALADAS','Ensalada mixta','Ensalada mixta.'),
    ('ENSALADAS','Ensalada tropical','Ensalada tropical.'),
    ('ENSALADAS','Ensaladilla rusa','Ensaladilla rusa.'),
    ('ENSALADAS','Ensaladilla de cangrejo','Ensaladilla de cangrejo.'),
    ('ENSALADAS','Alioli','Salsa alioli.'),
    ('ENSALADAS','Salsa de yogur','Salsa de yogur.'),
    ('ENSALADAS','Salsa picante','Salsa picante.'),
    ('GUARNICIONES','Patatas cheddar','Patatas con queso cheddar.'),
    ('RACIONES','Flamenquín con patatas','Flamenquín acompañado de patatas.'),
    ('RACIONES','San jacobo con patatas','San jacobo acompañado de patatas.'),
    ('RACIONES','Serranito empanado con patatas','Serranito empanado acompañado de patatas.'),
    ('RACIONES','Croquetas con patatas','Croquetas acompañadas de patatas.'),
    ('RACIONES','Rollitos de salchichas con queso y patatas','Rollitos de salchichas con queso, acompañados de patatas.'),
    ('RACIONES','Filete empanado con patatas','Filete empanado acompañado de patatas.'),
    ('RACIONES','Alitas fritas','Alitas de pollo fritas.'),
    ('RACIONES','Muslitos fritos','Muslitos de pollo fritos.'),
    ('KEBABS','Kebab Completo','Kebab completo con carne kebab.'),
    ('KEBABS','Kebab Carne','Kebab de carne.'),
    ('KEBABS','Rollo Completo','Rollo de kebab completo.'),
    ('KEBABS','Rollo Carne','Rollo de carne kebab.'),
    ('KEBABS','Kebab Plato Completo','Plato de kebab completo.'),
    ('KEBABS','Kebab Plato Carne + Patatas','Plato de carne kebab con patatas.'),
    ('BOCADILLOS','Montado de lomo','Montado de lomo de cerdo.'),
    ('PIZZAS','Bacon','Tomate, mozzarella y bacon.'),
    ('PIZZAS','Pepperoni','Tomate, mozzarella y pepperoni.'),
    ('RACIONES','Alitas picantes','Alitas de pollo picantes.'),
    ('RACIONES','Muslitos empanados','Muslitos de pollo empanados.'),
    ('BOCADILLOS','Montado de pollo','Montado de pollo.')
)
UPDATE productos p
SET pro_des = x.descripcion
FROM textos x
WHERE p.emp_id = 1 AND p.pro_act = true AND p.pro_tip_pro = x.tipo
  AND p.pro_nom = x.nombre AND (p.pro_des IS NULL OR btrim(p.pro_des) = '');

-- Las Bases son productos visibles aunque sus componentes se configuren más tarde.
UPDATE productos p
SET pro_des = 'Producto base personalizable; elige sus componentes.'
FROM tipos_articulo t
WHERE t.emp_id = p.emp_id AND t.tia_pro_base_id = p.pro_id
  AND t.tia_cla = 'PRODUCTO' AND t.tia_act = true AND p.pro_act = true
  AND (p.pro_des IS NULL OR btrim(p.pro_des) = '');

COMMIT;
