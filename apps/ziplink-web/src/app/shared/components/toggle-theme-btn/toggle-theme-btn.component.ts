import { Component } from '@angular/core';
import { ThemeService } from '../../services/theme/theme.service';
import { NgIf } from "@angular/common";

@Component({
  selector: 'app-toggle-theme-btn',
  standalone: true,
  imports: [NgIf],
  templateUrl: './toggle-theme-btn.component.html',
  styleUrl: './toggle-theme-btn.component.scss'
})
export class ToggleThemeBtnComponent {
  constructor(private themeService: ThemeService) {}

  getCurrentTheme(): string {
    return this.themeService.current;
  }

  toggle() {
    this.themeService.toggleTheme();
  }
}
