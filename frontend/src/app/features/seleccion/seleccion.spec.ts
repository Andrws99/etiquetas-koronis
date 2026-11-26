import { vi } from 'vitest';
import { TestBed } from '@angular/core/testing';
import { Seleccion } from './seleccion';
import { EtiquetaStore } from '../../state/etiqueta.store';
import { AlbaranesService } from '../../state/albaranes.service';
import { ORIGEN } from '../../core/data/origen';

describe('Seleccion', () => {
  beforeEach(async () => {
    ORIGEN.set({modo: 'demo', base: '', token: ''});
    await TestBed.configureTestingModule({imports: [Seleccion]}).compileComponents();
  });

  it('entra directamente en el catálogo, sin pestañas ni albaranes', async () => {
    const fixture = TestBed.createComponent(Seleccion);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.tabs')).toBeFalsy();
    expect(el.querySelector('.tab')).toBeFalsy();
    expect(el.querySelector('app-article-search')).toBeTruthy();
  });

  it('oculta la tabla de albaranes aunque el estado traiga datos', async () => {
    const store = TestBed.inject(EtiquetaStore);
    store.patch({albaranes: [{
      numero: 310, albaran: '593616', proveedor: '206', fecha: '2026-11-07',
      recepcion: '2026-01-07', almacen: '1', total: 981.34, observaciones: ''
    }]});
    const fixture = TestBed.createComponent(Seleccion);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.alb-tabla')).toBeFalsy();
    expect(el.querySelector('#s-alb')).toBeFalsy();
    expect(el.querySelector('app-article-search')).toBeTruthy();
  });

  it('no pide albaranes al entrar ni siquiera en modo api', async () => {
    ORIGEN.set({modo: 'api', base: 'http://localhost:8200', token: ''});
    const buscar = vi.spyOn(TestBed.inject(AlbaranesService), 'buscar');
    const fixture = TestBed.createComponent(Seleccion);
    fixture.detectChanges();
    await fixture.whenStable();
    expect(buscar).not.toHaveBeenCalled();
  });

  it('mantiene el buscador de artículos y su lista de resultados', async () => {
    const store = TestBed.inject(EtiquetaStore);
    store.patch({q: 'PLUMERO', resultados: [{
      ref: '500598', desc: 'PLUMERO AVESTRUZ MAXI EXTENSIBLE',
      code: '8436025811529', sym: 'ean13'
    }]});
    const fixture = TestBed.createComponent(Seleccion);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('app-article-search input')).toBeTruthy();
    expect(el.querySelector('app-article-search')?.textContent).toContain('PLUMERO AVESTRUZ');
  });
});
