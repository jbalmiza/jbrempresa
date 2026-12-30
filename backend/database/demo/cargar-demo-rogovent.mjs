// Carga mediante la API los datos de demostración de Rogovent (empresa 5): empleados, agendas y horarios, catálogo
// con recetas de componentes, clientes, presupuestos, pedidos (con albarán y factura automáticos), tareas, inventario e imágenes.
// Requisitos: migración 20261224_empresa_rogovent.sql aplicada, backend reiniciado (crea jefe5) y en marcha.
// Uso, desde la raíz: node backend/database/demo/cargar-demo-rogovent.mjs [http://localhost:8080] [data/imagenes/empresa-5/demo]
import fs from 'node:fs';
import path from 'node:path';

const API = process.argv[2] || 'http://localhost:8080';
const IMAGENES = path.resolve(process.argv[3] || 'data/imagenes/empresa-5/demo');
let token = '';

async function api(metodo, ruta, cuerpo, formulario) {
  const r = await fetch(API + ruta, {
    method: metodo,
    headers: { ...(token ? { Authorization: 'Bearer ' + token } : {}), ...(formulario ? {} : { 'Content-Type': 'application/json' }) },
    body: formulario || (cuerpo === undefined ? undefined : JSON.stringify(cuerpo)),
  });
  const texto = await r.text();
  if (!r.ok) throw new Error(`${metodo} ${ruta} → ${r.status} ${texto.slice(0, 400)}`);
  return texto ? JSON.parse(texto) : null;
}

const hoy = new Date();
const fecha = dias => { const d = new Date(hoy); d.setDate(d.getDate() + dias); return d.toISOString().slice(0, 10); };

// ---------------------------------------------------------------- Datos

const EMPLEADOS = [
  { nom: 'Andrés', ape1: 'Vidal', ape2: 'Ortiz', doc: '48211345L', tel: '650100201', puesto: 'Taller de aluminio', des: 'Corte, mecanizado y montaje de carpintería de aluminio.',
    hor: ['07:00', '15:00'], dias: [1, 2, 3, 4, 5], cap: [['PRODUCTO', 'VENTANAS'], ['PRODUCTO', 'PUERTAS'], ['PRODUCTO', 'CERRAMIENTOS']] },
  { nom: 'Carmen', ape1: 'Ruiz', ape2: 'Molina', doc: '48322456M', tel: '650100202', puesto: 'Taller de PVC', des: 'Soldadura, limpieza y herrajes de carpintería de PVC.',
    hor: ['07:00', '15:00'], dias: [1, 2, 3, 4, 5], cap: [['PRODUCTO', 'VENTANAS'], ['PRODUCTO', 'PUERTAS'], ['PRODUCTO', 'PERSIANAS']] },
  { nom: 'Javier', ape1: 'Lozano', ape2: 'Gil', doc: '48433567N', tel: '650100203', puesto: 'Montaje e instalación', des: 'Medición en obra, instalación, retirada y reparaciones.',
    hor: ['08:00', '16:00'], dias: [1, 2, 3, 4, 5, 6], cap: [['SERVICIO', 'INSTALACIÓN'], ['SERVICIO', 'MEDICIÓN'], ['SERVICIO', 'REPARACIÓN']] },
  { nom: 'Elena', ape1: 'Soler', ape2: 'Pastor', doc: '48544678P', tel: '650100204', puesto: 'Persianas y mosquiteras', des: 'Fabricación de persianas, mosquiteras y techos de policarbonato.',
    hor: ['09:00', '17:00'], dias: [1, 2, 3, 4, 5], cap: [['PRODUCTO', 'PERSIANAS'], ['PRODUCTO', 'MOSQUITERAS'], ['PRODUCTO', 'CERRAMIENTOS'], ['SERVICIO', 'MEDICIÓN']] },
];
const FESTIVOS = [['2026-12-25', 'Navidad'], ['2027-01-01', 'Año Nuevo'], ['2027-01-06', 'Epifanía del Señor']];

