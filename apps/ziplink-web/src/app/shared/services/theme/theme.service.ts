import { DOCUMENT } from '@angular/common';
import { Inject, Injectable, signal, WritableSignal } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  private LOCALSTORAGE_KEY: string = 'ziplink-theme';
  private currentTheme: WritableSignal<string> = signal(
    localStorage.getItem(this.LOCALSTORAGE_KEY) || 'light'
  );

  constructor(@Inject(DOCUMENT) private document: Document) { }

  setTheme(theme: 'light' | 'dark') {
    this.currentTheme.update(t => theme);

    const html = this.document.documentElement;
    html.setAttribute('data-theme', this.currentTheme());

    localStorage.setItem(this.LOCALSTORAGE_KEY, this.currentTheme());
  }

  toggleTheme() {
    this.setTheme(this.currentTheme() == 'light' ? 'dark' : 'light');
  }

  get current(): string {
    return this.currentTheme();
  }
}
