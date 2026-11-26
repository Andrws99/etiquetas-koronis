import {
  ALINEACION_PLANTILLA,
  ORDEN_PLANTILLA,
  PLANTILLAS,
  VISIBLES_PLANTILLA,
  plantillaDe
} from './plantillas';

describe('PLANTILLAS', () => {
  it('define exactamente seis plantillas', () => {
    expect(PLANTILLAS.length).toBe(6);
    expect(PLANTILLAS.map(p => p.id)).toEqual([
      '30x30', '33x30', '30x20', '40x30', '80x60', '100x148'
    ]);
  });

  it('usa las medidas exactas en ancho × alto y arranca en horizontal', () => {
    expect(PLANTILLAS.map(p => [p.ancho, p.alto])).toEqual([
      [30, 30], [33, 30], [30, 20], [40, 30], [80, 60], [148, 100]
    ]);
    expect(PLANTILLAS.every(p => p.orientacion === 'horizontal')).toBe(true);
  });

  it('guarda 100x148 como 148 × 100 horizontal', () => {
    const p = plantillaDe('100x148');
    expect(p.nombre).toBe('100 × 148');
    expect(p.ancho).toBe(148);
    expect(p.alto).toBe(100);
  });

  it('comparte el orden, los visibles y la alineación entre todas', () => {
    for(const p of PLANTILLAS){
      expect(p.orden).toEqual(ORDEN_PLANTILLA);
      expect(p.visibles).toEqual(VISIBLES_PLANTILLA);
      expect(p.alineacion).toEqual(ALINEACION_PLANTILLA);
    }
    expect(VISIBLES_PLANTILLA).toEqual({
      logo: false, marca: false, ref: true, desc: true,
      meta: false, extra: false, lote: true, barcode: true
    });
    expect(ALINEACION_PLANTILLA).toEqual({desc: 'center', extra: 'center'});
  });

  it('devuelve la primera plantilla si el id no existe', () => {
    expect(plantillaDe('-no-existe')).toBe(PLANTILLAS[0]);
  });
});
