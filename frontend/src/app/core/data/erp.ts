import type { AlbaranResumen, Articulo, LineaAlbaran } from '../types';
import { ORIGEN } from './origen';
import { SEED_DEMO } from './seed-demo';
import { normalizaArticulo } from './normaliza';

/* La aplicación solo habla con este objeto. */
export const ERP = {
  async buscar(q: string, signal?: AbortSignal): Promise<Articulo[]> {
    if(ORIGEN().modo === 'demo'){
      const s = q.toLowerCase();
      return SEED_DEMO.filter(a =>
        a.ref.toLowerCase().includes(s) || a.desc.toLowerCase().includes(s) ||
        a.code.includes(s)).slice(0,8);
    }
    const data = await fetchJson(`/articulos?q=${encodeURIComponent(q)}&limit=8`, signal);
    return filas(data).map(normalizaArticulo).filter(Boolean) as Articulo[];
  },
  async porRef(ref: string, signal?: AbortSignal): Promise<Articulo | null> {
    if(ORIGEN().modo === 'demo') return SEED_DEMO.find(a=>a.ref===ref) || null;
    const data = await fetchJson(`/articulos/${encodeURIComponent(ref)}`, signal);
    const a = normalizaArticulo(data.articulo || data);
    if(!a) throw new Error('Al artículo le falta la referencia o la descripción.');
    return a;
  },
  /** Cabeceras de albaranes de compra (modo api). */
  async albaranes(q: string, signal?: AbortSignal): Promise<AlbaranResumen[]> {
    if(ORIGEN().modo === 'demo') return [];
    const data = await fetchJson(`/albaranes?q=${encodeURIComponent(q)}&limit=50`, signal);
    return filas(data) as AlbaranResumen[];
  },
  /** Líneas de un albarán concreto (modo api). */
  async lineas(numero: number, signal?: AbortSignal): Promise<LineaAlbaran[]> {
    if(ORIGEN().modo === 'demo') return [];
    const data = await fetchJson(`/albaranes/${numero}/lineas`, signal);
    return filas(data) as LineaAlbaran[];
  }
};

function filas(data: any): any[] {
  return Array.isArray(data) ? data : (data.articulos || data.items || data.data || []);
}

async function fetchJson(ruta: string, signal?: AbortSignal): Promise<any> {
  const {base, token} = ORIGEN();
  if(!base) throw new Error('Falta la URL del backend en ORIGEN.base.');
  let r: Response;
  try{
    const headers: Record<string, string> = {Accept: 'application/json'};
    if(token) headers['Authorization'] = 'Bearer ' + token;
    r = await fetch(base.replace(/\/$/,'') + ruta, {signal, headers});
  }catch(err){
    if((err as Error).name === 'AbortError') throw err;
    throw new Error('No se llega al servidor. Comprueba la URL, la VPN y el CORS.');
  }
  if(r.status === 401 || r.status === 403) throw new Error('El servidor rechaza las credenciales (' + r.status + ').');
  if(!r.ok) throw new Error('El servidor respondió ' + r.status + '.');
  try{ return await r.json(); }
  catch(_){ throw new Error('La respuesta no es JSON válido.'); }
}