const TIPOS_PRODUCTO = { VENTANAS: 'ventanas', PUERTAS: 'puertas', CERRAMIENTOS: 'cerramientos', PERSIANAS: 'persianas', MOSQUITERAS: 'mosquiteras' };
const TIPOS_SERVICIO = { 'MEDICIÓN': 'medicion', 'INSTALACIÓN': 'instalacion', 'REPARACIÓN': 'reparacion' };

// clave: [tipo, nombre, descripción, unidad, stock inicial, stock mínimo, cantidad por extra, precio extra sin IVA]
const COMPONENTES = {
  perfAlu: ['MATERIA_PRIMA', 'Perfil aluminio RPT serie 70', 'Perfil con rotura de puente térmico, lacado blanco', 'm', 600, 120],
  perfCor: ['MATERIA_PRIMA', 'Perfil aluminio corredera serie 2000', 'Perfil para correderas y elevables', 'm', 420, 80],
  perfPvc: ['MATERIA_PRIMA', 'Perfil PVC 5 cámaras', 'Perfil de PVC blanco con refuerzo de acero', 'm', 520, 100],
  vidrio: ['MATERIAL', 'Vidrio doble 4/16/4', 'Doble acristalamiento con cámara de aire', 'm²', 180, 40],
  vidrioBE: ['MATERIAL', 'Vidrio bajo emisivo con argón', 'Doble acristalamiento 4/16/4 bajo emisivo relleno de argón', 'm²', 60, 15, 1.5, 45],
  vidrioSeg: ['MATERIAL', 'Vidrio laminado de seguridad 3+3', 'Vidrio laminado con butiral para seguridad', 'm²', 70, 15, 1.2, 38],
  herrOsc: ['PIEZA', 'Herraje oscilobatiente', 'Juego de herraje perimetral oscilobatiente', 'ud', 80, 20],
  manilla: ['PIEZA', 'Manilla de aluminio', 'Manilla con roseta para ventana y balconera', 'ud', 150, 30],
  bisagra: ['PIEZA', 'Bisagra reforzada', 'Bisagra de 3 cuerpos para hojas practicables', 'ud', 300, 60],
  rodamiento: ['PIEZA', 'Juego de rodamientos', 'Rodamientos para hojas correderas', 'ud', 120, 25],
  cerrSeg: ['ACCESORIO', 'Cerradura de seguridad multipunto', 'Cerradura de 5 puntos con bombín antibumping', 'ud', 25, 5, 1, 120],
  junta: ['MATERIAL', 'Junta EPDM', 'Junta de estanqueidad de caucho EPDM', 'm', 1500, 300],
  tornilleria: ['MATERIAL', 'Kit de tornillería y anclajes', 'Tornillería inoxidable, tacos y calzos', 'ud', 400, 80],
  silicona: ['MATERIAL', 'Silicona neutra', 'Cartucho de 300 ml para sellado perimetral', 'cartucho', 200, 40],
  lama: ['MATERIA_PRIMA', 'Lama de aluminio térmica', 'Lama inyectada de poliuretano', 'm²', 150, 30],
  motor: ['ACCESORIO', 'Motor tubular para persiana', 'Motor de 10 Nm con mando a distancia', 'ud', 20, 5, 1, 145],
  malla: ['MATERIAL', 'Malla mosquitera de fibra', 'Malla de fibra de vidrio gris', 'm²', 120, 25],
  policarb: ['MATERIAL', 'Placa de policarbonato celular 16 mm', 'Placa con protección UV', 'm²', 90, 20],
};

