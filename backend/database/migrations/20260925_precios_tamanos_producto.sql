-- Precios finales con IVA por tamaño. NULL indica que la opción no se ofrece.
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_pre_porcion NUMERIC(14,2);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_pre_media NUMERIC(14,2);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_pre_pequena NUMERIC(14,2);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_pre_mediana NUMERIC(14,2);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_pre_grande NUMERIC(14,2);
