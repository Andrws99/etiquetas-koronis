import { Component, computed, inject } from '@angular/core';
import type { Plantilla } from '../../../core/types';
import { PLANTILLAS, plantillaDe } from '../../../core/data/plantillas';
import { EtiquetaStore } from '../../../state/etiqueta.store';

const MAX_D = 150, BOX = 56;

@Component({
  selector: 'app-step-tamano',
  templateUrl: './step-tamano.html',
  styleUrls: ['./step-tamano.css']
})
export class StepTamano {
  protected readonly store = inject(EtiquetaStore);
  protected readonly plantillas = PLANTILLAS;
  protected readonly actual = computed(() => plantillaDe(this.store.state().plantillaId));

  protected forma(p: Plantilla): {w: number; h: number} {
    return {w: Math.max(6, p.ancho/MAX_D*BOX), h: Math.max(6, p.alto/MAX_D*BOX)};
  }

  protected elegirPlantilla(p: Plantilla): void {
    this.store.elegirPlantilla(p);
  }
}
