import { Component, computed, inject } from '@angular/core';
import { ORIGEN } from '../../core/data/origen';
import { CatalogoService } from '../../state/catalogo.service';
import { EtiquetaStore } from '../../state/etiqueta.store';

type ClaveOrigen = 'modo' | 'base' | 'token';

@Component({
  selector: 'app-conexion',
  templateUrl: './conexion.html',
  styleUrls: ['./conexion.css'],
  standalone: true
})
export class Conexion {
  protected readonly origen = ORIGEN;
  private readonly store = inject(EtiquetaStore);
  private readonly catalogo = inject(CatalogoService);

  protected readonly estado = computed(() => {
    const o = ORIGEN();
    const on = o.modo === 'api' && !!o.base;
    return {
      on,
      txt: o.modo === 'demo' ? 'lista local' : on ? 'api configurada' : 'falta la url'
    };
  });

  protected set(clave: ClaveOrigen, e: Event): void {
    const valor = (e.target as HTMLInputElement | HTMLSelectElement).value.trim();
    if(clave === 'modo') ORIGEN.update(o => ({...o, modo: valor as 'demo' | 'api'}));
    else if(clave === 'base') ORIGEN.update(o => ({...o, base: valor}));
    else ORIGEN.update(o => ({...o, token: valor}));

    // el modo decide la pantalla: api arranca en el selector (si no hay artículo)
    if(clave === 'modo'){
      if(valor === 'demo') this.store.patch({fase: 'diseno'});
      else if(!this.store.state().articulo) this.store.patch({fase: 'selector'});
    }

    const q = this.store.state().q.trim();
    if(q.length >= 2) this.catalogo.buscar(q);
  }
}
