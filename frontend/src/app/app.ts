
import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Customer } from './customer/customer';
import { Officer } from './officer/officer';

import {
  AuthService,
  CurrentUser
} from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
imports: [
    CommonModule,
    FormsModule,
    Customer,
    Officer
],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  authService = inject(AuthService);

  email = '';
  password = '';

  user: CurrentUser | null = null;

  loading = false;
  errorMessage = '';

  login(): void {

    this.errorMessage = '';

    if (!this.email || !this.password) {
      this.errorMessage =
        'Please enter email and password.';
      return;
    }

    this.loading = true;

    this.authService.login(
      this.email,
      this.password
    ).subscribe({

      next: user => {
        this.user = user;
        this.password = '';
        this.loading = false;
      },

      error: error => {
        this.loading = false;

        this.errorMessage =
          error.status === 401
            ? 'Invalid email or password.'
            : 'Unable to connect to the server.';
      }
    });
  }

  logout(): void {
    this.authService.logout();

    this.user = null;
    this.email = '';
    this.password = '';
    this.errorMessage = '';
  }
}
