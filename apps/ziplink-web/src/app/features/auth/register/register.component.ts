import { Component } from '@angular/core';
import { ToggleThemeBtnComponent } from "../../../shared/components/toggle-theme-btn/toggle-theme-btn.component";

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ToggleThemeBtnComponent],
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss'
})
export class RegisterComponent {

}
