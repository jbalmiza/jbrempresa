-- Empresa de demostración Rogovent: fabricación e instalación de puertas, ventanas y cerramientos de aluminio y PVC.
-- Esta migración crea la empresa, sus domicilios, parámetros y módulos. Al reiniciar el backend, PerfilesIniciales crea
-- los perfiles y los usuarios jefe5/empleado5 (y recursoN por cada empleado). El resto de datos (personas, recursos,
-- agendas, catálogo, documentos y tareas) se carga mediante la API con backend/database/demo/cargar-demo-rogovent.mjs.
BEGIN;

INSERT INTO domicilios(dom_id,dom_id_his,emp_id,dom_tip_mov,dom_cau_mov,dom_tip_via,dom_via,dom_num,dom_cp,dom_mun,dom_pro,dom_dir,dom_obs,dom_usu_mov,dom_fec_mov,dom_act) VALUES
(23,1,5,'A','Alta de domicilio fiscal de prueba','Calle','Ebanistas',12,'30169','San Ginés','Murcia','Calle Ebanistas 12, Polígono Oeste, 30169 San Ginés, Murcia','Domicilio fiscal y taller','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(24,1,5,'A','Alta de domicilio de cliente de prueba','Avenida','Juan Carlos I',45,'30008','Murcia','Murcia','Avenida Juan Carlos I 45, 3º B, 30008 Murcia, Murcia','Vivienda','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(25,1,5,'A','Alta de domicilio de cliente de prueba','Calle','Mayor',18,'30201','Cartagena','Murcia','Calle Mayor 18, 30201 Cartagena, Murcia','Local comercial','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(26,1,5,'A','Alta de domicilio de cliente de prueba','Calle','Los Pinos',7,'30710','Los Alcázares','Murcia','Calle Los Pinos 7, 30710 Los Alcázares, Murcia','Chalet con terraza','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(27,1,5,'A','Alta de domicilio de cliente de prueba','Plaza','Circular',3,'30008','Murcia','Murcia','Plaza Circular 3, 30008 Murcia, Murcia','Comunidad de propietarios','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(28,1,5,'A','Alta de domicilio de cliente de prueba','Calle','Industria',22,'30820','Alcantarilla','Murcia','Calle Industria 22, 30820 Alcantarilla, Murcia','Oficinas y obra','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(29,1,5,'A','Alta de domicilio de cliente de prueba','Calle','Rosalía de Castro',9,'30500','Molina de Segura','Murcia','Calle Rosalía de Castro 9, 1º A, 30500 Molina de Segura, Murcia','Vivienda','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(30,1,5,'A','Alta de domicilio de cliente de prueba','Avenida','del Mar',112,'30740','San Pedro del Pinatar','Murcia','Avenida del Mar 112, 30740 San Pedro del Pinatar, Murcia','Apartamento','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(31,1,5,'A','Alta de domicilio de cliente de prueba','Calle','Trapería',30,'30001','Murcia','Murcia','Calle Trapería 30, 30001 Murcia, Murcia','Clínica dental','SISTEMA',CURRENT_TIMESTAMP,TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO empresas(emp_id,emp_nom,emp_raz_soc,emp_nif,emp_act_eco,emp_tel,emp_ema,emp_web,dom_id,emp_ima,emp_act,emp_tip_mov,emp_cau_mov,emp_usu_mov,emp_fec_mov)
VALUES(5,'Rogovent','Rogovent Cerramientos, S.L.','B30567890','Fabricación e instalación de puertas, ventanas y cerramientos de aluminio y PVC',
       '+34968123456','info@rogovent.test','https://www.rogovent.test',23,'empresa-predeterminada.png','true','A','Alta de empresa de cerramientos de demostración','SISTEMA',CURRENT_TIMESTAMP)
ON CONFLICT(emp_id) DO NOTHING;

INSERT INTO empresas_modulos(emp_id,mod_id,emm_dis,emm_pos)
SELECT 5,mod_id,TRUE,mod_pos FROM modulos_aplicacion
ON CONFLICT(emp_id,mod_id) DO NOTHING;

INSERT INTO parametros(emp_id,par_cod,par_des,par_val,par_mod,par_usu_mov,par_fec_mov,par_act) VALUES
(5,'RUTA_IMAGENES','Ruta general de imágenes de empresa','C:\Workspace\proyectos\jbrempresa\data\imagenes','ADMINISTRACION','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_IMAGENES','Ruta de imágenes de productos','C:\Workspace\proyectos\jbrempresa\data\imagenes','PRODUCTOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_IMAGENES','Ruta de imágenes de servicios','C:\Workspace\proyectos\jbrempresa\data\imagenes','SERVICIOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_EMPRESAS','Ruta de documentos de empresas','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Empresas','EMPRESAS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_PRODUCTOS','Ruta de documentos de productos','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Productos','PRODUCTOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_SERVICIOS','Ruta de documentos de servicios','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Servicios','SERVICIOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_PERSONAS','Ruta de documentos de personas','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Personas','PERSONAS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_DOMICILIOS','Ruta de documentos de domicilios','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Domicilios','TERRITORIO','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_VENTAS','Ruta de documentos de ventas','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Ventas','VENTAS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_COMPRAS','Ruta de documentos de compras','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Compras','COMPRAS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'RUTA_DOCUMENTOS_COMUNICACIONES','Ruta de documentos de comunicaciones','C:\Workspace\proyectos\jbrempresa\data\adjuntos\empresa-5\Comunicaciones','COMUNICACIONES','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'CATALOGO_ALIAS','Enlace corto del catálogo','rogovent','PRODUCTOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'CATALOGO_PUBLICADO','Catálogo publicado','true','PRODUCTOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'CATALOGO_DOMICILIO','Permitir pedidos a domicilio','true','PRODUCTOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'CATALOGO_TOKEN_GENERAL','Token público del catálogo',md5('rogovent-catalogo-demo'),'PRODUCTOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'IMAGEN_CATALOGO_ORIGEN','Origen de imagen del catálogo: TIPO o REGISTRO','REGISTRO','PRODUCTOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'IMAGEN_CATALOGO_ORIGEN','Origen de imagen del catálogo: TIPO o REGISTRO','REGISTRO','SERVICIOS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
-- Un negocio de cerramientos trabaja con presupuesto previo y albarán de entrega.
(5,'MOSTRAR_PRESUPUESTOS','Mostrar Registro y Gestión de Presupuestos','true','VENTAS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'MOSTRAR_ALBARANES','Mostrar Registro y Gestión de Albaranes','true','VENTAS','SISTEMA',CURRENT_TIMESTAMP,TRUE),
(5,'TIPO_FACTURA_AUTOMATICA','Tipo de factura generada automáticamente desde pedidos','NORMAL','VENTAS','SISTEMA',CURRENT_TIMESTAMP,TRUE)
ON CONFLICT(emp_id,par_mod,par_cod) DO UPDATE SET par_val=EXCLUDED.par_val,par_act=TRUE,par_fec_mov=CURRENT_TIMESTAMP;

SELECT setval(pg_get_serial_sequence('empresas','emp_id'),GREATEST((SELECT MAX(emp_id) FROM empresas),5),TRUE);

COMMIT;
