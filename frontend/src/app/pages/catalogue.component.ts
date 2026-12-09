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

/** Marker positions on the site plan, in percent. Spots fill them in order. */
const SLOTS = [
  { x: 22, y: 30 }, { x: 40, y: 20 }, { x: 60, y: 22 }, { x: 78, y: 32 },
  { x: 84, y: 54 }, { x: 72, y: 74 }, { x: 52, y: 82 }, { x: 30, y: 74 },
  { x: 16, y: 54 }, { x: 36, y: 52 }, { x: 64, y: 52 }, { x: 50, y: 64 },
];

const HOURS = Array.from({ length: 11 }, (_, i) => i + 8); // 08:00 to 18:00

function two(n: number): string {
  return String(n).padStart(2, '0');
}

function isoDay(d: Date): string {
  return `${d.getFullYear()}-${two(d.getMonth() + 1)}-${two(d.getDate())}`;
}

function buildDays(): { iso: string; wd: string; num: number }[] {
  const base = new Date();
  const out: { iso: string; wd: string; num: number }[] = [];
  for (let i = 0; i < 7; i++) {
    const d = new Date(base);
    d.setDate(base.getDate() + i);
    out.push({ iso: isoDay(d), wd: d.toLocaleDateString('en-GB', { weekday: 'short' }), num: d.getDate() });
  }
  return out;
}

@Component({
  selector: 'app-catalogue',
  imports: [FormsModule, RouterLink, DatePipe],
  template: `
    <div class="jungle">
      <div class="jungle-left">
        <header class="title-block">
          <span class="kicker">Coworking</span>
          <h1>JUNGLE</h1>
          <span class="mark title-mark">AJ</span>
        </header>

        @if (message()) {
          <p class="banner" [class.error]="isError()">{{ message() }}</p>
        }

        <section class="glass">
          <div class="plan-head">
            <div>
              <h2>Pick your spot</h2>
              <p class="muted">Tap a marker on the site plan</p>
            </div>
            <div class="filters-row">
              <button class="pill" [class.on]="typeFilter() === 'ALL'" (click)="typeFilter.set('ALL')">All</button>
              @for (t of types(); track t) {
                <button class="pill" [class.on]="typeFilter() === t" (click)="typeFilter.set(t)">{{ label(t) }}</button>
              }
            </div>
          </div>

          <div class="plan-row">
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
                <p class="muted">No spots to show.</p>
              }
            </div>

            <div class="zone">
              @if (selected(); as r) {
                <span class="muted">Work zone</span>
                <h2 class="zone-name">{{ r.name }}</h2>
                <p class="muted">{{ label(r.type) }} &middot; {{ r.location }}</p>
                <ul class="checks">
                  <li>Capacity {{ r.capacity }} seats</li>
                  <li>{{ freeSeatsOf(r) }} seat(s) free for this time</li>
                  <li>{{ money(r.pricePerHour ?? 0) }} per hour</li>
                </ul>
                <p class="muted">Included</p>
                <p class="included">
                  @for (a of zoneAmenities(); track a.id) {
                    <span class="tag">{{ a.name }}</span>
                  } @empty {
                    <span class="muted">Nothing listed</span>
                  }
                </p>
              } @else {
                <h2>Work zone</h2>
                <p class="muted">Select a marker on the plan to see its details.</p>
              }
            </div>
          </div>

          <ul class="legend">
            <li><span class="dot free"></span>Available</li>
            <li><span class="dot selected"></span>Selected</li>
            <li><span class="dot taken"></span>Taken</li>
          </ul>
          <p class="count"><strong>{{ freeCount() }}</strong> of {{ plan().length }} available for this time</p>
        </section>
      </div>

      <aside class="jungle-right">
        <section class="glass account">
          <select class="loc" (change)="setLocation($event)">
            @for (l of locations(); track l) {
              <option [value]="l" [selected]="l === location()">{{ l }}</option>
            }
          </select>
          @if (auth.isLoggedIn()) {
            <span class="pill-count">My bookings <b>{{ myCount() }}</b></span>
            <span class="avatar">{{ initial() }}</span>
          } @else {
            <a class="pill-count" routerLink="/login">Log in</a>
          }
        </section>

        <section class="glass">
          <h2>Book a spot</h2>

          <h3>Date</h3>
          <div class="days">
            @for (d of days; track d.iso) {
              <button class="day" [class.on]="date() === d.iso" (click)="setDate(d.iso)">
                <span>{{ d.wd }}</span>
                <strong>{{ d.num }}</strong>
              </button>
            }
          </div>

          <h3>Type</h3>
          <div class="types-row">
            @for (t of typeOptions(); track t.type) {
              <button class="type" [class.on]="typeFilter() === t.type" (click)="typeFilter.set(t.type)">
                <strong>{{ label(t.type) }}</strong>
                <small>{{ money(t.price) }} / hour</small>
              </button>
            }
          </div>

          <h3>Time</h3>
          <div class="hours">
            @for (h of hours; track h) {
              <button class="hour" [class.on]="inRange(h)" (click)="pickHour(h)">{{ two(h) }}</button>
            }
          </div>

          <h3>Add ons</h3>
          <div class="addons">
            @for (a of amenities(); track a.id) {
              <button class="addon" [class.on]="chosen().includes(a.id)" (click)="toggleAmenity(a.id)">
                <strong>{{ a.name }}</strong>
                <small>{{ money(a.price) }}</small>
              </button>
            }
          </div>
        </section>

        <section class="glass" id="booking">
          <h2>Your booking</h2>
          <div class="line"><span>Spot</span><strong>{{ selected()?.name ?? 'None selected' }}</strong></div>
          <div class="line"><span>Time</span><strong>{{ two(fromH()) }}:00 - {{ two(toH()) }}:00 ({{ duration() }} h)</strong></div>
          <div class="line"><span>Rate</span><strong>{{ money(selected()?.pricePerHour ?? 0) }} / hour</strong></div>
          <div class="line">
            <span>Seats</span>
            <span class="seats">
              <button class="ghost" (click)="changeSeats(-1)">-</button>
              <strong>{{ seats() }}</strong>
              <button class="ghost" (click)="changeSeats(1)">+</button>
            </span>
          </div>
          @for (a of chosenAmenities(); track a.id) {
            <div class="line"><span>{{ a.name }}</span><strong>{{ money(a.price) }}</strong></div>
          }
          <div class="line total"><span>Total</span><strong>{{ money(total()) }}</strong></div>

          <input [(ngModel)]="purpose" placeholder="Purpose (optional)" />

          @if (auth.isLoggedIn()) {
            <button class="book-btn" [disabled]="busy() || !selected()" (click)="book()">
              {{ busy() ? 'Booking...' : 'Book now  \u2192' }}
            </button>
          } @else {
            <a class="book-btn link" routerLink="/login">Log in to book</a>
          }
        </section>
      </aside>
    </div>
  `,
})
export class CatalogueComponent {
  private api = inject(ApiService);
  readonly auth = inject(AuthService);
  readonly hours = HOURS;
  readonly days = buildDays();

