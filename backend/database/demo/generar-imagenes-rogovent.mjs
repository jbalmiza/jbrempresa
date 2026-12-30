// Genera las ilustraciones vectoriales de Rogovent (SVG) y su versión PNG mediante Chrome sin interfaz.
// Uso: node backend/database/demo/generar-imagenes-rogovent.mjs [carpeta destino] [ruta de chrome.exe]
import fs from 'node:fs';
import path from 'node:path';
import { execFileSync } from 'node:child_process';

const destino = path.resolve(process.argv[2] || 'data/imagenes/empresa-5/demo');
const chrome = process.argv[3] || 'C:/Program Files/Google/Chrome/Application/chrome.exe';
fs.mkdirSync(destino, { recursive: true });

const C = { fondo: '#eef3f7', suelo: '#dde6ee', marco: '#8a96a3', marcoOsc: '#5f6b78', pvc: '#f7f8fa', pvcBorde: '#b9c2cc', vidrio: '#cfe6f5', vidrio2: '#a9d1ec',
  acento: '#e8833a', texto: '#2f3b48', lama: '#c3ccd5', malla: '#9aa7b4' };
const defs = `<defs><linearGradient id="v" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${C.vidrio}"/><stop offset="1" stop-color="${C.vidrio2}"/></linearGradient>
<pattern id="m" width="6" height="6" patternUnits="userSpaceOnUse"><path d="M0 0H6M0 0V6" stroke="${C.malla}" stroke-width="0.8"/></pattern></defs>`;
const lienzo = (contenido, ancho = 512, alto = 384) => `<svg xmlns="http://www.w3.org/2000/svg" width="${ancho}" height="${alto}" viewBox="0 0 ${ancho} ${alto}">${defs}
<rect width="${ancho}" height="${alto}" fill="${C.fondo}"/><rect y="${alto - 46}" width="${ancho}" height="46" fill="${C.suelo}"/>${contenido}</svg>`;
const brillo = (x, y, w, h) => `<path d="M${x + w * 0.15} ${y + h * 0.8} L${x + w * 0.55} ${y + h * 0.15}" stroke="#fff" stroke-opacity=".55" stroke-width="6" stroke-linecap="round"/>`;
const hoja = (x, y, w, h, marco = C.marco, grosor = 10) => `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="3" fill="${marco}"/>
<rect x="${x + grosor}" y="${y + grosor}" width="${w - 2 * grosor}" height="${h - 2 * grosor}" fill="url(#v)"/>${brillo(x + grosor, y + grosor, w - 2 * grosor, h - 2 * grosor)}`;
const manilla = (x, y) => `<rect x="${x - 3}" y="${y - 14}" width="6" height="28" rx="3" fill="${C.marcoOsc}"/>`;

