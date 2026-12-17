-- Corrección confirmada por el usuario y estimación inicial de alérgenos para
-- los 19 componentes incorporados desde el folleto de La Esquina.
-- Las mezclas/preparados se marcan de forma conservadora; las fichas técnicas
-- de los ingredientes concretos son necesarias para validación definitiva.
BEGIN;

UPDATE productos
SET pro_nom='Salchipapas', pro_des='Patatas con salchicha.'
WHERE emp_id=1 AND pro_act=true AND pro_nom='Sarchipapas'
  AND pro_cau_mov='Carga carta La Esquina 2026-09-28';

UPDATE componentes
SET cmp_gluten = cmp_nom IN ('Pan de sándwich','Salchicha','Carne kebab'),
    cmp_crustaceos = false,
    cmp_huevos = cmp_nom = 'Salsa americana',
    cmp_pescado = cmp_nom = 'Salmón',
    cmp_cacahuetes = false,
    cmp_soja = cmp_nom IN ('Salchicha','Carne kebab'),
    cmp_leche = cmp_nom IN ('Roquefort','Salsa yogur','Salchicha','Carne kebab'),
    cmp_frutos_cascara = false,
    cmp_apio = false,
    cmp_mostaza = cmp_nom = 'Salsa americana',
    cmp_sesamo = false,
    cmp_sulfitos = cmp_nom IN ('Carne de pinchito','Carne kebab','Salchicha','Pepinillo'),
    cmp_altramuces = false,
    cmp_moluscos = false,
    cmp_des = 'Alérgenos estimados según el ingrediente; comprobar receta y ficha técnica.'
WHERE emp_id=1 AND cmp_act=true
  AND cmp_cau_mov='Carga carta La Esquina 2026-09-28';

DO $$ BEGIN
 IF (SELECT count(*) FROM componentes WHERE emp_id=1 AND cmp_act=true
     AND cmp_cau_mov='Carga carta La Esquina 2026-09-28') <> 19 THEN
  RAISE EXCEPTION 'La estimación esperaba 19 componentes nuevos de la carta';
 END IF;
END $$;

COMMIT;
