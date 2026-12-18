import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export type Category = 'PIZZA' | 'SALADE' | 'PLAT';
export type Payment = 'CB' | 'SANS_CONTACT' | 'APPLE_PAY' | 'ESPECES';
export type ReportType = 'MACHINE_EN_PANNE' | 'PAIEMENT_REFUSE' | 'PRODUIT_INCORRECT' | 'AUTRE';

export interface Item { name: string; ingredients: string; price: number; stock: number | null }

export interface Machine {
  id: string; name: string; address: string; lat: number; lng: number;
  category: Category; open: boolean; stamps: number; payments: Payment[]; items: Item[];
  minPrice: number; distanceMeters: number; walkMinutes: number;
}

export interface Filters {
  categories: Category[]; payments: Payment[];
  maxPrice: number | null; maxDistance: number | null;
}

export interface Position { lat: number; lng: number }

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  search(filters: Filters, position: Position) {
    let params = new HttpParams().set('lat', position.lat).set('lng', position.lng);
    for (const c of filters.categories) params = params.append('category', c);
    for (const p of filters.payments) params = params.append('payment', p);
    if (filters.maxPrice !== null) params = params.set('maxPrice', filters.maxPrice);
    if (filters.maxDistance !== null) params = params.set('maxDistance', filters.maxDistance);
    return this.http.get<Machine[]>('/api/machines', { params });
  }

  report(machineId: string, type: ReportType) {
    return this.http.post(`/api/machines/${machineId}/reports`, { type });
  }
}
