-- Gestión de Inventario: movimientos de stock, stock de componentes, tamaño y selección de componentes por línea de venta
-- y destino de componente en recepciones de compra.
CREATE TABLE IF NOT EXISTS movimientos_inventario (
    mvi_id BIGSERIAL PRIMARY KEY,
    emp_id BIGINT NOT NULL,
    mvi_cla VARCHAR(20) NOT NULL,
    mvi_art_id BIGINT NOT NULL,
    mvi_art_nom VARCHAR(200),
    mvi_tip VARCHAR(10) NOT NULL,
    mvi_cau VARCHAR(30) NOT NULL,
    mvi_can NUMERIC(14,4) NOT NULL,
    mvi_sto_ant NUMERIC(14,4) NOT NULL,
    mvi_sto_pos NUMERIC(14,4) NOT NULL,
    mvi_doc_tip VARCHAR(20),
    mvi_doc_id BIGINT,
    mvi_doc_num VARCHAR(50),
    mvi_obs VARCHAR(500),
    mvi_usu_mov VARCHAR(100) NOT NULL,
    mvi_fec_mov TIMESTAMP NOT NULL
);
CREATE INDEX IF NOT EXISTS ix_mov_inv_articulo ON movimientos_inventario (emp_id, mvi_cla, mvi_art_id);
CREATE INDEX IF NOT EXISTS ix_mov_inv_documento ON movimientos_inventario (emp_id, mvi_doc_tip, mvi_doc_id);

ALTER TABLE componentes ADD COLUMN IF NOT EXISTS cmp_con_sto BOOLEAN;
ALTER TABLE componentes ADD COLUMN IF NOT EXISTS cmp_uni_med VARCHAR(20);
ALTER TABLE componentes ADD COLUMN IF NOT EXISTS cmp_sto_act NUMERIC(14,4);
ALTER TABLE componentes ADD COLUMN IF NOT EXISTS cmp_sto_min NUMERIC(14,4);
ALTER TABLE componentes ADD COLUMN IF NOT EXISTS cmp_can_ext NUMERIC(14,4);
UPDATE componentes SET cmp_con_sto = FALSE WHERE cmp_con_sto IS NULL;
UPDATE componentes SET cmp_sto_act = 0 WHERE cmp_sto_act IS NULL;

ALTER TABLE documentos_venta_detalle ADD COLUMN IF NOT EXISTS dvd_tam VARCHAR(20);
ALTER TABLE documentos_venta_detalle ADD COLUMN IF NOT EXISTS dvd_cmp_sel VARCHAR(1000);

ALTER TABLE compras_detalle ADD COLUMN IF NOT EXISTS componente_destino_id BIGINT;

-- Movimiento de partida para los pedidos de catálogo activos: su stock de producto ya se descontó con el modelo anterior.
-- Así una modificación, baja o eliminación posterior calcula la diferencia en lugar de volver a descontarlo.
-- Los pedidos de otros orígenes no descontaban stock y se sincronizan desde su siguiente operación.
INSERT INTO movimientos_inventario (emp_id, mvi_cla, mvi_art_id, mvi_art_nom, mvi_tip, mvi_cau, mvi_can, mvi_sto_ant, mvi_sto_pos,
        mvi_doc_tip, mvi_doc_id, mvi_doc_num, mvi_obs, mvi_usu_mov, mvi_fec_mov)
SELECT d.emp_id, 'PRODUCTO', l.pro_id, p.pro_nom, 'SALIDA', 'VENTA', -SUM(l.dvd_can), COALESCE(p.pro_sto_act, 0) + SUM(l.dvd_can),
       COALESCE(p.pro_sto_act, 0), 'PED_VENTA', d.dov_id, d.dov_num, 'Saldo inicial del modelo de inventario', 'SISTEMA', NOW()
FROM documentos_venta d
JOIN documentos_venta_detalle l ON l.emp_id = d.emp_id AND l.dov_id = d.dov_id AND l.dvd_tip_lin = 'P'
JOIN productos p ON p.emp_id = l.emp_id AND p.pro_id = l.pro_id AND p.pro_act AND p.pro_con_sto
WHERE d.dov_tip = 'PED' AND d.dov_act AND d.dov_ori = 'CATALOGO'
  AND NOT EXISTS (SELECT 1 FROM movimientos_inventario m WHERE m.emp_id = d.emp_id AND m.mvi_doc_tip = 'PED_VENTA' AND m.mvi_doc_id = d.dov_id)
GROUP BY d.emp_id, d.dov_id, d.dov_num, l.pro_id, p.pro_nom, p.pro_sto_act;

-- Los factores FACTOR_TAMANO_* se crean al arrancar mediante ParametrosProductosIniciales.
