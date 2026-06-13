import { Component } from '@angular/core';
import { ToggleThemeBtnComponent } from '../../../shared/components/toggle-theme-btn/toggle-theme-btn.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ToggleThemeBtnComponent],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {

}
