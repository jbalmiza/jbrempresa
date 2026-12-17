-- Parámetros técnicos de Meta disponibles para todas las empresas, sin secretos.
INSERT INTO parametros(emp_id,par_cod,par_des,par_val,par_mod,par_usu_mov,par_fec_mov,par_act)
SELECT e.emp_id,p.codigo,p.descripcion,'','COMUNICACIONES','SISTEMA',CURRENT_TIMESTAMP,TRUE
FROM empresas e CROSS JOIN (VALUES
('WHATSAPP_PROVEEDOR','Proveedor de WhatsApp: META o TWILIO'),
('WHATSAPP_PHONE_NUMBER_ID','Identificador técnico del número de Meta'),
('WHATSAPP_BUSINESS_ACCOUNT_ID','Identificador de cuenta empresarial de Meta'),
('WHATSAPP_ACCESS_TOKEN','Token de acceso a WhatsApp'),
('WHATSAPP_GRAPH_API_VERSION','Versión de Graph API de Meta'),
('WHATSAPP_APP_SECRET','Secreto de la aplicación de Meta'),
('WHATSAPP_WEBHOOK_VERIFY_TOKEN','Token de verificación del webhook de WhatsApp')
) AS p(codigo,descripcion)
WHERE NOT EXISTS (SELECT 1 FROM parametros actual WHERE actual.emp_id=e.emp_id AND upper(actual.par_mod)='COMUNICACIONES' AND upper(actual.par_cod)=p.codigo)
ON CONFLICT (emp_id,par_mod,par_cod) DO NOTHING;
