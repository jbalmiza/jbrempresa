-- Elimina los datos de demostración cargados mediante la API en Rogovent (empresa 5) para poder repetir la carga.
-- Conserva la empresa, sus domicilios, parámetros, módulos, perfiles, usuarios y los recursos creados automáticamente
-- para jefe5 y empleado5.
BEGIN;
DELETE FROM movimientos_inventario WHERE emp_id=5;
DELETE FROM reprogramaciones_reserva WHERE emp_id=5;
DELETE FROM tareas_reserva WHERE emp_id=5;
DELETE FROM reserva_recursos WHERE emp_id=5;
DELETE FROM reservas WHERE emp_id=5;
DELETE FROM documentos_venta_movimientos WHERE emp_id=5;
DELETE FROM documentos_venta_detalle WHERE emp_id=5;
DELETE FROM documentos_venta WHERE emp_id=5;
DELETE FROM documentos_venta_numeradores WHERE emp_id=5;
DELETE FROM adjuntos WHERE emp_id=5;
DELETE FROM mallas WHERE emp_id=5;
DELETE FROM productos_componentes WHERE emp_id=5;
DELETE FROM productos WHERE emp_id=5;
DELETE FROM servicios WHERE emp_id=5;
DELETE FROM componentes WHERE emp_id=5;
DELETE FROM tipos_articulo WHERE emp_id=5;
DELETE FROM excepciones_recurso WHERE emp_id=5;
DELETE FROM horarios_recurso WHERE emp_id=5 AND rag_id IN (SELECT rag_id FROM recursos_agendables WHERE emp_id=5 AND rag_ref_id IN
  (SELECT reo_id FROM recursos_operativos WHERE emp_id=5 AND reo_cau_mov NOT LIKE 'Alta automática%'));
DELETE FROM recursos_agendables WHERE emp_id=5 AND rag_ref_id IN (SELECT reo_id FROM recursos_operativos WHERE emp_id=5 AND reo_cau_mov NOT LIKE 'Alta automática%');
DELETE FROM recursos_capacidades WHERE emp_id=5 AND reo_id IN (SELECT reo_id FROM recursos_operativos WHERE emp_id=5 AND reo_cau_mov NOT LIKE 'Alta automática%');
DELETE FROM recursos_operativos WHERE emp_id=5 AND reo_cau_mov NOT LIKE 'Alta automática%';
DELETE FROM usuarios WHERE emp_id=5 AND usu_usu LIKE 'recurso%';
DELETE FROM personas WHERE emp_id=5 AND per_cau_mov IN ('Alta de plantilla','Alta de cliente');
COMMIT;
