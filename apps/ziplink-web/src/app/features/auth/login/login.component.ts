import { Component, inject } from '@angular/core';
import { ToggleThemeBtnComponent } from '../../../shared/components/toggle-theme-btn/toggle-theme-btn.component';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth/auth.service';
import { environment } from '../../../../environments/environment';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { User } from '../../../core/models/user.model';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ToggleThemeBtnComponent, ReactiveFormsModule, CommonModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  private fb: FormBuilder = inject(FormBuilder);
  private http: HttpClient = inject(HttpClient);
  private router: Router = inject(Router);
  private auth: AuthService = inject(AuthService);
  private endpoint: string = environment.coreUrl + '/api/v1';

  protected loginForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required]
  })

  onSubmit(): void {
    if(this.loginForm.valid) {
      const data = this.loginForm.value;
      
      this.http.post<User>(this.endpoint + '/auth/login', data)
        .subscribe({
          next: (response) => {
            this.auth.setUser(response);
            this.router.navigate(['/home']);
          },
          error: (e: HttpErrorResponse) => {
            const errorBody = e.error;
            if(errorBody && errorBody.message) {
              alert(errorBody.message);
            }
          }
        })      
    } else {
      console.log('Sem dados...')
    }
  }
}