// [tipo, nombre, descripción, categoría, subcategoría, unidad, duración (min), coste, base venta sin IVA, imagen,
//  tamaños {PEQUENA, MEDIANA, GRANDE} con IVA, receta {componente: cantidad}, opciones]
const PRODUCTOS = [
  ['VENTANAS', 'Ventana corredera de aluminio 2 hojas', 'Corredera de aluminio con doble acristalamiento y cierre de embutir', 'Ventanas', 'Aluminio', 'ud', 120, 210, 380, 'ventana-corredera',
    { PEQUENA: 399, MEDIANA: 489, GRANDE: 649 }, { perfCor: 6, vidrio: 1.8, rodamiento: 2, manilla: 1, junta: 12, tornilleria: 1, silicona: 1 }, { extras: 2 }],
  ['VENTANAS', 'Ventana oscilobatiente de aluminio RPT', 'Practicable oscilobatiente con rotura de puente térmico', 'Ventanas', 'Aluminio', 'ud', 150, 260, 450, 'ventana-oscilobatiente',
    { PEQUENA: 469, MEDIANA: 569, GRANDE: 759 }, { perfAlu: 5.5, vidrio: 1.5, herrOsc: 1, manilla: 1, bisagra: 3, junta: 11, tornilleria: 1, silicona: 1 }, { extras: 2 }],
  ['VENTANAS', 'Ventana oscilobatiente de PVC 1 hoja', 'Ventana de PVC de 5 cámaras con herraje oscilobatiente', 'Ventanas', 'PVC', 'ud', 120, 190, 360, 'ventana-pvc',
    { PEQUENA: 379, MEDIANA: 459, GRANDE: 599 }, { perfPvc: 5, vidrio: 1.2, herrOsc: 1, manilla: 1, bisagra: 2, junta: 10, tornilleria: 1 }, { extras: 1 }],
  ['VENTANAS', 'Ventana practicable de PVC 2 hojas', 'Ventana de PVC de dos hojas, una oscilobatiente', 'Ventanas', 'PVC', 'ud', 150, 280, 520, 'ventana-pvc',
    { PEQUENA: 559, MEDIANA: 659, GRANDE: 849 }, { perfPvc: 8, vidrio: 2.2, herrOsc: 1, manilla: 1, bisagra: 4, junta: 16, tornilleria: 1 }, { extras: 1 }],
  ['VENTANAS', 'Ventana abatible de baño de PVC', 'Ventana pequeña abatible con vidrio translúcido', 'Ventanas', 'PVC', 'ud', 90, 120, 230, 'ventana-pvc',
    null, { perfPvc: 3, vidrio: 0.5, bisagra: 2, manilla: 1, junta: 6, tornilleria: 1 }, {}],
  ['PUERTAS', 'Puerta de entrada de aluminio con panel', 'Puerta de calle con panel sándwich y cerradura de seguridad', 'Puertas', 'Aluminio', 'ud', 240, 620, 1150, 'puerta-entrada',
    null, { perfAlu: 8, bisagra: 4, cerrSeg: 1, manilla: 1, junta: 14, tornilleria: 2 }, { extras: 1 }],
  ['PUERTAS', 'Puerta balconera de PVC', 'Balconera oscilobatiente de PVC con zócalo reforzado', 'Puertas', 'PVC', 'ud', 180, 380, 690, 'puerta-balconera',
    { PEQUENA: 749, MEDIANA: 849, GRANDE: 1049 }, { perfPvc: 9, vidrio: 2.5, herrOsc: 1, manilla: 1, bisagra: 3, junta: 16, tornilleria: 1 }, { extras: 2 }],
  ['PUERTAS', 'Puerta corredera elevable de aluminio', 'Gran corredera elevable para salón y terraza', 'Puertas', 'Aluminio', 'ud', 300, 1100, 1990, 'puerta-corredera',
    null, { perfCor: 12, vidrio: 5, rodamiento: 4, manilla: 1, junta: 24, tornilleria: 2, silicona: 2 }, { extras: 1 }],
  ['CERRAMIENTOS', 'Cerramiento de terraza de aluminio', 'Módulo corredero de 1,5 m de ancho para cerrar terrazas', 'Cerramientos', 'Terrazas', 'módulo', 90, 330, 620, 'cerramiento',
    null, { perfCor: 4, vidrio: 2.2, rodamiento: 2, junta: 8, tornilleria: 1, silicona: 1 }, {}],
  ['CERRAMIENTOS', 'Cortina de cristal sin perfiles', 'Hoja de vidrio templado plegable para porches', 'Cerramientos', 'Cortinas de cristal', 'hoja', 45, 150, 290, 'cerramiento',
    null, { vidrioSeg: 0.9, rodamiento: 1, junta: 3, tornilleria: 0.5 }, {}],
  ['CERRAMIENTOS', 'Techo de policarbonato para porche', 'Cubierta de policarbonato celular sobre estructura de aluminio', 'Cerramientos', 'Techos', 'm²', 30, 48, 95, 'techo',
    null, { policarb: 1.05, perfAlu: 1.2, tornilleria: 0.5, silicona: 0.3 }, {}],
  ['PERSIANAS', 'Persiana de aluminio térmica', 'Persiana de lamas inyectadas con recogedor de cinta', 'Persianas', 'Manuales', 'ud', 60, 70, 145, 'persiana',
    { PEQUENA: 139, MEDIANA: 175, GRANDE: 239 }, { lama: 1.6, tornilleria: 1 }, { extras: 1 }],
  ['PERSIANAS', 'Persiana motorizada con mando', 'Persiana térmica con motor tubular y mando a distancia', 'Persianas', 'Motorizadas', 'ud', 90, 190, 340, 'persiana',
    null, { lama: 1.6, motor: 1, tornilleria: 1 }, {}],
  ['MOSQUITERAS', 'Mosquitera enrollable', 'Mosquitera enrollable estándar de 120 × 150 cm, lista para montar', 'Mosquiteras', 'Enrollables', 'ud', 30, 28, 59, 'mosquitera',
    null, {}, { stock: 15, minimo: 5 }],
  ['MOSQUITERAS', 'Mosquitera plisada para puerta', 'Mosquitera plisada lateral a medida para balconeras', 'Mosquiteras', 'Plisadas', 'ud', 45, 65, 135, 'mosquitera',
    null, { malla: 2.2, perfAlu: 1, tornilleria: 1 }, {}],
  ['MOSQUITERAS', 'Kit de mantenimiento de carpintería', 'Lubricante, limpiador de perfiles y juntas de repuesto', 'Mosquiteras', 'Accesorios', 'kit', 0, 9, 19, 'kit',
    null, {}, { stock: 30, minimo: 8 }],
];

