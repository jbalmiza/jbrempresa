-- Datos de desarrollo: prueba Meta exclusiva de Empresa 1. Sin credenciales.
DELETE FROM parametros WHERE (upper(par_mod)='ADMINISTRACION' AND upper(par_cod)='SMTP_REMITENTE') OR (upper(par_mod)='COMUNICACIONES' AND upper(par_cod)='TWILIO_WHATSAPP_FROM');
UPDATE empresas SET emp_tel='+15551827444' WHERE emp_id=1;
UPDATE empresas SET emp_tel=NULL,emp_ema=NULL WHERE emp_id<>1;
UPDATE parametros SET par_val='',par_usu_mov='SISTEMA',par_fec_mov=CURRENT_TIMESTAMP WHERE emp_id<>1 AND upper(par_mod)='COMUNICACIONES' AND (par_cod LIKE 'WHATSAPP_%' OR par_cod LIKE 'TWILIO_%');
INSERT INTO parametros(emp_id,par_cod,par_des,par_val,par_mod,par_usu_mov,par_fec_mov,par_act)
SELECT 1,codigo,descripcion,valor,'COMUNICACIONES','SISTEMA',CURRENT_TIMESTAMP,TRUE FROM (VALUES
('WHATSAPP_PROVEEDOR','Proveedor de WhatsApp','META'),
('WHATSAPP_PHONE_NUMBER_ID','Identificador técnico del número de Meta','1404317489422544'),
('WHATSAPP_BUSINESS_ACCOUNT_ID','Identificador de cuenta empresarial de Meta','1988601541800124')
) AS p(codigo,descripcion,valor)
ON CONFLICT (emp_id,par_mod,par_cod) DO UPDATE SET par_val=EXCLUDED.par_val,par_act=TRUE,par_usu_mov='SISTEMA',par_fec_mov=CURRENT_TIMESTAMP;
