export interface UrlLink {
  identifier: string;
  url: string;
  slug: string;
  clicks: number;
  max_click_count?: number;
}