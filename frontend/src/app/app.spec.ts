import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { EtiquetaStore } from './state/etiqueta.store';
import { ORIGEN } from './core/data/origen';

describe('App', () => {
  beforeEach(async () => {
    ORIGEN.set({modo: 'api', base: 'http://localhost:8200', token: ''});
    await TestBed.configureTestingModule({imports: [App]}).compileComponents();
    TestBed.inject(EtiquetaStore).patch({fase: 'diseno'});   // los tests de abajo prueban el diseñador
  });

  it('crea la aplicación', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('renderiza la cabecera y el indicador de origen', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('h1')?.textContent).toContain('Generador de Etiquetas');
    expect(el.querySelector('.demo-flag')?.textContent).toContain('ERP');
  });

  it('muestra los cuatro pasos en el stepper y arranca en el primero', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelectorAll('.stepper button').length).toBe(4);
    expect(el.querySelectorAll('.stepper button')[1]?.textContent).toContain('Elegir plantilla');
    expect(el.querySelector('.stepper button')?.textContent).toContain('1');
    expect(el.querySelector('main app-step-datos')).toBeTruthy();
    expect(el.querySelector('app-preview')).toBeTruthy();
    expect(el.querySelector('app-conexion')).toBeTruthy();
  });

  it('cambia de paso cuando cambia el estado', async () => {
    const store = TestBed.inject(EtiquetaStore);
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    expect(store.irAPaso(3)).toBe(true);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('main app-step-imprimir')).toBeTruthy();
    expect(el.querySelector('main app-step-datos')).toBeFalsy();
    expect(el.querySelectorAll('.stepper button')[3]?.getAttribute('aria-current')).toBe('true');
  });

  it('bloquea el paso 2 mientras la etiqueta no sea válida', async () => {
    const store = TestBed.inject(EtiquetaStore);
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    store.setCampo('desc', '');
    fixture.detectChanges();
    expect(store.step1Valid()).toBe(false);
    expect(store.irAPaso(1)).toBe(false);
  });

  it('pinta la etiqueta en la vista previa', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.labelBox svg')).toBeTruthy();
    expect(el.querySelectorAll('.hit').length).toBeGreaterThan(0);
    expect(el.querySelector('.stage-meta')?.textContent).toContain('30');
  });

  it('arranca en el selector y no muestra el diseñador en modo api', async () => {
    ORIGEN.set({modo: 'demo', base: '', token: ''});   // evita la petición de albaranes en el constructor
    const store = TestBed.inject(EtiquetaStore);
    store.patch({fase: 'selector'});
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('app-seleccion')).toBeTruthy();
    expect(el.querySelector('app-stepper')).toBeFalsy();
    expect(el.querySelector('app-preview')).toBeFalsy();
  });

  it('al elegir un artículo pasa al diseñador', async () => {
    const store = TestBed.inject(EtiquetaStore);
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    store.elegirArticulo({ref: 'X1', desc: 'ARTÍCULO DE PRUEBA', code: '8412345678901', sym: 'ean13'});
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(store.state().fase).toBe('diseno');
    expect(el.querySelector('app-step-datos')).toBeTruthy();
    expect(el.querySelector('app-seleccion')).toBeFalsy();
    expect(el.querySelector('#f-lote')).toBeTruthy();
    expect(el.querySelector('#f-extra')).toBeFalsy();
    expect(el.querySelector('app-logo-upload')).toBeFalsy();
  });

  it('sin código de barras usa la referencia del artículo en Code 39', async () => {
    const store = TestBed.inject(EtiquetaStore);
    store.elegirArticulo({ref: '6-10-4+4SC', desc: 'Vidrio Silence', code: '', sym: 'code128'});
    const st = store.state();
    expect(st.code).toBe('6-10-4+4SC');
    expect(st.sym).toBe('code39');
    expect(store.step1Valid()).toBe(true);
  });

  it('vuelve al selector desde el diseñador', async () => {
    const store = TestBed.inject(EtiquetaStore);
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    store.volverSelector();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('app-seleccion')).toBeTruthy();
    expect(store.state().articulo).toBeNull();
  });
});
