import type { Estado, Tamanyo } from '../types';

export const STEPS = ['Rellenar datos', 'Elegir plantilla', 'Previsualizar', 'Imprimir'];

export function tamanyoDe(st: Pick<Estado, 'plantillaId' | 'ancho' | 'alto'>): Tamanyo {
  return {id: st.plantillaId, w: st.ancho, h: st.alto};
}
