import { Component, inject, OnInit, signal, WritableSignal } from '@angular/core';
import { UrlLink } from '../../shared/models/url-link.model';
import { CommonModule } from '@angular/common';
import { ToggleThemeBtnComponent } from "../../shared/components/toggle-theme-btn/toggle-theme-btn.component";
import { environment } from '../../../environments/environment';
import { AuthService } from '../../core/services/auth/auth.service';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { UrlsService } from '../../core/services/urls/urls.service';
import { UrlComponent } from './components/url/url.component';
import { FormsModule } from '@angular/forms';
import { ClickAnalyticsModel } from '../../shared/models/click-analytics.model';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, ToggleThemeBtnComponent, UrlComponent, FormsModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent implements OnInit {
  public urlsService = inject(UrlsService);
  private auth: AuthService = inject(AuthService);
  private http: HttpClient = inject(HttpClient);
  private router: Router = inject(Router);
  
  API_URL: string = environment.coreUrl + '/api/v1';
  GATEWAY_URL: string = environment.gatewayUrl;
  username: string = this.auth.user()?.name || 'undefined';
  
  // --- Modal states
  isAddUrlModalOpen: WritableSignal<boolean> = signal(false);
  isEditUrlModalOpen: WritableSignal<boolean> = signal(false);
  isAnalyticsModalOpen: WritableSignal<boolean> = signal(false);
  
  selectedLink: WritableSignal<UrlLink | null> = signal(null);
  
  formIdentifier = signal('');
  formUrl = signal('');
  formMaxClicks = signal<number | undefined>(undefined);
  
  analyticsData = signal<ClickAnalyticsModel[]>([]);
  isLoadingAnalytics = signal<boolean>(false);
  
  constructor() {}
  ngOnInit(): void {
    this.urlsService.getUrls().subscribe({
      error: (err) => console.error('Erro ao carregar URLs na Home:', err)
    });
  }
  
  openAddUrlModal() {
    this.formIdentifier.set('');
    this.formUrl.set('');
    this.formMaxClicks.set(undefined);
    
    this.isAddUrlModalOpen.set(true);
  }
  
  closeAddUrlModal(): void {
    this.isAddUrlModalOpen.set(false);
  }
  
  onCreateUrlSubmit(): void {
    if (!this.formIdentifier() || !this.formUrl()) return;
    
    this.urlsService.createUrl(
      this.formIdentifier(),
      this.formUrl(),
      this.formMaxClicks()
    ).subscribe({
      next: () => {
        this.closeAddUrlModal();
      },
      error: (err) => console.error('Erro ao criar link:', err)
    });
  }
  
  openEditUrlModal(link: UrlLink): void {
    this.selectedLink.set(link);
    
    this.formIdentifier.set(link.identifier);
    this.formMaxClicks.set(link.max_click_count);
    
    this.isEditUrlModalOpen.set(true);
  }
  
  closeEditModal(): void {
    this.selectedLink.set(null);
    this.isEditUrlModalOpen.set(false);
  }
  
  onUpdateUrlSubmit(): void {
    const currentLink = this.selectedLink();
    if (!currentLink || !this.formIdentifier()) return;
    
    this.urlsService.updateUrl(
      currentLink.id,
      this.formIdentifier(),
      this.formMaxClicks()
    ).subscribe({
      next: () => {
        this.closeEditModal();
      },
      error: (err) => console.error('Erro ao atualizar link:', err)
    });
  }
  
  openAnalyticsModal(link: UrlLink): void {
  this.selectedLink.set(link);
  this.isAnalyticsModalOpen.set(true);
  
  this.analyticsData.set([]);
  this.isLoadingAnalytics.set(true);

  this.urlsService.getUrlsAnalytics(link.id).subscribe({
    next: (data) => {
      this.analyticsData.set(data);
      this.isLoadingAnalytics.set(false);
    },
    error: (err) => {
      console.error('Erro ao buscar analytics:', err);
      this.isLoadingAnalytics.set(false);
    }
  });
}
  
  closeAnalyticsModal(): void {
    this.selectedLink.set(null);
    this.isAnalyticsModalOpen.set(false);
  }
  
  onDeleteUrlClick(link: UrlLink): void {
    const confirmacao = confirm(`Tem certeza que deseja excluir o link "${link.identifier}"?`);
    
    if (confirmacao) {
      this.urlsService.deleteUrl(link.id).subscribe({
        next: () => {
          console.log('Link deletado com sucesso!');
        },
        error: (err) => console.error('Erro ao deletar o link:', err)
      });
    }
  }
  
  logout(): void {
    this.http.post(this.API_URL + '/auth/logout', null)
    .subscribe({
      next: () => {
        this.auth.logout();
        this.router.navigate(['/auth/login']);
      }
    })
  }
}
