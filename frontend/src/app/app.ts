import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div [class.shell]="auth.isLoggedIn()">
      @if (auth.isLoggedIn()) {
        <aside class="sidebar">
          <a routerLink="/" class="logo">
            <span class="mark">AJ</span>
            <span class="logo-text">Coworking<br />Jungle</span>
          </a>

          <nav class="side-nav">
            <a routerLink="/dashboard" routerLinkActive="active">Dashboard</a>
            <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Spots</a>
            <a routerLink="/reservations" routerLinkActive="active">My bookings</a>
            @if (auth.isAdmin()) {
              <a routerLink="/admin" routerLinkActive="active">Admin</a>
            }
          </nav>

          <div class="side-foot">
            <div class="who">
              <span class="avatar">{{ initial() }}</span>
              <div>
                <strong>{{ auth.user()?.fullName }}</strong>
                <span>{{ auth.isAdmin() ? 'Owner' : 'Member' }}</span>
              </div>
            </div>
            <button class="ghost" (click)="auth.logout()">Log out</button>
          </div>
        </aside>
      } @else {
        <header class="top">
          <a routerLink="/" class="brand"><span class="mark">AJ</span> Coworking Jungle</a>
          <nav>
            <a routerLink="/">Spots</a>
            <a routerLink="/login">Log in</a>
            <a routerLink="/register">Sign up</a>
          </nav>
        </header>
      }

      <main [class.content]="auth.isLoggedIn()">
        <router-outlet />
      </main>
    </div>
  `,
})
export class App {
  readonly auth = inject(AuthService);

  constructor() {
    document.documentElement.setAttribute('data-theme', 'forest');
  }

  initial(): string {
    return (this.auth.user()?.fullName ?? '?').charAt(0).toUpperCase();
  }
}