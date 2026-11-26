import { Injectable, inject } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { debounceTime, switchMap } from 'rxjs';
import { ERP } from '../core/data/erp';
import type { AlbaranResumen } from '../core/types';
import { EtiquetaStore } from './etiqueta.store';

type Respuesta = {q: string; albaranes: AlbaranResumen[]};

/**
 * Selección por albarán de compra: 220 ms de espera al buscar y cancelación de
 * la petición en vuelo (mismo patrón que CatalogoService).
 */
@Injectable({providedIn: 'root'})
export class AlbaranesService {
  private readonly store = inject(EtiquetaStore);
  private readonly queries = new Subject<string>();
  private acLista: AbortController | null = null;
  private acLineas: AbortController | null = null;

  constructor() {
    this.queries.pipe(
      debounceTime(220),
      switchMap(q => new Observable<Respuesta>(sub => {
        const ac = new AbortController();
        this.acLista = ac;
        ERP.albaranes(q, ac.signal).then(albaranes => {
          if(sub.closed) return;
          sub.next({q, albaranes});
          sub.complete();
        }).catch((err: Error) => {
          if(!sub.closed && err.name !== 'AbortError') sub.error(err);
        });
        return () => {
          if(this.acLista === ac) this.acLista = null;
          ac.abort();
        };
      }))
    ).subscribe({
      next: res => this.store.patch({albaranBuscando: false, albaranes: res.albaranes, errorAlbaran: null}),
      error: (err: Error) => this.store.patch({
        albaranBuscando: false,
        errorAlbaran: err.message || 'No se pudieron consultar los albaranes.'
      })
    });
  }

  /** La lista de albaranes más recientes llega con la búsqueda vacía. */
  buscar(entrada: string): void {
    this.acLista?.abort();
    this.acLista = null;
    this.store.patch({qAlbaran: entrada, albaranBuscando: true, errorAlbaran: null});
    this.queries.next(entrada.trim());
  }

  verLineas(numero: number): void {
    this.acLineas?.abort();
    this.cerrarLineas(false);
    this.store.patch({albaranSel: this.store.state().albaranes.find(a => a.numero === numero) ?? null, lineasCargando: true});
    const ac = new AbortController();
    this.acLineas = ac;
    ERP.lineas(numero, ac.signal).then(lineas => {
      if(ac.signal.aborted) return;
      this.store.patch({lineasCargando: false, lineas: lineas, errorAlbaran: null});
    }).catch((err: Error) => {
      if(ac.signal.aborted || err.name === 'AbortError') return;
      this.store.patch({lineasCargando: false, errorAlbaran: err.message || 'No se pudieron consultar las líneas.'});
    });
  }

  /** Cierra la vista de líneas y vuelve a la lista. */
  cerrarLineas(limpiarError = true): void {
    this.acLineas?.abort();
    this.acLineas = null;
    this.store.patch({
      albaranSel: null,
      lineas: [],
      lineasCargando: false,
      ...(limpiarError ? {errorAlbaran: null} : {})
    });
  }
}
