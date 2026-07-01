import { Component, input, output } from '@angular/core';
import { UrlLink } from '../../../../shared/models/url-link.model';

@Component({
  selector: 'app-url',
  standalone: true,
  imports: [],
  templateUrl: './url.component.html',
  styleUrl: './url.component.scss'
})
export class UrlComponent {
  link = input.required<UrlLink>();
  gatewayUrl = input.required<string>();

  onEdit = output<UrlLink>();
  onViewAnalytics = output<UrlLink>();
  onDelete = output<UrlLink>();

  progressWidth() {
    const l = this.link();
    if (!l.max_click_count) return 0;

    return (l.click_count / l.max_click_count) * 100;
  }
}
