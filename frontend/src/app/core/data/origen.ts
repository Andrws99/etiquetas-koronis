import { signal } from '@angular/core';

/* ============================================================================
   ORIGEN DE DATOS — único punto que hay que tocar para conectar el ERP
   ----------------------------------------------------------------------------
   Para conectar: ORIGEN.set({modo: "api", base: <URL del backend>, token: ""}).
   Nada más en toda la aplicación sabe de dónde salen los artículos.

    El backend (Spring Boot) tiene que responder a estas rutas:

      GET  {base}/articulos?q=<texto>&limit=8       -> lista de artículos
      GET  {base}/articulos/<referencia>            -> un artículo

    Las seis plantillas son fijas del frontend: no se piden al backend.
    Las rutas de albarán siguen existiendo en el código, pero la interfaz entra
    directamente en el catálogo de artículos.

    Es una señal para que la interfaz reaccione al cambiar de modo (demo/api).
   ============================================================================ */
export interface Origen {
  modo: 'demo' | 'api';   // "demo" = lista local · "api" = tu backend
  base: string;           // p.ej. "http://localhost:8200"  o  "/api"
  token: string;          // si la API pide Bearer, ponlo aquí
}

export const ORIGEN = signal<Origen>({
  modo: 'api',
  base: 'http://localhost:8200',
  token: ''
});
