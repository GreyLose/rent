import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080'; 

  login(username: string, password: string): Observable<any> {
    const credentials = btoa(`${username}:${password}`);
    const headers = new HttpHeaders({ 'Authorization': `Basic ${credentials}` });
    
    return this.http.get<any>(`${this.baseUrl}/auth/me`, { headers }).pipe(
      tap(() => sessionStorage.setItem('credentials', credentials))
    );
  }

  register(username: string, password: string, email: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/users/register`, { username, password, email });
  }

  logout(): void {
    sessionStorage.removeItem('credentials');
  }

  isAuthenticated(): boolean {
    return !!sessionStorage.getItem('credentials');
  }

  getUserName(): string | null {
    const credentials = sessionStorage.getItem('credentials');
    if (!credentials) return null;
    
    try {
      const decoded = atob(credentials);
      return decoded.split(':')[0];
    } catch {
      return null;
    }
  }
}