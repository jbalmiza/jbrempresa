function escapar(texto:string):string {
  return texto.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

function linea(texto:string):string {
  let salida=escapar(texto);
  salida=salida.replace(/`([^`]+)`/g,'<code>$1</code>');
  salida=salida.replace(/\*\*([^*]+)\*\*/g,'<strong>$1</strong>');
  salida=salida.replace(/\*([^*]+)\*/g,'<em>$1</em>');
  salida=salida.replace(/\[([^\]]+)]\(([^)]+)\)/g,(_,etiqueta,destino)=>{
    const href=String(destino).trim();
    if(/^https?:\/\//i.test(href)) return `<a href="${escapar(href)}" target="_blank" rel="noopener">${etiqueta}</a>`;
    return `<a href="#" data-enlace-doc="${escapar(href)}">${etiqueta}</a>`;
  });
  return salida;
}

function esSeparadorTabla(linea:string):boolean {
  return /^\s*\|?\s*:?-{3,}:?\s*(\|\s*:?-{3,}:?\s*)+\|?\s*$/.test(linea);
}

function celdas(lineaTabla:string):string[] {
  return lineaTabla.trim().replace(/^\|/,'').replace(/\|$/,'').split('|').map(celda=>celda.trim());
}

export function renderizarMarkdown(markdown:string):string {
  const lineas=(markdown||'').replace(/\r/g,'').split('\n');
  const html:string[]=[];
  let indice=0;
  while(indice<lineas.length){
    const actual=lineas[indice];
    if(!actual.trim()){indice++;continue}
    if(actual.trim().startsWith('```')){
      const codigo:string[]=[];indice++;
      while(indice<lineas.length&&!lineas[indice].trim().startsWith('```')) codigo.push(lineas[indice++]);
      indice++;
      html.push(`<pre><code>${escapar(codigo.join('\n'))}</code></pre>`);continue;
    }
    const titulo=actual.match(/^(#{1,6})\s+(.+)$/);
    if(titulo){const nivel=titulo[1].length;html.push(`<h${nivel}>${linea(titulo[2])}</h${nivel}>`);indice++;continue}
    if(indice+1<lineas.length&&actual.includes('|')&&esSeparadorTabla(lineas[indice+1])){
      const cabecera=celdas(actual);indice+=2;const filas:string[][]=[];
      while(indice<lineas.length&&lineas[indice].includes('|')&&lineas[indice].trim())filas.push(celdas(lineas[indice++]));
      html.push(`<div class="tabla-markdown"><table><thead><tr>${cabecera.map(c=>`<th>${linea(c)}</th>`).join('')}</tr></thead><tbody>${filas.map(f=>`<tr>${f.map(c=>`<td>${linea(c)}</td>`).join('')}</tr>`).join('')}</tbody></table></div>`);continue;
    }
    if(/^\s*[-*+]\s+/.test(actual)){
      const elementos:string[]=[];
      while(indice<lineas.length&&/^\s*[-*+]\s+/.test(lineas[indice]))elementos.push(lineas[indice++].replace(/^\s*[-*+]\s+/,''));
      html.push(`<ul>${elementos.map(e=>`<li>${linea(e)}</li>`).join('')}</ul>`);continue;
    }
    if(/^\s*\d+\.\s+/.test(actual)){
      const elementos:string[]=[];
      while(indice<lineas.length&&/^\s*\d+\.\s+/.test(lineas[indice]))elementos.push(lineas[indice++].replace(/^\s*\d+\.\s+/,''));
      html.push(`<ol>${elementos.map(e=>`<li>${linea(e)}</li>`).join('')}</ol>`);continue;
    }
    if(/^\s*>\s?/.test(actual)){html.push(`<blockquote>${linea(actual.replace(/^\s*>\s?/,''))}</blockquote>`);indice++;continue}
    if(/^\s*---+\s*$/.test(actual)){html.push('<hr>');indice++;continue}
    const parrafo:string[]=[actual.trim()];indice++;
    while(indice<lineas.length&&lineas[indice].trim()&&!/^(#{1,6})\s+/.test(lineas[indice])&&!/^\s*[-*+]\s+/.test(lineas[indice])&&!/^\s*\d+\.\s+/.test(lineas[indice])&&!lineas[indice].trim().startsWith('```'))parrafo.push(lineas[indice++].trim());
    html.push(`<p>${linea(parrafo.join(' '))}</p>`);
  }
  return html.join('');
}
