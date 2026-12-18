import { NgTemplateOutlet } from '@angular/common';
import { Component, ElementRef, afterNextRender, computed, effect, inject, signal, viewChild } from '@angular/core';
import * as L from 'leaflet';
import { Api, Category, Filters, Item, Machine, Payment, Position, ReportType } from './api';

type Screen = 'login' | 'map' | 'loyalty' | 'detail' | 'report';

const DEMO_POSITION: Position = { lat: 47.3234, lng: 5.03245 }; // près de la place Darcy
const THEME_KEY = 'foodspot-theme';

/** Dernier choix enregistré, sinon le réglage du système. */
function initialDark(): boolean {
  try {
    const saved = localStorage.getItem(THEME_KEY);
    if (saved) return saved === 'dark';
  } catch {
    // Stockage indisponible.
  }
  return window.matchMedia?.('(prefers-color-scheme: dark)').matches ?? false;
}

const NO_FILTER: Filters = { categories: [], payments: [], maxPrice: null, maxDistance: null };

@Component({ selector: 'app-root', imports: [NgTemplateOutlet], templateUrl: './app.html', styleUrl: './app.css' })
export class App {
  private readonly api = inject(Api);
  private readonly mapElement = viewChild.required<ElementRef<HTMLElement>>('map');
  private map?: L.Map;
  private markers = L.layerGroup();

  readonly categories: { id: Category; label: string; icon: string }[] = [
    { id: 'SALADE', label: 'Salade', icon: '🥗' },
    { id: 'PIZZA', label: 'Pizzas', icon: '🍕' },
    { id: 'PLAT', label: 'Plats', icon: '🍲' },
  ];
  readonly payments: { id: Payment; label: string }[] = [
    { id: 'CB', label: 'CB' },
    { id: 'SANS_CONTACT', label: 'Sans contact' },
    { id: 'APPLE_PAY', label: 'Apple Pay' },
    { id: 'ESPECES', label: 'Espèces' },
  ];
  readonly reportTypes: { id: ReportType; label: string }[] = [
    { id: 'MACHINE_EN_PANNE', label: 'Machine en panne' },
    { id: 'PAIEMENT_REFUSE', label: 'Paiement refusé' },
    { id: 'PRODUIT_INCORRECT', label: 'Produit incorrect' },
    { id: 'AUTRE', label: 'Autre problème' },
  ];

  readonly dark = signal(initialDark());
  readonly screen = signal<Screen>('login');
  readonly machines = signal<Machine[]>([]);
  /** Toutes les machines, sans filtre : une carte fidélité par distributeur. */
  readonly cards = signal<Machine[]>([]);
  /** Une carte compte 8 tampons : le 9e repas est offert. */
  readonly slots = [1, 2, 3, 4, 5, 6, 7, 8];
  /** Onglet d'où la fiche a été ouverte, pour y revenir. */
  readonly tab = signal<'map' | 'loyalty'>('map');
  readonly selected = signal<Machine | null>(null);
  readonly filters = signal<Filters>(NO_FILTER);
  readonly position = signal<Position>(DEMO_POSITION);
  readonly showFilters = signal(false);
  readonly locationDenied = signal(false);
  readonly priceError = signal('');
  readonly loadError = signal('');
  readonly reportType = signal<ReportType>('MACHINE_EN_PANNE');
  readonly reportSent = signal(false);
  readonly reportError = signal('');

  readonly activeCount = computed(() => {
    const f = this.filters();
    return f.categories.length + f.payments.length + (f.maxPrice !== null ? 1 : 0) + (f.maxDistance !== null ? 1 : 0);
  });

