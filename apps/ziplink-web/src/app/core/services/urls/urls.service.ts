import { computed, inject, Injectable, signal, WritableSignal } from '@angular/core';
import { environment } from '../../../../environments/environment';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { UrlLink } from '../../../shared/models/url-link.model';
import { Observable, tap } from 'rxjs';
import { ClickAnalyticsModel } from '../../../shared/models/click-analytics.model';

@Injectable({
  providedIn: 'root'
})
export class UrlsService {
  private API_URL: string = environment.coreUrl + '/api/v1';
  private http: HttpClient = inject(HttpClient);
  
  private _links = signal<UrlLink[]>([]);
  public links = computed(() => this._links());
  
  getUrls(): Observable<UrlLink[]> {
    return this.http.get<UrlLink[]>(`${this.API_URL}/urls`).pipe(
      tap(data => this._links.set(data))
    )
  }
  
  createUrl(identifier: string, url: string, max_click_count?: number): Observable<UrlLink> {
    const data = { identifier, url, ...(max_click_count && { max_click_count }) };
    
    return this.http.post<UrlLink>(`${this.API_URL}/urls`, data).pipe(
      tap(newLink => this._links.update(current => [newLink, ...current]))
    )
  }
  
  updateUrl(id: string, identifier: string, max_click_count?: number): Observable<UrlLink> {
    const data = { identifier, max_click_count };
    
    return this.http.put<UrlLink>(`${this.API_URL}/urls/${id}`, data).pipe(
      tap(updatedLink => {
        this._links.update(currentLinks => 
          currentLinks.map(link => link.id === id ? updatedLink : link)
        );
      })
    );
  }
  
  deleteUrl(id: string): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/urls/${id}`).pipe(
      tap(() => {
        this._links.update(currentLinks => 
          currentLinks.filter(link => link.id !== id)
        );
      })
    );
  }

  getUrlsAnalytics(id: string): Observable<ClickAnalyticsModel[]> {
    return this.http.get<ClickAnalyticsModel[]>(`${this.API_URL}/urls/${id}/clicks`);
  }
}
