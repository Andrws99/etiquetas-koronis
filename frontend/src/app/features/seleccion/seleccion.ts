import { Component, computed, inject, signal } from '@angular/core';
import { EtiquetaStore } from '../../state/etiqueta.store';
import { AlbaranesService } from '../../state/albaranes.service';
import { ArticleSearch } from '../pasos/step-datos/article-search/article-search';

type Pestana = 'albaran' | 'articulos' | 'catalogo';

@Component({
  selector: 'app-seleccion',
  imports: [ArticleSearch],
  templateUrl: './seleccion.html',
  styleUrls: ['./seleccion.css']
})
export class Seleccion {
  protected readonly store = inject(EtiquetaStore);
  protected readonly alb = inject(AlbaranesService);
  protected readonly pestana = signal<Pestana>('catalogo');
  protected readonly pagina = signal(1);
  protected readonly porPagina = signal(10);

  protected readonly paginas = computed(() =>
    Math.max(1, Math.ceil(this.store.state().albaranes.length / this.porPagina())));
  /** página visible: recortada al rango válido aunque la lista se encoja */
  protected readonly paginaActiva = computed(() => Math.min(this.pagina(), this.paginas()));
  protected readonly albaranesPagina = computed(() => {
    const ini = (this.paginaActiva() - 1) * this.porPagina();
    return this.store.state().albaranes.slice(ini, ini + this.porPagina());
  });
  protected readonly rangoTexto = computed(() => {
    const total = this.store.state().albaranes.length;
    if (total === 0) return '';
    const ini = (this.paginaActiva() - 1) * this.porPagina() + 1;
    const hasta = Math.min(total, this.paginaActiva() * this.porPagina());
    return `${ini}–${hasta} de ${total}`;
  });

  protected setPestana(p: Pestana): void {
    this.pestana.set(p);
  }

  protected onQAlbaran(e: Event): void {
    this.pagina.set(1);
    this.alb.buscar((e.target as HTMLInputElement).value);
  }

  protected irPagina(p: number): void {
    this.pagina.set(Math.min(Math.max(1, p), this.paginas()));
  }

  protected onPorPagina(e: Event): void {
    this.porPagina.set(Number((e.target as HTMLSelectElement).value));
    this.pagina.set(1);
  }

  protected verLineas(numero: number): void {
    this.alb.verLineas(numero);
  }

  protected volverLista(): void {
    this.alb.cerrarLineas();
  }

  protected elegirLinea(i: number): void {
    this.store.elegirLinea(this.store.state().lineas[i]);
  }

  protected fecha(iso: string | null): string {
    if(!iso) return '—';
    const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(iso);
    return m ? `${m[3]}/${m[2]}/${m[1]}` : iso;
  }

  protected total(n: number | null): string {
    if(n == null) return '';
    return new Intl.NumberFormat('es-ES', {minimumFractionDigits: 2, maximumFractionDigits: 2}).format(n) + ' €';
  }
}
