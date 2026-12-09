import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { forkJoin, of, timer } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { errorText } from '../core/errors';
import { Amenity, BookingView, Resource } from '../core/models';

/** Marker positions on the site plan, in percent of the plan box. Workspaces fill them in order. */
const SLOTS = [
  { x: 22, y: 30 }, { x: 40, y: 20 }, { x: 60, y: 22 }, { x: 78, y: 32 },
  { x: 84, y: 54 }, { x: 72, y: 74 }, { x: 52, y: 82 }, { x: 30, y: 74 },
  { x: 16, y: 54 }, { x: 36, y: 52 }, { x: 64, y: 52 }, { x: 50, y: 64 },
];

const HOURS = Array.from({ length: 13 }, (_, i) => i + 8); // 08:00 to 20:00

function pad(n: number): string {
  return String(n).padStart(2, '0');
}

function todayString(): string {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

@Component({
  selector: 'app-catalogue',
  imports: [FormsModule, RouterLink, DatePipe],
  template: `
    <section class="hero">
      <div class="hero-text">
        <span class="kicker">Coworking</span>
        <h1>JUNGLE</h1>
        <p>Work in the canopy.</p>
      </div>
      <span class="mark hero-mark">AJ</span>
    </section>

    @if (message()) {
      <p class="banner" [class.error]="isError()">{{ message() }}</p>
    }

    <div class="filters">
      <button class="pill" [class.on]="typeFilter() === 'ALL'" (click)="typeFilter.set('ALL')">All</button>
      @for (t of types(); track t) {
        <button class="pill" [class.on]="typeFilter() === t" (click)="typeFilter.set(t)">{{ label(t) }}</button>
      }
    </div>

    <div class="stage">
      <section class="card">
        <div class="card-head">
          <div>
            <h2>Pick your spot</h2>
            <p class="muted">Tap a marker on the site plan</p>
          </div>
        </div>

        <div class="plan-map">
          <div class="plan-hall"></div>
          <div class="plan-pool"></div>
          @for (p of plan(); track p.r.id) {
            <button class="marker"
                    [class.free]="stateOf(p.r) === 'free'"
                    [class.taken]="stateOf(p.r) === 'taken'"
                    [class.selected]="stateOf(p.r) === 'selected'"
                    [style.left.%]="p.x"
                    [style.top.%]="p.y"
                    [title]="p.r.name"
                    (click)="select(p.r)">{{ p.n }}</button>
          } @empty {
            <p class="muted plan-empty">No spots to show.</p>
          }
        </div>

        <ul class="legend">
          <li><span class="dot free"></span>Available</li>
          <li><span class="dot selected"></span>Selected</li>
          <li><span class="dot taken"></span>Taken</li>
        </ul>
        <p class="count"><strong>{{ freeCount() }}</strong> of {{ resources().length }} available for this time</p>
      </section>

      <aside class="card zone">
        @if (selected(); as r) {
          <span class="muted">Work zone</span>
          <h2 class="zone-name">{{ r.name }}</h2>
          <p class="muted">{{ label(r.type) }} &middot; {{ r.location }}</p>
          <ul class="checks">
            <li>Capacity {{ r.capacity }} seats</li>
            <li>{{ freeSeatsOf(r) }} seat(s) free for this time</li>
            <li>{{ (r.pricePerHour ?? 0).toFixed(3) }} TND per hour</li>
          </ul>

          <h3>Included here</h3>
          @for (a of zoneAmenities(); track a.id) {
            <p class="muted">{{ a.name }}</p>
          } @empty {
            <p class="muted">No amenities listed.</p>
          }
          <h3>Booked on this day</h3>
          @if (slotsToday().length === 0) {
            <p class="muted">Nothing booked on this day.</p>
          } @else {
            <ul class="slots">
              @for (s of slotsToday(); track s.id) {
                <li [class.mine]="s.mine">
                  <span>{{ s.startTime | date:'HH:mm' }} - {{ s.endTime | date:'HH:mm' }}</span>
                  <span class="muted">{{ s.mine ? 'You' : (s.bookedBy ?? 'Booked') }}</span>
                </li>
              }
            </ul>
          }
        } @else {
          <h2>Work zone</h2>
          <p class="muted">Select a marker on the plan to see its details here.</p>
        }
      </aside>
    </div>

    <section class="card book-card" id="booking">
      <div>
        <h2>Book a spot</h2>
        <div class="form-row">
          <label>Date
            <input type="date" [(ngModel)]="date" (change)="windowChanged()" />
          </label>
          <label>From
            <select [(ngModel)]="fromH" (change)="windowChanged()">
              @for (h of hours; track h) {
                <option [ngValue]="h">{{ pad(h) }}:00</option>
              }
            </select>
          </label>
          <label>To
            <select [(ngModel)]="toH" (change)="windowChanged()">
              @for (h of hours; track h) {
                <option [ngValue]="h">{{ pad(h) }}:00</option>
              }
            </select>
          </label>
          <label>Seats
            <input type="number" min="1" [(ngModel)]="seats" />
          </label>
        </div>
        <div class="addons">
          <span class="muted">Add-ons (optional, priced in TND)</span>
          @for (a of amenities(); track a.id) {
            <label class="chk">
              <input type="checkbox" [checked]="chosen().includes(a.id)" (change)="toggleAmenity(a.id)" />
              {{ a.name }} &middot; {{ a.price.toFixed(3) }} TND
            </label>
          }
        </div>
        <label>Purpose
          <input [(ngModel)]="purpose" placeholder="e.g. Design sprint" />
        </label>
      </div>

      <aside class="summary">
        <h3>Your booking</h3>
        <div class="line"><span>Spot</span><strong>{{ selected()?.name ?? 'None selected' }}</strong></div>
        <div class="line"><span>Date</span><strong>{{ date }}</strong></div>
        <div class="line"><span>Duration</span><strong>{{ duration() }} h</strong></div>
        <div class="line"><span>Seats</span><strong>{{ seats }}</strong></div>
        <div class="line total"><span>Total</span><strong>{{ total().toFixed(3) }} TND</strong></div>
        @if (auth.isLoggedIn()) {
          <button class="primary wide" [disabled]="busy() || !selected()" (click)="book()">
            {{ busy() ? 'Booking...' : 'Book now' }}
          </button>
        } @else {
          <a class="primary wide link-btn" routerLink="/login">Log in to book</a>
        }
      </aside>
    </section>
  `,
})
export class CatalogueComponent {
  private api = inject(ApiService);
  readonly auth = inject(AuthService);
  readonly hours = HOURS;

  resources = signal<Resource[]>([]);
  seatsFree = signal<Record<number, number>>({});
  selected = signal<Resource | null>(null);
  slotsToday = signal<BookingView[]>([]);
  amenities = signal<Amenity[]>([]);
  zoneAmenities = signal<Amenity[]>([]);
  chosen = signal<number[]>([]);
  typeFilter = signal('ALL');
  message = signal('');
  isError = signal(false);
  busy = signal(false);

  date = todayString();
  fromH = 9;
  toH = 11;
  seats = 1;
  purpose = '';

  types = computed(() => [...new Set(this.resources().map(r => r.type))].sort());

  plan = computed(() =>
    this.resources()
      .filter(r => this.typeFilter() === 'ALL' || r.type === this.typeFilter())
      .slice(0, SLOTS.length)
      .map((r, i) => ({ r, n: i + 1, x: SLOTS[i].x, y: SLOTS[i].y })),
  );

  freeCount = computed(() => this.resources().filter(r => this.stateOf(r) === 'free').length);

  constructor() {
    this.api.amenities().subscribe({ next: a => this.amenities.set(a), error: () => this.amenities.set([]) });
    timer(0, 5000)
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.load());
  }

  toggleAmenity(id: number): void {
    const current = this.chosen();
    this.chosen.set(current.includes(id) ? current.filter(x => x !== id) : [...current, id]);
  }

  pad(n: number): string {
    return pad(n);
  }

  label(type: string): string {
    const text = type.split('_').join(' ').toLowerCase();
    return text.charAt(0).toUpperCase() + text.slice(1);
  }

  duration(): number {
    return Math.max(0, this.toH - this.fromH);
  }

  total(): number {
    const r = this.selected();
    if (!r) return 0;
    const base = (r.pricePerHour ?? 0) * this.duration() * Math.max(1, Number(this.seats) || 1);
    const addOns = this.amenities().filter(a => this.chosen().includes(a.id)).reduce((s, a) => s + a.price, 0);
    return base + addOns;
  }

  stateOf(r: Resource): 'free' | 'taken' | 'selected' {
    if (this.selected()?.id === r.id) return 'selected';
    const free = this.seatsFree()[r.id];
    if (r.status !== 'ACTIVE' || free === 0) return 'taken';
    return 'free';
  }

  freeSeatsOf(r: Resource): number | string {
    const v = this.seatsFree()[r.id];
    return v === undefined ? '-' : v;
  }

  select(r: Resource): void {
    this.selected.set(r);
    this.api.resourceAmenities(r.id).subscribe({ next: a => this.zoneAmenities.set(a), error: () => this.zoneAmenities.set([]) });
    this.say(this.stateOf(r) === 'taken' ? 'This spot has no free seats for the chosen time.' : '', true);
    this.loadSlots(r.id);
  }

  windowChanged(): void {
    this.refreshSeats();
    const current = this.selected();
    if (current) this.loadSlots(current.id);
  }

  book(): void {
    const r = this.selected();
    if (!r) return this.say('Pick a spot on the plan first.', true);
    if (this.toH <= this.fromH) return this.say('The end hour must be after the start hour.', true);
    const start = this.startIso();
    if (new Date(start) < new Date()) return this.say('That time has already passed.', true);

    this.busy.set(true);
    this.api.book({
      resourceId: r.id,
      startTime: start,
      endTime: this.endIso(),
      purpose: this.purpose,
      seats: Number(this.seats),
    }).subscribe({
      next: b => {
        this.busy.set(false);
        this.purpose = '';
        this.say(`Booking #${b.id} confirmed at ${r.name}. Enjoy the canopy.`);
        this.refreshSeats();
        this.loadSlots(r.id);
      },
      error: err => {
        this.busy.set(false);
        this.say(errorText(err), true);
      },
    });
  }

  private startIso(): string {
    return new Date(`${this.date}T${pad(this.fromH)}:00`).toISOString();
  }

  private endIso(): string {
    return new Date(`${this.date}T${pad(this.toH)}:00`).toISOString();
  }

  private load(): void {
    this.api.resources().subscribe({
      next: list => {
        this.resources.set(list);
        this.refreshSeats();
        const current = this.selected();
        if (current) this.loadSlots(current.id);
      },
      error: e => this.say(errorText(e), true),
    });
  }

  private refreshSeats(): void {
    const list = this.resources();
    if (list.length === 0 || this.toH <= this.fromH) return;
    const s = this.startIso();
    const e = this.endIso();
    forkJoin(list.map(r =>
      this.api.freeSeats(r.id, s, e).pipe(
        map(x => ({ id: r.id, free: x.freeSeats })),
        catchError(() => of({ id: r.id, free: 0 })),
      ),
    )).subscribe(rows => {
      const next: Record<number, number> = {};
      for (const row of rows) next[row.id] = row.free;
      this.seatsFree.set(next);
    });
  }

  private loadSlots(id: number): void {
    const from = new Date(`${this.date}T00:00:00`);
    const to = new Date(from);
    to.setDate(to.getDate() + 1);
    this.api.resourceBookings(id, from.toISOString(), to.toISOString()).subscribe({
      next: list => this.slotsToday.set(list),
      error: () => this.slotsToday.set([]),
    });
  }

  private say(text: string, error = false): void {
    this.message.set(text);
    this.isError.set(error);
  }
}