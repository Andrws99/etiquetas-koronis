import { TestBed } from '@angular/core/testing';
import { ORIGEN } from '../core/data/origen';
import { PLANTILLAS, plantillaDe } from '../core/data/plantillas';
import { EtiquetaStore } from './etiqueta.store';

describe('EtiquetaStore', () => {
  beforeEach(() => {
    ORIGEN.set({modo: 'demo', base: '', token: ''});
    TestBed.configureTestingModule({});
  });

  it('arranca con la plantilla 30x30 y los campos ocultos', () => {
    const store = TestBed.inject(EtiquetaStore);
    const st = store.state();
    expect(st.plantillaId).toBe('30x30');
    expect([st.ancho, st.alto, st.orientacion]).toEqual([30, 30, 'horizontal']);
    expect(st.lote).toBe('');
    expect(st.visibles.logo).toBe(false);
    expect(st.visibles.lote).toBe(true);
  });

  it('elegirPlantilla copia medida, orden y visibles', () => {
    const store = TestBed.inject(EtiquetaStore);
    store.patch({order: ['barcode', 'ref'], fitScale: 0.6});
    store.elegirPlantilla(plantillaDe('80x60'));
    const st = store.state();
    expect(st.plantillaId).toBe('80x60');
    expect([st.ancho, st.alto]).toEqual([80, 60]);
    expect(st.order).toEqual(PLANTILLAS[4].orden);
    expect(st.ordenOriginal).toEqual(PLANTILLAS[4].orden);
    expect(st.visibles).toEqual(PLANTILLAS[4].visibles);
    expect(st.fitScale).toBe(1);
  });

  it('girar intercambia ancho y alto sin tocar la definición de la plantilla', () => {
    const store = TestBed.inject(EtiquetaStore);
    store.elegirPlantilla(plantillaDe('100x148'));
    expect([store.state().ancho, store.state().alto]).toEqual([148, 100]);
    store.girar();
    expect([store.state().ancho, store.state().alto]).toEqual([100, 148]);
    expect(store.state().orientacion).toBe('vertical');
    expect([plantillaDe('100x148').ancho, plantillaDe('100x148').alto]).toEqual([148, 100]);
    store.girar();
    expect(store.state().orientacion).toBe('horizontal');
  });

  it('resetOrder vuelve al orden de la plantilla elegida', () => {
    const store = TestBed.inject(EtiquetaStore);
    const original = store.state().ordenOriginal.slice();
    expect(store.moverBloque(0, 2)).toBe(true);
    expect(store.state().order).not.toEqual(original);
    store.resetOrder();
    expect(store.state().order).toEqual(original);
  });

  it('elegirArticulo no deduce el lote del ERP', () => {
    const store = TestBed.inject(EtiquetaStore);
    store.setCampo('lote', 'DEL-ERP');
    store.elegirArticulo({
      ref: '500598', desc: 'ARTÍCULO', code: '8436025811529', sym: 'ean13', lote: 'DEL-ERP'
    });
    expect(store.state().lote).toBe('');
    expect(store.state().ref).toBe('500598');
  });

  it('setCampo acepta lote y sanea uds', () => {
    const store = TestBed.inject(EtiquetaStore);
    store.setCampo('lote', '1123B9110526');
    store.setCampo('uds', '72 cajas');
    expect(store.state().lote).toBe('1123B9110526');
    expect(store.state().uds).toBe('72');
  });
});