// [tipo, nombre, descripción, categoría, duración, precio sin IVA, imagen]
const SERVICIOS = [
  ['MEDICIÓN', 'Medición y toma de datos en obra', 'Visita técnica para medir huecos y asesorar sobre materiales', 'Visitas técnicas', 60, 30, 'medicion'],
  ['INSTALACIÓN', 'Instalación de ventana', 'Colocación, nivelado, anclaje y sellado de una ventana', 'Instalación', 90, 65, 'instalacion'],
  ['INSTALACIÓN', 'Instalación de puerta', 'Colocación y ajuste de puerta de entrada o balconera', 'Instalación', 120, 95, 'instalacion'],
  ['INSTALACIÓN', 'Montaje de cerramiento', 'Montaje completo de cerramiento de terraza o porche', 'Instalación', 240, 280, 'instalacion'],
  ['INSTALACIÓN', 'Retirada de carpintería antigua', 'Desmontaje y retirada de ventana o puerta existente', 'Instalación', 60, 40, 'instalacion'],
  ['REPARACIÓN', 'Reparación y ajuste de carpintería', 'Ajuste de herrajes, cambio de juntas y reparación de cierres', 'Asistencia técnica', 60, 55, 'reparacion'],
];

// [tipo, documento, nombre o razón social, apellido1, apellido2, razón social corta, teléfono, correo, domicilio]
const CLIENTES = {
  mariaJose: ['FISICA', '23456789K', 'María José', 'García', 'López', null, '611223344', 'mjgarcia@correo.test', 24],
  levante: ['JURIDICA', 'B30111222', 'Construcciones Levante Hábitat, S.L.', null, null, 'Levante Hábitat', '968334455', 'compras@levantehabitat.test', 28],
  antonio: ['FISICA', '27345678R', 'Antonio', 'Martínez', 'Pérez', null, '622334455', 'amartinez@correo.test', 26],
  comunidad: ['JURIDICA', 'H30222333', 'Comunidad de Propietarios Plaza Circular 3', null, null, 'CP Plaza Circular 3', '968445566', 'administracion@plazacircular3.test', 27],
  lucia: ['FISICA', '34567890W', 'Lucía', 'Fernández', 'Sánchez', null, '633445566', 'lfernandez@correo.test', 29],
  clinica: ['JURIDICA', 'B30333444', 'Clínica Dental Trapería, S.L.P.', null, null, 'Clínica Trapería', '968556677', 'gerencia@clinicatraperia.test', 31],
  pedro: ['FISICA', '29456781T', 'Pedro', 'Navarro', 'Ruiz', null, '644556677', 'pnavarro@correo.test', 30],
  inmobiliaria: ['JURIDICA', 'B30444555', 'Inmobiliaria Costa Cálida, S.L.', null, null, 'Costa Cálida', '968667788', 'obras@costacalida.test', 25],
};

