import { Injectable } from '@angular/core';

const MOCK_USERS = [
  { email: 'nathaly@singlewallet.com', password: 'test123' },
  { email: 'jose@singlewallet.com', password: 'test123' },
  { email: 'leon@singlewallet.com', password: 'test123' },
  { email: 'jacob@singlewallet.com', password: 'test123' },
];
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  login(email: string, password: string): boolean {
    const user = MOCK_USERS.find(
      u => u.email === email && u.password === password
    );
    if (user) {
      localStorage.setItem('isLoggedIn', 'true');
      localStorage.setItem('userEmail', email);
      return true;
    }
    return false;
  }

  logout() {
    localStorage.removeItem('isLoggedIn');
    localStorage.removeItem('userEmail');
  }

  isLoggedIn(): boolean {
    return localStorage.getItem('isLoggedIn') === 'true';
  }
}
