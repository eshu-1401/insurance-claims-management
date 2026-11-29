
import { Injectable, inject } from '@angular/core';
import {
  HttpClient,
  HttpHeaders
} from '@angular/common/http';

import { Observable, tap } from 'rxjs';

export interface CurrentUser {
  id: number;
  name: string;
  email: string;
  role: 'CLAIMANT' | 'CLAIMS_OFFICER';
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private http = inject(HttpClient);

  private credentials = '';

  currentUser: CurrentUser | null = null;

  login(
    email: string,
    password: string
  ): Observable<CurrentUser> {

    const credentials = btoa(email + ':' + password);

    const headers = new HttpHeaders({
      Authorization: 'Basic ' + credentials
    });

    return this.http.get<CurrentUser>(
      '/api/auth/me',
      { headers }
    ).pipe(
      tap(user => {
        this.credentials = credentials;
        this.currentUser = user;
      })
    );
  }

  getHeaders(): HttpHeaders {

    return new HttpHeaders({
      Authorization: 'Basic ' + this.credentials
    });
  }

  logout(): void {
    this.credentials = '';
    this.currentUser = null;
  }
}