  resources = signal<Resource[]>([]);
  seatsFree = signal<Record<number, number>>({});
  selected = signal<Resource | null>(null);
  zoneAmenities = signal<Amenity[]>([]);
  slotsToday = signal<BookingView[]>([]);
  amenities = signal<Amenity[]>([]);
  chosen = signal<number[]>([]);
  typeFilter = signal('ALL');
  location = signal('All');
  date = signal(this.days[0].iso);
  fromH = signal(10);
  toH = signal(13);
  picking = signal(false);
  seats = signal(1);
  myCount = signal(0);
  purpose = '';
  message = signal('');
  isError = signal(false);
  busy = signal(false);

  types = computed(() => [...new Set(this.resources().map(r => r.type))].sort());

  locations = computed(() => ['All', ...new Set(this.resources().map(r => r.location).filter(Boolean))]);

  typeOptions = computed(() =>
    this.types().map(t => ({ type: t, price: this.resources().find(r => r.type === t)?.pricePerHour ?? 0 })),
  );

  visible = computed(() =>
    this.resources().filter(r =>
      (this.typeFilter() === 'ALL' || r.type === this.typeFilter()) &&
      (this.location() === 'All' || r.location === this.location()),
    ),
  );

  plan = computed(() =>
    this.visible()
      .slice(0, SLOTS.length)
      .map((r, i) => ({ r, n: i + 1, x: SLOTS[i].x, y: SLOTS[i].y })),
  );

