import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'pos-root',
  imports: [RouterLink, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly router = inject(Router);

  protected buscar(evento: Event, clienteId: string) {
    evento.preventDefault();
    if (clienteId.trim()) void this.router.navigate(['/clientes', clienteId.trim()]);
  }
}
