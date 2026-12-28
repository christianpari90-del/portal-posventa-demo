import type { components } from './esquema';

// Nombres cortos para los tipos generados desde contratos/bff.openapi.yaml (npm run contrato). Son solo tipos: no pesan
// nada en la aplicación, y si el contrato cambia, la pantalla que use un campo viejo deja de compilar.
type Esquemas = components['schemas'];

export type ResumenCliente = Esquemas['ResumenCliente'];
export type EstadoSeccion = Esquemas['EstadoSeccion'];
export type Visita = Esquemas['Visita'];
export type Problema = Esquemas['Problema'];
