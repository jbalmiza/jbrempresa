-- Tarifas finales opcionales por tamaño; NULL significa que no se ofrece.
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_pre_entera NUMERIC(14,2);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS pro_pre_xl NUMERIC(14,2);
