ALTER TABLE documentos_venta ADD COLUMN IF NOT EXISTS dov_plan_ini TIMESTAMP;
ALTER TABLE documentos_venta ADD COLUMN IF NOT EXISTS dov_plan_fin TIMESTAMP;
