-- Decisión del usuario (28-09-2026): eliminar los documentos de prueba de la empresa 1
-- vinculados a los productos que se sustituyen por la carta del folleto.
BEGIN;

CREATE TEMP TABLE documentos_carta ON COMMIT DROP AS
WITH raices AS (
 SELECT DISTINCT COALESCE(d.dov_id_rai,d.dov_id) id
 FROM documentos_venta d
 JOIN documentos_venta_detalle l ON l.emp_id=d.emp_id AND l.dov_id=d.dov_id
 WHERE d.emp_id=1 AND l.pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1)
)
SELECT d.dov_id FROM documentos_venta d
WHERE d.emp_id=1 AND COALESCE(d.dov_id_rai,d.dov_id) IN (SELECT id FROM raices);

CREATE TEMP TABLE compras_carta ON COMMIT DROP AS
SELECT DISTINCT c.com_id FROM compras c
JOIN compras_detalle l ON l.emp_id=c.emp_id AND l.com_id=c.com_id
WHERE c.emp_id=1 AND l.pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1);

CREATE TEMP TABLE reservas_carta ON COMMIT DROP AS
SELECT res_id FROM reservas WHERE emp_id=1 AND
 (dov_id IN (SELECT dov_id FROM documentos_carta) OR com_id IN (SELECT com_id FROM compras_carta));

DELETE FROM reprogramaciones_reserva WHERE emp_id=1 AND res_id IN (SELECT res_id FROM reservas_carta);
DELETE FROM reserva_recursos WHERE emp_id=1 AND res_id IN (SELECT res_id FROM reservas_carta);
DELETE FROM tareas_reserva WHERE emp_id=1 AND
 (res_id IN (SELECT res_id FROM reservas_carta) OR pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1));
DELETE FROM reservas WHERE emp_id=1 AND res_id IN (SELECT res_id FROM reservas_carta);
DELETE FROM caja_movimientos WHERE emp_id=1 AND dov_id IN (SELECT dov_id FROM documentos_carta);
DELETE FROM documentos_venta_movimientos WHERE emp_id=1 AND dov_id IN (SELECT dov_id FROM documentos_carta);
DELETE FROM documentos_venta_detalle WHERE emp_id=1 AND dov_id IN (SELECT dov_id FROM documentos_carta);
DELETE FROM documentos_venta WHERE emp_id=1 AND dov_id IN (SELECT dov_id FROM documentos_carta);
DELETE FROM compra_factura_albaranes WHERE factura_id IN (SELECT com_id FROM compras_carta)
 OR albaran_id IN (SELECT com_id FROM compras_carta);
DELETE FROM compras_detalle WHERE emp_id=1 AND com_id IN (SELECT com_id FROM compras_carta);
DELETE FROM compras WHERE emp_id=1 AND com_id IN (SELECT com_id FROM compras_carta);

DO $$ BEGIN
 IF EXISTS (SELECT 1 FROM documentos_venta_detalle WHERE emp_id=1 AND pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1))
  OR EXISTS (SELECT 1 FROM compras_detalle WHERE emp_id=1 AND pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1))
  OR EXISTS (SELECT 1 FROM tareas_reserva WHERE emp_id=1 AND pro_id IN (SELECT DISTINCT pro_id FROM productos WHERE emp_id=1)) THEN
  RAISE EXCEPTION 'Quedan referencias a productos anteriores de la empresa 1';
 END IF;
END $$;

COMMIT;