// Documentos: [tipo, cliente, días respecto a hoy, líneas [producto o servicio, cantidad, tamaño], opciones]
const DOCUMENTOS = [
  ['PED', 'mariaJose', -14, [['Medición y toma de datos en obra', 1]], { finalizar: true }],
  ['PED', 'pedro', -12, [['Mosquitera enrollable', 2], ['Reparación y ajuste de carpintería', 1]], { finalizar: true }],
  ['PRE', 'antonio', -11, [['Cerramiento de terraza de aluminio', 5], ['Techo de policarbonato para porche', 12], ['Montaje de cerramiento', 1]], { convertir: true }],
  ['PED', 'mariaJose', -9, [['Ventana oscilobatiente de aluminio RPT', 2, 'MEDIANA'], ['Ventana corredera de aluminio 2 hojas', 1, 'GRANDE'], ['Instalación de ventana', 3]], { enCurso: true }],
  ['PED', 'levante', -8, [['Ventana oscilobatiente de PVC 1 hoja', 4, 'PEQUENA'], ['Ventana abatible de baño de PVC', 2], ['Puerta balconera de PVC', 2, 'MEDIANA']], {}],
  ['PRE', 'clinica', -7, [['Puerta de entrada de aluminio con panel', 1], ['Instalación de puerta', 1], ['Retirada de carpintería antigua', 1]], { convertir: true }],
  ['PRE', 'comunidad', -6, [['Ventana practicable de PVC 2 hojas', 6, 'GRANDE'], ['Instalación de ventana', 6], ['Retirada de carpintería antigua', 6]], {}],
  ['PED', 'lucia', -5, [['Persiana de aluminio térmica', 2, 'GRANDE'], ['Kit de mantenimiento de carpintería', 1]], {}],
  ['PED', 'inmobiliaria', -4, [['Puerta corredera elevable de aluminio', 1], ['Instalación de puerta', 1]], {}],
  ['PRE', 'lucia', -3, [['Persiana motorizada con mando', 3], ['Instalación de ventana', 3]], {}],
  ['PED', 'pedro', -2, [['Mosquitera plisada para puerta', 1], ['Mosquitera enrollable', 1]], {}],
  ['PED', 'levante', -1, [['Cortina de cristal sin perfiles', 4], ['Montaje de cerramiento', 1]], { franja: ['2027-01-11T08:00:00', '2027-01-11T15:00:00'] }],
  ['PRE', 'inmobiliaria', 0, [['Ventana oscilobatiente de PVC 1 hoja', 8, 'MEDIANA'], ['Persiana de aluminio térmica', 8, 'MEDIANA'], ['Instalación de ventana', 8]], {}],
];

// ---------------------------------------------------------------- Carga

