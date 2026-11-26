export type Simbologia = 'ean13' | 'itf14' | 'code128' | 'code39';

export type CampoOrden = 'logo' | 'marca' | 'ref' | 'desc' | 'meta' | 'extra' | 'lote' | 'barcode';

export type AlineacionCampo = 'left' | 'center';

export type NivelIssue = 'warn' | 'bad';

export interface Issue {
  k: string;
  lvl: NivelIssue;
  msg: string;
}

export interface Logo {
  src: string;
  img: HTMLImageElement;
  mode: 'line' | 'photo';
}

export interface Articulo {
  ref: string;
  desc: string;
  code: string;
  sym: Simbologia;
  marca?: string;
  uds?: string;
  lote?: string;
  extra?: string;
}

/** Cabecera de un albarán de compra, tal y como la sirve el backend. */
export interface AlbaranResumen {
  numero: number;
  albaran: string;
  proveedor: string;
  fecha: string | null;
  recepcion: string | null;
  almacen: string;
  total: number | null;
  observaciones: string;
}

/** Línea de albarán: trae casi los mismos campos que necesita una etiqueta. */
export interface LineaAlbaran {
  linea: number;
  articulo: string;
  ref: string;
  desc: string;
  code: string;
  uds: string;
  lote: string;
  extra: string;
  cantidad: number | null;
  almacen: string;
  color: string;
}

export interface Tamanyo {
  id: string;
  w: number;
  h: number;
}

export interface Plantilla {
  id: string;
  nombre: string;
  ancho: number;
  alto: number;
  orientacion: 'horizontal' | 'vertical';
  orden: CampoOrden[];
  visibles: Record<CampoOrden, boolean>;
  alineacion: Partial<Record<CampoOrden, AlineacionCampo>>;
}

/** Pantalla de selección de artículo o el diseñador de la etiqueta. */
export type Fase = 'selector' | 'diseno';

/** Todo lo que la aplicación sabe de una etiqueta en curso. */
export interface Estado {
  fase: Fase;
  step: number;
  plantillaId: string;
  ancho: number;
  alto: number;
  orientacion: 'horizontal' | 'vertical';
  marca: string;
  ref: string;
  desc: string;
  uds: string;
  lote: string;
  extra: string;
  code: string;
  sym: Simbologia;
  copies: number;
  fitScale: number;
  route: 'pdf' | 'zpl' | null;
  q: string;
  resultados: Articulo[];
  buscando: boolean;
  errorBusqueda: string | null;
  articulo: Articulo | null;
  locked: boolean;
  order: CampoOrden[];
  ordenOriginal: CampoOrden[];
  visibles: Record<CampoOrden, boolean>;
  logo: Logo | null;
  dither: boolean;
  /** Selección desde albarán (solo tiene contenido en modo api). */
  qAlbaran: string;
  albaranes: AlbaranResumen[];
  albaranSel: AlbaranResumen | null;
  lineas: LineaAlbaran[];
  albaranBuscando: boolean;
  lineasCargando: boolean;
  errorAlbaran: string | null;
}
