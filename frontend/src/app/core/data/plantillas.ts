import type { AlineacionCampo, CampoOrden, Plantilla } from '../types';

export const ORDEN_PLANTILLA: CampoOrden[] = [
  'logo', 'marca', 'ref', 'desc', 'meta', 'extra', 'lote', 'barcode'
];

export const VISIBLES_PLANTILLA: Record<CampoOrden, boolean> = {
  logo: false,
  marca: false,
  ref: true,
  desc: true,
  meta: false,
  extra: false,
  lote: true,
  barcode: true
};

export const ALINEACION_PLANTILLA: Partial<Record<CampoOrden, AlineacionCampo>> = {
  desc: 'center',
  extra: 'center'
};

function plantilla(id: string, nombre: string, ancho: number, alto: number): Plantilla {
  return {
    id,
    nombre,
    ancho,
    alto,
    orientacion: 'horizontal',
    orden: ORDEN_PLANTILLA.slice(),
    visibles: {...VISIBLES_PLANTILLA},
    alineacion: {...ALINEACION_PLANTILLA}
  };
}

export const PLANTILLAS: Plantilla[] = [
  plantilla('30x30',   '30 × 30',   30,  30),
  plantilla('33x30',   '33 × 30',   33,  30),
  plantilla('30x20',   '30 × 20',   30,  20),
  plantilla('40x30',   '40 × 30',   40,  30),
  plantilla('80x60',   '80 × 60',   80,  60),
  plantilla('100x148', '100 × 148', 148, 100)
];

export const plantillaDe = (id: string): Plantilla =>
  PLANTILLAS.find(p => p.id === id) ?? PLANTILLAS[0];
