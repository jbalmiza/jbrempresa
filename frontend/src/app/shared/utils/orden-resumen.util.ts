/** Orden funcional antes de limitar; sin fecha al final, sin mutar el origen. */
export function ordenarResumen<T>(filas:readonly T[],fecha:(fila:T)=>string|null|undefined,pendientes=false):T[]{
 const tiempo=(v:T)=>{const s=fecha(v);if(!s)return null;const n=Date.parse(s);return Number.isFinite(n)?n:null;};
 return [...filas].sort((a,b)=>{const x=tiempo(a),y=tiempo(b);if(x===null)return y===null?0:1;if(y===null)return -1;return pendientes?x-y:y-x;});
}
