import { normalizaArticulo } from './normaliza';

describe('normalizaArticulo', () => {
  it('exige referencia y descripción', () => {
    expect(normalizaArticulo({desc: 'SIN REF'})).toBeNull();
    expect(normalizaArticulo({ref: 'X'})).toBeNull();
  });

  it('deduce la simbología por la longitud del código', () => {
    expect(normalizaArticulo({ref: 'X', desc: 'D', code: '8412345678901'})?.sym).toBe('ean13');
    expect(normalizaArticulo({ref: 'X', desc: 'D', code: '13142762002053'})?.sym).toBe('itf14');
    expect(normalizaArticulo({ref: 'X', desc: 'D', code: 'ABC123'})?.sym).toBe('code128');
  });

  it('admite un artículo sin código de barras', () => {
    const a = normalizaArticulo({ref: '6-10-4+4SC', desc: 'Vidrio Silence'});
    expect(a).not.toBeNull();
    expect(a?.code).toBe('');
    expect(a?.sym).toBe('code128');
  });

  it('traduce los nombres de columna del ERP', () => {
    const a = normalizaArticulo({codigo_art: '500600', descrip_art: 'PLUMERO', ean: '8412345678901'});
    expect(a?.ref).toBe('500600');
    expect(a?.desc).toBe('PLUMERO');
    expect(a?.code).toBe('8412345678901');
  });
});
