import { Component, inject } from '@angular/core';
import { ToggleThemeBtnComponent } from "../../../shared/components/toggle-theme-btn/toggle-theme-btn.component";
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { environment } from '../../../../environments/environment';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ToggleThemeBtnComponent, ReactiveFormsModule],
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss'
})
export class RegisterComponent {
  private fb: FormBuilder = inject(FormBuilder);
  private http: HttpClient = inject(HttpClient);
  private router: Router = inject(Router);
  private API_URL: string = environment.coreUrl + '/api/v1';

  protected registerForm: FormGroup = this.fb.group({
    name: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  onSubmit(): void {
    if(this.registerForm.valid) {
      const data = this.registerForm.value;
      this.http.post(this.API_URL + '/auth/register', data)
        .subscribe({
          next: (resp) => {
            this.router.navigate(['/auth/login']);
          },
          error: (err) => {
            console.log(err);
            alert('Não foi possivel registrar.');
          }
        }); 
    } else {
      console.error('Register form is invalid!');
    }
  }
}