  freeCount = computed(() => this.plan().filter(p => this.stateOf(p.r) === 'free').length);

  chosenAmenities = computed(() => this.amenities().filter(a => this.chosen().includes(a.id)));

  constructor() {
    this.api.amenities().subscribe({ next: a => this.amenities.set(a), error: () => this.amenities.set([]) });
    timer(0, 5000)
      .pipe(takeUntilDestroyed())
      .subscribe(() => {
        this.load();
        if (this.auth.isLoggedIn()) this.loadCount();
      });
  }

  two(n: number): string {
    return two(n);
  }

  label(type: string): string {
    const text = type.split('_').join(' ').toLowerCase();
    return text.charAt(0).toUpperCase() + text.slice(1);
  }

  money(n: number): string {
    return `${Number(n).toFixed(3)} TND`;
  }

  initial(): string {
    return (this.auth.user()?.fullName ?? '?').charAt(0).toUpperCase();
  }

  duration(): number {
    return Math.max(0, this.toH() - this.fromH());
  }

  addOnTotal(): number {
    return this.chosenAmenities().reduce((sum, a) => sum + a.price, 0);
  }

  total(): number {
    const r = this.selected();
    if (!r) return 0;
    return (r.pricePerHour ?? 0) * this.duration() * this.seats() + this.addOnTotal();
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

  inRange(h: number): boolean {
    return h >= this.fromH() && h < this.toH();
  }

  pickHour(h: number): void {
    if (this.picking() && h >= this.fromH()) {
      this.toH.set(h + 1);
      this.picking.set(false);
    } else {
      this.fromH.set(h);
      this.toH.set(h + 1);
      this.picking.set(true);
    }
    this.windowChanged();
  }

  setDate(iso: string): void {
    this.date.set(iso);
    this.windowChanged();
  }

  setLocation(event: Event): void {
    this.location.set((event.target as HTMLSelectElement).value);
  }

  toggleAmenity(id: number): void {
    const current = this.chosen();
    this.chosen.set(current.includes(id) ? current.filter(x => x !== id) : [...current, id]);
  }

  changeSeats(delta: number): void {
    this.seats.set(Math.min(20, Math.max(1, this.seats() + delta)));
    this.windowChanged();
  }

  select(r: Resource): void {
    this.selected.set(r);
    this.say('');
    this.api.resourceAmenities(r.id).subscribe({
      next: a => this.zoneAmenities.set(a),
      error: () => this.zoneAmenities.set([]),
    });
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
    if (this.toH() <= this.fromH()) return this.say('The end hour must be after the start hour.', true);
    const start = this.startIso();
    if (new Date(start) < new Date()) return this.say('That time has already passed.', true);
    if (this.stateOf(r) === 'taken') return this.say('This spot has no free seats for the chosen time.', true);

    this.busy.set(true);
    this.api.book({
      resourceId: r.id,
      startTime: start,
      endTime: this.endIso(),
      purpose: this.purpose,
      seats: this.seats(),
    }).subscribe({
      next: b => {
        this.busy.set(false);
        this.purpose = '';
        this.say(`Booking #${b.id} confirmed at ${r.name}.`);
        this.refreshSeats();
        this.loadSlots(r.id);
        this.loadCount();
      },
      error: err => {
        this.busy.set(false);
        this.say(errorText(err), true);
      },
    });
  }

  private startIso(): string {
    return new Date(`${this.date()}T${two(this.fromH())}:00`).toISOString();
  }

  private endIso(): string {
    return new Date(`${this.date()}T${two(this.toH())}:00`).toISOString();
  }

  private load(): void {
    this.api.resources().subscribe({
      next: list => {
        this.resources.set(list);
        const current = this.selected();
        if (current) this.selected.set(list.find(r => r.id === current.id) ?? null);
        this.refreshSeats();
        const now = this.selected();
        if (now) this.loadSlots(now.id);
      },
      error: e => this.say(errorText(e), true),
    });
  }

  private loadCount(): void {
    this.api.myReservations().subscribe({
      next: list => this.myCount.set(list.filter(b => b.status === 'CONFIRMED').length),
      error: () => this.myCount.set(0),
    });
  }

  private refreshSeats(): void {
    const list = this.resources();
    if (list.length === 0 || this.toH() <= this.fromH()) return;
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
    const from = new Date(`${this.date()}T00:00:00`);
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