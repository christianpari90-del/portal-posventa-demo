import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/** Solo se usa al abrir este módulo por su cuenta (localhost:4201), para desarrollarlo sin el shell. */
@Component({
  selector: 'vis-root',
  imports: [RouterOutlet],
  template: '<router-outlet />',
  styles: ':host { display: block; max-width: 60rem; margin: 2rem auto; padding: 0 1rem; }',
})
export class App {}
