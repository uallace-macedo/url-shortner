import { Component, signal, WritableSignal } from '@angular/core';
import { UrlLink } from '../../shared/models/url-link.model';
import { CommonModule } from '@angular/common';
import { ToggleThemeBtnComponent } from "../../shared/components/toggle-theme-btn/toggle-theme-btn.component";

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, ToggleThemeBtnComponent],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent {
  BASE_URL: string = 'https://ziplink.com'
  username: string = 'Uallace';

  linksList: UrlLink[] = [
    { identifier: 'Link da Bio do Instagram', url: 'https://github.com/uallacemacedo', slug: 'insta-bio', clicks: 342, max_click_count: 1000 },
    { identifier: 'Campanha de Tráfego Pago - Facebook', url: 'https://linkedin.com/in/uallace-macedo', slug: 'fb-ads-01', clicks: 890, max_click_count: 900 },
    { identifier: 'Ebook Gratuito de Angular', url: 'https://angular.dev', slug: 'angular-book', clicks: 45 },
    { identifier: 'Portfólio Pessoal v2', url: 'https://ziplink.com.br/meu-portfolio', slug: 'portfolio', clicks: 1205 },
    { identifier: 'Link da Bio do Instagram', url: 'https://github.com/uallacemacedo', slug: 'insta-bio', clicks: 342, max_click_count: 1000 },
    { identifier: 'Campanha Facebook Ads', url: 'https://linkedin.com/in/uallace-macedo', slug: 'fb-ads-01', clicks: 890, max_click_count: 900 }
  ]

  // --- Modal states
  isAddUrlModalOpen: WritableSignal<boolean> = signal(false);
  isEditUrlModalOpen: WritableSignal<boolean> = signal(false);
  isAnalyticsModalOpen: WritableSignal<boolean> = signal(false);

  selectedLink: WritableSignal<UrlLink | null> = signal(null);

  originsMock = [
    { from: 'Instagram', quantity: 520 },
    { from: 'Whatsapp', quantity: 280 },
    { from: 'LinkedIn', quantity: 90 },
  ]

  constructor() {}

  openAddUrlModal() {
    this.isAddUrlModalOpen.update(m => true);
  }

  openEditUrlModal(link: UrlLink): void {
    this.selectedLink.update(l => link);
    this.isEditUrlModalOpen.update(m => true);
  }

  openAnalyticsModal(link: UrlLink): void {
    this.selectedLink.update(l => link);
    this.isAnalyticsModalOpen.update(m => true);
  }

  closeAddUrlModal(): void {
    this.isAddUrlModalOpen.update(m => false);
  }

  closeEditModal(): void {
    this.selectedLink.update(l => null);
    this.isEditUrlModalOpen.update(m => false);
  }

  closeAnalyticsModal(): void {
    this.selectedLink.update(l => null);
    this.isAnalyticsModalOpen.update(m => false);
  }

  logout(): void {
    console.log('Usuário deslogado');
  }
}
