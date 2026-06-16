import { Component, OnInit } from '@angular/core';
import { OidcSecurityService } from 'angular-auth-oidc-client';

@Component({
  selector: 'app-root',
  template: `
    <nav class="navbar">
      <a class="brand" href="/">DevForge</a>
      <div class="user-info" *ngIf="isAuthenticated">
        <span>{{ userName }}</span>
        <button class="btn btn-secondary btn-sm" (click)="logout()">Logout</button>
      </div>
      <div *ngIf="!isAuthenticated">
        <button class="btn btn-primary btn-sm" (click)="login()">Login</button>
      </div>
    </nav>
    <router-outlet></router-outlet>
  `,
  styles: []
})
export class AppComponent implements OnInit {
  isAuthenticated = false;
  userName = '';

  constructor(private oidcSvc: OidcSecurityService) {}

  ngOnInit(): void {
    this.oidcSvc.checkAuth().subscribe(({ isAuthenticated, userData }) => {
      this.isAuthenticated = isAuthenticated;
      this.userName = userData?.preferred_username || userData?.name || '';
    });
  }

  login(): void {
    this.oidcSvc.authorize();
  }

  logout(): void {
    this.oidcSvc.logoff().subscribe();
  }
}