async function main() {
  token = (await api('POST', '/usuarios/login', { usuUsu: 'jefe5', usuCon: 'jefe' })).token;
  if ((await api('GET', '/componentes')).length) throw new Error('Rogovent ya tiene componentes: la demo parece cargada.');

  console.log('· Empleados, recursos, agendas y horarios');
  for (const e of EMPLEADOS) {
    const persona = await api('POST', '/personas', { perTipPer: 'FISICA', perTipDoc: 'DNI', perDoc: e.doc, perNom: e.nom, perApe1: e.ape1, perApe2: e.ape2, perTel: e.tel,
      perEma: `${e.nom}.${e.ape1}@rogovent.test`.toLowerCase().normalize('NFD').replace(/\p{M}/gu, ''), perCauMov: 'Alta de plantilla' });
    const nombre = `${e.nom} ${e.ape1} · ${e.puesto}`;
    e.recurso = await api('POST', '/recursos', { reoNom: nombre, reoTip: 'EMPLEADO', perId: persona.perId, reoDes: e.des, reoOpe: true });
    e.agenda = await api('POST', '/agenda/recursos', { ragTip: 'EMPLEADO', ragRefId: e.recurso.reoId, ragNom: nombre, ragCap: 1, ragMarPre: 0, ragMarPos: 0, ragHorVis: e.hor[0], ragIntVis: 30 });
    await api('PUT', `/agenda/recursos/${e.agenda.ragId}/horarios`, e.dias.map(d => ({ horDia: d, horIni: d === 6 ? '09:00' : e.hor[0], horFin: d === 6 ? '13:00' : e.hor[1] })));
    for (const [dia, motivo] of FESTIVOS) await api('POST', `/agenda/recursos/${e.agenda.ragId}/excepciones`, { exrFec: dia, exrDis: false, exrMot: motivo });
  }

  console.log('· Tipos de producto y servicio');
  const tipos = {};
  for (const nombre of Object.keys(TIPOS_PRODUCTO)) tipos[nombre] = await api('POST', '/tipos-articulo/PRODUCTO', { nombre });
  for (const nombre of Object.keys(TIPOS_SERVICIO)) tipos[nombre] = await api('POST', '/tipos-articulo/SERVICIO', { nombre });
  for (const e of EMPLEADOS) await api('PUT', `/recursos/${e.recurso.reoId}/capacidades`, e.cap.map(([origen, tipo]) => ({ origen, tipo, activa: true })));

  console.log('· Componentes');
  const cmp = {};
  for (const [clave, [tip, nom, des, uni, sto, min, ext, pre]] of Object.entries(COMPONENTES)) {
    cmp[clave] = await api('POST', '/componentes', { cmpTip: tip, cmpNom: nom, cmpDes: des, cmpPreAdi: pre || 0, cmpIva: 21, cmpConSto: true, cmpUniMed: uni,
      cmpStoAct: sto, cmpStoMin: min, cmpCanExt: ext || null, ...Object.fromEntries(['Gluten', 'Crustaceos', 'Huevos', 'Pescado', 'Cacahuetes', 'Soja', 'Leche',
        'FrutosCascara', 'Apio', 'Mostaza', 'Sesamo', 'Sulfitos', 'Altramuces', 'Moluscos'].map(a => ['cmp' + a, false])) });
  }

  console.log('· Productos y servicios');
  const articulos = {};
  let orden = 1;
  for (const [tipo, nom, des, cat, sub, uni, dur, com, ven, imagen, tam, receta, op] of PRODUCTOS) {
    articulos[nom] = await api('POST', '/productos', {
      proId: 0, proTipPro: tipo, proNom: nom, proDes: des, proCat: cat, proSubCat: sub, proMar: 'Rogovent', proMod: sub, proPro: '',
      proPreCom: com, proDesCom: 0, proIvaCom: 21, proPreVen: ven, proPreDes: 0, proPreIva: 21, proPreFin: Math.round(ven * 121) / 100,
      proPrePequena: tam?.PEQUENA ?? null, proPreMediana: tam?.MEDIANA ?? null, proPreGrande: tam?.GRANDE ?? null,
      proConSto: !!op.stock, proStoAct: op.stock || 0, proStoMin: op.minimo || 0, proUniMed: uni, proObs: '', proDurMin: dur,
      proVisCat: true, proOrdCat: orden++, proMaxCmpAdi: op.extras ?? null, proCmpAdiIncl: 0, proNov: nom.includes('elevable'), proMejPre: nom.includes('PVC 1 hoja'), proOut: false,
      proIma: 'producto-predeterminado.png', componentes: Object.entries(receta).map(([c, prcCan]) => ({ cmpId: cmp[c].cmpId, prcCan })), proUbi: '', proFilMal: 0, proColMal: 0,
    });
    articulos[nom].imagen = imagen;
  }
  for (const [tipo, nom, des, cat, dur, ven, imagen] of SERVICIOS) {
    articulos[nom] = await api('POST', '/servicios', { serId: 0, serTipSer: tipo, serNom: nom, serDes: des, serCat: cat, serSubCat: '', serDurMin: dur, serPreVen: ven,
      serPreDes: 0, serPreIva: 21, serPreFin: Math.round(ven * 121) / 100, serObs: '', serVisCat: true, serIma: 'servicio-predeterminado.png' });
    articulos[nom].imagen = imagen;
  }

  console.log('· Clientes');
  const clientes = {};
  for (const [clave, [tip, doc, nom, ape1, ape2, corta, tel, ema, domId]] of Object.entries(CLIENTES)) {
    clientes[clave] = await api('POST', '/personas', tip === 'FISICA'
      ? { perTipPer: tip, perTipDoc: 'DNI', perDoc: doc, perNom: nom, perApe1: ape1, perApe2: ape2, perTel: tel, perEma: ema, domId, perCauMov: 'Alta de cliente' }
      : { perTipPer: tip, perTipDoc: 'C.I.F.', perDoc: doc, perRazSocLar: nom, perRazSocCor: corta, perTel: tel, perEma: ema, domId, perCauMov: 'Alta de cliente' });
  }

  console.log('· Presupuestos, pedidos, albaranes y facturas');
  const pedidos = [];
  for (const [tipo, cliente, dias, lineas, op] of DOCUMENTOS) {
    const detalles = lineas.map(([nombre, dvdCan, dvdTam]) => {
      const a = articulos[nombre];
      if (!a) throw new Error('Artículo desconocido: ' + nombre);
      const producto = a.proId !== undefined;
      const precioFinal = producto && dvdTam ? a[{ PEQUENA: 'proPrePequena', MEDIANA: 'proPreMediana', GRANDE: 'proPreGrande' }[dvdTam]] : null;
      return { dvdTipLin: producto ? 'P' : 'S', proId: producto ? a.proId : null, serId: producto ? null : a.serId, dvdCan,
        dvdPre: precioFinal ? Math.round(precioFinal / 1.21 * 10000) / 10000 : (producto ? a.proPreVen : a.serPreVen), dvdDes: 0, dvdIva: 21, dvdTam: dvdTam || null, dvdCmpSel: null };
    });
    const documento = await api('POST', `/documentos-venta/${tipo}`, { perId: clientes[cliente].perId, dovFec: fecha(dias), dovEst: tipo === 'PED' ? 'EMITIDO' : 'BORRADOR',
      dovOri: 'INTERNO', dovPlanIni: op.franja?.[0] || null, dovPlanFin: op.franja?.[1] || null,
      dovObs: tipo === 'PRE' ? 'Presupuesto válido durante 30 días. Medidas definitivas tras la visita técnica.' : '', detalles });
    const pedido = op.convertir ? await api('POST', `/documentos-venta/PRE/${documento.dovId}/convertir`) : tipo === 'PED' ? documento : null;
    if (pedido) pedidos.push({ pedido, op });
  }

  console.log('· Estados de tareas');
  const reservas = await api('GET', `/agenda/reservas?desde=${fecha(-40)}T00:00:00&hasta=${fecha(90)}T23:59:59`);
  const estado = (tarId, valor) => api('PUT', `/empleados/mi-agenda/tareas/${tarId}/estado`, { estado: valor });
  let primero = true;
  for (const { pedido, op } of pedidos) {
    const tareas = reservas.filter(r => r.dovId === pedido.dovId).flatMap(r => r.tareas).sort((a, b) => a.tarIniPre.localeCompare(b.tarIniPre));
    if (op.finalizar) {
      for (const t of tareas) { await estado(t.tarId, 'EN_CURSO'); await estado(t.tarId, 'FINALIZADO'); }
      if (primero && tareas.length) { await api('PUT', `/empleados/mi-agenda/tareas/${tareas[0].tarId}/pagado`, { pagado: true }); primero = false; }
    }
    if (op.enCurso && tareas.length > 1) { await estado(tareas[0].tarId, 'EN_CURSO'); await estado(tareas[0].tarId, 'FINALIZADO'); await estado(tareas[1].tarId, 'EN_CURSO'); }
  }

  console.log('· Inventario');
  await api('POST', `/inventario/COMPONENTE/${cmp.perfAlu.cmpId}/entrada`, { cantidad: 180, causa: 'COMPRA_SIN_DOCUMENTO', observaciones: 'Partida de perfiles de Extrusiones del Segura' });
  await api('POST', `/inventario/COMPONENTE/${cmp.vidrio.cmpId}/salida`, { cantidad: 2.4, causa: 'ROTURA', observaciones: 'Vidrio roto en la descarga' });
  await api('POST', `/inventario/COMPONENTE/${cmp.junta.cmpId}/recuento`, { stockContado: 1360, observaciones: 'Recuento de fin de mes' });
  await api('POST', `/inventario/PRODUCTO/${articulos['Kit de mantenimiento de carpintería'].proId}/salida`, { cantidad: 2, causa: 'CONSUMO_INTERNO', observaciones: 'Uso en reparaciones' });

  console.log('· Imágenes');
  const subir = async (modulo, tipoRegistro, registroId, codigoRuta, archivo, nombre) => {
    const ruta = path.join(IMAGENES, archivo + '.png');
    if (!fs.existsSync(ruta)) { console.log('  sin imagen', archivo); return; }
    const form = new FormData();
    for (const [k, v] of Object.entries({ modulo, tipoRegistro, registroId, codigoRuta, nombre, tipo: 'ORIGINAL' })) form.append(k, String(v));
    form.append('archivo', new Blob([fs.readFileSync(ruta)], { type: 'image/png' }), archivo + '.png');
    const adjunto = await api('POST', '/adjuntos', undefined, form);
    await api('PUT', `/adjuntos/${adjunto.adjId}/principal?codigoRuta=${codigoRuta}`);
  };
  await subir('EMPRESAS', 'EMPRESA', 5, 'RUTA_DOCUMENTOS_EMPRESAS', 'logo-rogovent', 'Logotipo Rogovent');
  for (const [nombre, archivo] of Object.entries(TIPOS_PRODUCTO)) await subir('PRODUCTOS', 'TIPO_PRODUCTO', tipos[nombre].id, 'RUTA_DOCUMENTOS_PRODUCTOS', archivo, 'Imagen de ' + nombre.toLowerCase());
  for (const [nombre, archivo] of Object.entries(TIPOS_SERVICIO)) await subir('SERVICIOS', 'TIPO_SERVICIO', tipos[nombre].id, 'RUTA_DOCUMENTOS_SERVICIOS', archivo, 'Imagen de ' + nombre.toLowerCase());
  for (const a of Object.values(articulos)) {
    if (a.proId !== undefined) await subir('PRODUCTOS', 'PRODUCTO', a.proId, 'RUTA_DOCUMENTOS_PRODUCTOS', a.imagen, a.proNom);
    else await subir('SERVICIOS', 'SERVICIO', a.serId, 'RUTA_DOCUMENTOS_SERVICIOS', a.imagen, a.serNom);
  }

  console.log('PEDIDOS ' + JSON.stringify(pedidos.map(p => ({ dovId: p.pedido.dovId, dovNum: p.pedido.dovNum, ...p.op })), null, 1));
  console.log(`Carga completada: ${EMPLEADOS.length} empleados, ${Object.keys(COMPONENTES).length} componentes, ${PRODUCTOS.length} productos, ${SERVICIOS.length} servicios, ${Object.keys(CLIENTES).length} clientes, ${DOCUMENTOS.length} documentos.`);
}

main().catch(e => { console.error(e.message); process.exit(1); });