const dibujos = {
  'ventana-corredera': lienzo(`<rect x="96" y="56" width="320" height="250" rx="4" fill="${C.marcoOsc}"/>${hoja(108, 68, 160, 226)}${hoja(244, 68, 160, 226)}${manilla(258, 180)}
<path d="M300 320 h60 m-10 -8 l10 8 -10 8" stroke="${C.acento}" stroke-width="5" fill="none" stroke-linecap="round"/>`),
  'ventana-oscilobatiente': lienzo(`<rect x="136" y="48" width="240" height="262" rx="4" fill="${C.marcoOsc}"/>${hoja(148, 60, 216, 238)}${manilla(348, 180)}
<path d="M160 290 L256 74 L352 290" stroke="${C.acento}" stroke-width="3" stroke-dasharray="8 6" fill="none"/>`),
  'ventana-pvc': lienzo(`<rect x="110" y="52" width="292" height="256" rx="6" fill="${C.pvcBorde}"/>${hoja(120, 62, 136, 236, C.pvc, 14)}${hoja(256, 62, 136, 236, C.pvc, 14)}
${manilla(244, 180)}<rect x="110" y="52" width="292" height="256" rx="6" fill="none" stroke="${C.pvcBorde}" stroke-width="2"/>`),
  'puerta-entrada': lienzo(`<rect x="170" y="36" width="172" height="306" rx="4" fill="${C.marcoOsc}"/><rect x="182" y="48" width="148" height="294" fill="#7d8996"/>
<rect x="198" y="68" width="116" height="70" fill="url(#v)"/><rect x="198" y="156" width="116" height="160" rx="2" fill="#6b7784"/>
<rect x="208" y="166" width="96" height="140" fill="none" stroke="#8b97a3" stroke-width="3"/>${manilla(318, 210)}<circle cx="318" cy="238" r="5" fill="${C.acento}"/>`),
  'puerta-balconera': lienzo(`<rect x="150" y="30" width="212" height="312" rx="6" fill="${C.pvcBorde}"/>${hoja(160, 40, 192, 236, C.pvc, 14)}
<rect x="160" y="276" width="192" height="66" fill="${C.pvc}"/><rect x="176" y="288" width="160" height="42" fill="none" stroke="${C.pvcBorde}" stroke-width="3"/>${manilla(340, 190)}`),
  'puerta-corredera': lienzo(`<rect x="56" y="40" width="400" height="302" rx="4" fill="${C.marcoOsc}"/>${hoja(68, 52, 200, 290)}${hoja(244, 52, 200, 290)}
${manilla(258, 200)}<path d="M120 365 h272" stroke="${C.acento}" stroke-width="6" stroke-linecap="round"/>`),
  cerramiento: lienzo(`<rect x="40" y="70" width="432" height="16" fill="${C.marco}"/><rect x="40" y="300" width="432" height="14" fill="${C.marco}"/>
${[0, 1, 2, 3].map(i => hoja(44 + i * 106, 86, 112, 214, C.marco, 7)).join('')}<path d="M30 70 L256 26 L482 70" fill="none" stroke="${C.marcoOsc}" stroke-width="8"/>
<circle cx="420" cy="48" r="16" fill="${C.acento}" opacity=".85"/>`),
  techo: lienzo(`<path d="M60 120 L452 70 L452 92 L60 142 Z" fill="${C.vidrio2}" stroke="${C.marco}" stroke-width="4"/>
${[0, 1, 2, 3, 4, 5].map(i => `<path d="M${90 + i * 66} ${138 - i * 8.4} L${90 + i * 66} ${118 - i * 8.4}" stroke="${C.marco}" stroke-width="3"/>`).join('')}
<rect x="80" y="134" width="12" height="204" fill="${C.marcoOsc}"/><rect x="420" y="86" width="12" height="252" fill="${C.marcoOsc}"/>
<circle cx="110" cy="56" r="22" fill="${C.acento}" opacity=".85"/>`),
  persiana: lienzo(`<rect x="126" y="40" width="260" height="46" rx="6" fill="${C.marcoOsc}"/><rect x="136" y="86" width="240" height="214" fill="url(#v)"/>
${Array.from({ length: 9 }, (_, i) => `<rect x="136" y="${86 + i * 16}" width="240" height="13" rx="2" fill="${C.lama}" stroke="${C.marco}" stroke-width="1"/>`).join('')}
<rect x="126" y="86" width="10" height="214" fill="${C.marco}"/><rect x="376" y="86" width="10" height="214" fill="${C.marco}"/>
<rect x="392" y="120" width="8" height="120" rx="4" fill="${C.acento}"/>`),
  mosquitera: lienzo(`<rect x="140" y="50" width="232" height="258" rx="4" fill="${C.marco}"/><rect x="152" y="62" width="208" height="234" fill="url(#v)"/>
<rect x="152" y="62" width="208" height="234" fill="url(#m)"/><rect x="140" y="50" width="232" height="26" rx="4" fill="${C.marcoOsc}"/>
<rect x="232" y="286" width="48" height="12" rx="6" fill="${C.acento}"/>`),
  kit: lienzo(`<rect x="150" y="150" width="212" height="170" rx="12" fill="${C.marcoOsc}"/><rect x="150" y="150" width="212" height="44" rx="12" fill="${C.acento}"/>
<rect x="232" y="128" width="48" height="30" rx="8" fill="none" stroke="${C.marcoOsc}" stroke-width="8"/>
<rect x="180" y="214" width="34" height="80" rx="8" fill="#fff"/><rect x="226" y="230" width="60" height="64" rx="8" fill="${C.vidrio2}"/><circle cx="318" cy="262" r="26" fill="${C.lama}"/>`),
  medicion: lienzo(`${hoja(110, 60, 200, 230)}<rect x="300" y="170" width="120" height="64" rx="10" fill="${C.acento}"/><circle cx="340" cy="202" r="18" fill="#fff"/>
<path d="M110 312 H310 M110 304 v16 M310 304 v16 M330 60 V290 M322 60 h16 M322 290 h16" stroke="${C.texto}" stroke-width="3"/>`),
  instalacion: lienzo(`${hoja(90, 60, 200, 240)}<path d="M330 290 L410 110" stroke="${C.marcoOsc}" stroke-width="14" stroke-linecap="round"/>
<path d="M392 96 l30 -30 l26 26 -30 30 z" fill="${C.acento}"/><path d="M300 330 h150" stroke="${C.marco}" stroke-width="6" stroke-linecap="round"/>`),
  reparacion: lienzo(`${hoja(120, 60, 190, 240)}<path d="M330 120 a40 40 0 1 0 50 50 l60 60 -20 20 -60 -60 a40 40 0 0 1 -30 -70z" fill="${C.acento}"/>
<circle cx="350" cy="150" r="12" fill="${C.fondo}"/>`),
  'logo-rogovent': `<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 512 512">${defs}<rect width="512" height="512" rx="64" fill="#ffffff"/>
<rect x="136" y="70" width="240" height="240" rx="18" fill="${C.marcoOsc}"/><rect x="154" y="88" width="96" height="204" fill="url(#v)"/><rect x="262" y="88" width="96" height="204" fill="url(#v)"/>
<path d="M136 330 H376" stroke="${C.acento}" stroke-width="14" stroke-linecap="round"/>
<text x="256" y="412" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="68" font-weight="700" letter-spacing="4" fill="${C.texto}">ROGOVENT</text>
<text x="256" y="452" text-anchor="middle" font-family="Segoe UI, Arial, sans-serif" font-size="22" letter-spacing="3" fill="${C.marcoOsc}">ALUMINIO · PVC · CERRAMIENTOS</text></svg>`,
};
// Imágenes de los tipos: reutilizan la ilustración más representativa.
Object.assign(dibujos, { ventanas: dibujos['ventana-oscilobatiente'], puertas: dibujos['puerta-entrada'], cerramientos: dibujos.cerramiento,
  persianas: dibujos.persiana, mosquiteras: dibujos.mosquitera });

for (const [nombre, svg] of Object.entries(dibujos)) {
  const svgRuta = path.join(destino, nombre + '.svg');
  fs.writeFileSync(svgRuta, svg);
  const [, ancho, alto] = svg.match(/width="(\d+)" height="(\d+)"/);
  execFileSync(chrome, ['--headless=new', '--disable-gpu', '--hide-scrollbars', `--window-size=${ancho},${alto}`, `--screenshot=${path.join(destino, nombre + '.png')}`,
    'file:///' + svgRuta.replace(/\\/g, '/')], { stdio: 'ignore' });
}
console.log(`${Object.keys(dibujos).length} imágenes generadas en ${destino}`);
