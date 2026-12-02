import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private baseUrl = 'http://localhost:8080/auth';

  private readonly TOKEN_KEY = 'token';
  private readonly ROLE_KEY = 'role';
  private readonly EMAIL_KEY = 'email';

  constructor(private http: HttpClient, private router: Router) {}

  login(credentials: any): Observable<any> {
    return this.http.post<any>(this.baseUrl + '/login', credentials).pipe(
      tap((response) => {
        if (response && response.token) {
          this.saveToken(response.token);
        }
      })
    );
  }

  saveToken(token: string): void {
    localStorage.setItem(this.TOKEN_KEY, token);
    const payload = this.decodePayload(token);
    if (payload?.role) {
      localStorage.setItem(this.ROLE_KEY, payload.role);
    }
    if (payload?.sub) {
      localStorage.setItem(this.EMAIL_KEY, payload.sub);
    }
  }

  register(user: any): Observable<any> {
    return this.http.post<any>(this.baseUrl + '/register', user);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
    localStorage.removeItem(this.EMAIL_KEY);
    this.router.navigate(['/login']);
  }

  private decodePayload(token: string): any | null {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      let base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      while (base64.length % 4 !== 0) {
        base64 += '=';
      }
      return JSON.parse(atob(base64));
    } catch {
      return null;
    }
  }

  isLoggedIn(): boolean {
    const token = this.getToken();
    if (!token) return false;
    const payload = this.decodePayload(token);
    if (!payload) {
      this.clearStorage();
      return false;
    }
    if (payload.exp && payload.exp * 1000 < Date.now()) {
      this.clearStorage();
      return false;
    }
    return true;
  }

  private clearStorage(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
    localStorage.removeItem(this.EMAIL_KEY);
  }

  getRole(): string | null {
    const token = this.getToken();
    if (!token) return null;
    const payload = this.decodePayload(token);
    return payload?.role ?? localStorage.getItem(this.ROLE_KEY);
  }

  isAdmin(): boolean {
    return this.isLoggedIn() && this.getRole() === 'ROLE_ADMIN';
  }

  isUser(): boolean {
    return this.isLoggedIn() && this.getRole() === 'ROLE_USER';
  }

  getUsername(): string | null {
    const token = this.getToken();
    if (!token) return null;
    const payload = this.decodePayload(token);
    return payload?.sub ?? localStorage.getItem(this.EMAIL_KEY);
  }
}
