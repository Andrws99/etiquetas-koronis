import type { Estado, Logo } from '../types';
import { ORDEN_PLANTILLA, VISIBLES_PLANTILLA } from '../data/plantillas';
import { compose } from './compose';
import { svgLabel } from './svg';
import { zpl } from './zpl';

function estado(over: Partial<Estado> = {}): Estado {
  return {
    fase: 'diseno',
    step: 3,
    plantillaId: '30x30',
    ancho: 30,
    alto: 30,
    orientacion: 'horizontal',
    marca: '',
    ref: '500598',
    desc: 'PLUMERO AVESTRUZ MAXI EXTENSIBLE',
    uds: '',
    lote: '',
    extra: '',
    code: '8436025811529',
    sym: 'ean13',
    copies: 1,
    fitScale: 1,
    route: null,
    q: '',
    resultados: [],
    buscando: false,
    errorBusqueda: null,
    articulo: null,
    locked: true,
    order: ORDEN_PLANTILLA.slice(),
    ordenOriginal: ORDEN_PLANTILLA.slice(),
    visibles: {...VISIBLES_PLANTILLA},
    logo: null,
    dither: true,
    qAlbaran: '',
    albaranes: [],
    albaranSel: null,
    lineas: [],
    albaranBuscando: false,
    lineasCargando: false,
    errorAlbaran: null,
    ...over
  };
}

describe('visibilidad de campos', () => {
  const logo: Logo = {src: 'logo.png', img: new Image(), mode: 'line'};
  const conOcultos = estado({
    logo,
    marca: 'NEWMOP',
    uds: '72',
    extra: 'INCLUYE ASA',
    lote: 'L1'
  });

  it('compone solo ref, desc, lote y barcode aunque los ocultos tengan contenido', () => {
    expect(compose(conOcultos, 1).blocks.map(b => b.t)).toEqual(['ref', 'desc', 'lote', 'barcode']);
  });

  it('no pinta los campos ocultos en el SVG', () => {
    const svg = svgLabel(compose(conOcultos, 1), 1, true);
    expect(svg).not.toContain('NEWMOP');
    expect(svg).not.toContain('INCLUYE ASA');
    expect(svg).not.toContain('72 UDS');
    expect(svg).toContain('LOTE L1');
  });

  it('no genera ^GFA y escribe el lote en el ZPL', () => {
    const out = zpl(conOcultos);
    expect(out).not.toContain('^GFA');
    expect(out).toContain('LOTE L1');
  });

  it('aplica la alineación de la plantilla y el SVG la respeta', () => {
    const L = compose(estado(), 1);
    expect(L.blocks.find(b => b.t === 'desc')?.align).toBe('center');
    expect(L.blocks.find(b => b.t === 'ref')?.align).toBe('left');
    expect(svgLabel(L, 1, false)).toContain('text-anchor="middle"');
  });

  it('intercambia el ancho y el alto al girar en el estado', () => {
    const L = compose(estado({ancho: 148, alto: 100, orientacion: 'horizontal'}), 1);
    expect([L.W, L.H]).toEqual([148, 100]);
    const G = compose(estado({ancho: 100, alto: 148, orientacion: 'vertical'}), 1);
    expect([G.W, G.H]).toEqual([100, 148]);
  });
});