  constructor() {
    effect(() => document.documentElement.classList.toggle('dark', this.dark()));

    afterNextRender(() => {
      this.map = L.map(this.mapElement().nativeElement, { zoomControl: false })
        .setView([DEMO_POSITION.lat, DEMO_POSITION.lng], 14);
      L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap', maxZoom: 19,
      }).addTo(this.map);
      this.markers.addTo(this.map);
      this.load();
    });
  }

  toggleTheme() {
    this.dark.update((dark) => !dark);
    try {
      localStorage.setItem(THEME_KEY, this.dark() ? 'dark' : 'light');
    } catch {
      // Stockage indisponible : le choix vaut pour cette visite seulement.
    }
  }

  enter() {
    this.show('map');
  }

  show(screen: Screen) {
    this.screen.set(screen);
    if (screen === 'map' || screen === 'loyalty') this.tab.set(screen);
    if (screen === 'loyalty') this.loadCards();
    // La carte doit recalculer sa taille quand elle redevient visible.
    if (screen === 'map') setTimeout(() => this.frame());
  }

  open(machine: Machine) {
    this.selected.set(machine);
    this.show('detail');
  }

  startReport() {
    this.reportType.set('MACHINE_EN_PANNE');
    this.reportSent.set(false);
    this.reportError.set('');
    this.show('report');
  }

  sendReport() {
    this.api.report(this.selected()!.id, this.reportType()).subscribe({
      next: () => this.reportSent.set(true),
      error: () => this.reportError.set("Le signalement n'a pas pu être envoyé. Réessaie."),
    });
  }

  toggleCategory(id: Category) {
    this.update({ categories: toggle(this.filters().categories, id) });
  }

  togglePayment(id: Payment) {
    this.update({ payments: toggle(this.filters().payments, id) });
  }

  setMaxPrice(raw: string) {
    const text = raw.trim().replace(',', '.');
    const value = Number(text);
    if (text !== '' && (!Number.isInteger(value) || value < 0)) {
      this.priceError.set('Saisis un nombre entier positif.');
      return;
    }
    this.priceError.set('');
    this.update({ maxPrice: text === '' ? null : value });
  }

  setMaxDistance(raw: string) {
    this.update({ maxDistance: raw === '' ? null : Number(raw) });
  }

  reset() {
    this.priceError.set('');
    this.filters.set(NO_FILTER);
    this.load();
  }

  locate() {
    if (!navigator.geolocation) return this.refuseLocation();
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        this.locationDenied.set(false);
        this.position.set({ lat: coords.latitude, lng: coords.longitude });
        this.load();
      },
      () => this.refuseLocation(),
    );
  }

  private loadCards() {
    this.api.search(NO_FILTER, this.position()).subscribe({
      next: (machines) => {
        this.loadError.set('');
        // Ordre des maquettes.
        this.cards.set([...machines].sort((a, b) => order(a) - order(b)));
      },
      error: () => this.loadError.set("Impossible de joindre le serveur. Vérifie que l'API Java tourne."),
    });
  }

  private refuseLocation() {
    this.locationDenied.set(true);
    this.update({ maxDistance: null });
  }

  directionsUrl(m: Machine) {
    return `https://www.google.com/maps/dir/?api=1&destination=${m.lat},${m.lng}&travelmode=walking`;
  }

  icon(category: Category) {
    return this.categories.find((c) => c.id === category)!.icon;
  }

  paymentLabel(id: Payment) {
    return this.payments.find((p) => p.id === id)!.label;
  }

  distance(m: Machine) {
    return m.distanceMeters <= 1200
      ? `${m.walkMinutes} min à pied`
      : `env. ${(m.distanceMeters / 1000).toFixed(1).replace('.', ',')} km`;
  }

  stock(item: Item) {
    if (item.stock === null) return 'Disponible';
    return item.stock === 0 ? 'Épuisé' : `Plus que ${item.stock}`;
  }

  private update(change: Partial<Filters>) {
    this.filters.update((f) => ({ ...f, ...change }));
    this.load();
  }

  private load() {
    this.api.search(this.filters(), this.position()).subscribe({
      next: (machines) => {
        this.loadError.set('');
        this.machines.set(machines);
        this.drawMarkers(machines);
      },
      error: () => this.loadError.set("Impossible de joindre le serveur. Vérifie que l'API Java tourne."),
    });
  }

  private drawMarkers(machines: Machine[]) {
    this.markers.clearLayers();
    const here = this.position();
    L.circleMarker([here.lat, here.lng], { radius: 8, color: '#fff', weight: 3, fillColor: '#1a73e8', fillOpacity: 1 })
      .addTo(this.markers);
    for (const m of machines) {
      const icon = L.divIcon({ className: 'pin', html: `<span>${this.icon(m.category)} ${m.minPrice} €</span>`, iconSize: [66, 30] });
      L.marker([m.lat, m.lng], { icon, title: m.name }).on('click', () => this.open(m)).addTo(this.markers);
    }
    this.frame();
  }

  /** Cadre la carte sur la position et les machines affichées, sous les filtres. */
  private frame() {
    // Tant que la carte est masquée, sa taille est nulle : le cadrage serait faux.
    if (this.screen() !== 'map' || !this.map) return;
    const here = this.position();
    const points: L.LatLngTuple[] = [[here.lat, here.lng], ...this.machines().map((m): L.LatLngTuple => [m.lat, m.lng])];
    this.map.invalidateSize();
    this.map.fitBounds(L.latLngBounds(points), { paddingTopLeft: [40, 115], paddingBottomRight: [40, 30], maxZoom: 15, animate: false });
  }
}

const CARD_ORDER = ['gare', 'republique', 'wilson', 'port-du-canal', 'clemenceau', 'universite', 'toison-dor'];

function order(m: Machine) {
  return CARD_ORDER.indexOf(m.id);
}

function toggle<T>(list: T[], value: T): T[] {
  return list.includes(value) ? list.filter((v) => v !== value) : [...list, value];
}
