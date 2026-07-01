import { Injectable, signal, WritableSignal } from '@angular/core';
import { User } from '../../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private USER_KEY: string = 'user';
  
  private getInitialUser(): User | null {
    const savedUser = localStorage.getItem(this.USER_KEY);
    return savedUser ? JSON.parse(savedUser) : null;
  }

  private user$: WritableSignal<User | null> = signal(this.getInitialUser());
  public user = this.user$.asReadonly();

  setUser(user: User) {
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
    this.user$.set(user);
  }

  logout() {
    localStorage.removeItem(this.USER_KEY);
    this.user$.set(null);
  }
}
