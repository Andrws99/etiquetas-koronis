import type { Articulo } from '../types';

/* Lista de relleno para poder probar sin backend.
   Al conectar el ERP se pone ORIGEN en modo "api" y esta constante se borra. */
export const SEED_DEMO: Articulo[] = [
  {ref:'500598', desc:'PLUMERO AVESTRUZ MAXI EXTENSIBLE',  code:'8436025811529',  sym:'ean13'},
  {ref:'200205', desc:'PLUMERO AVESTRUZ MANGO LARGO',      code:'13142762002053', sym:'itf14'},
  {ref:'310420', desc:'NEVERA 21,8 LITROS',                code:'8410621527572',  sym:'ean13', extra:'(INCLUYE ASA DE CUERDA)'},
  {ref:'441880', desc:'SALVAMANTEL ENEA MPRO 30 CM',       code:'18414892818282', sym:'itf14'}
];
