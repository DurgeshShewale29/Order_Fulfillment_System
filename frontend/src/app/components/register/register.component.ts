import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrls: ['../login/login.component.scss'] // reuse login styles
})
export class RegisterComponent {
  registerForm: FormGroup;
  isLoading = false;
  error = '';

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    // Self-registration always creates a CUSTOMER account; the backend ignores any role sent.
    this.registerForm = this.fb.group({
      username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50), Validators.pattern(/^[A-Za-z0-9._-]+$/)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(100)]]
    });
  }

  /** Validation message for a field, shown once the user has touched it. */
  errorFor(name: 'username' | 'email' | 'password'): string {
    const control = this.registerForm.get(name);
    if (!control || !control.touched || !control.errors) return '';
    const e = control.errors;
    if (e['required']) return 'This field is required.';
    if (e['email']) return 'Enter a valid email address.';
    if (e['pattern']) return 'Use letters, numbers, dots, dashes and underscores only.';
    if (e['minlength']) return `Use at least ${e['minlength'].requiredLength} characters.`;
    if (e['maxlength']) return `Use at most ${e['maxlength'].requiredLength} characters.`;
    return 'Invalid value.';
  }

  onSubmit() {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }
    this.isLoading = true;
    this.error = '';
    this.authService.register(this.registerForm.value).subscribe({
      next: () => this.router.navigate([this.authService.homeRoute()]),
      // Registration errors (e.g. username taken) are shown inline on the form.
      error: (err: Error) => {
        this.error = err.message;
        this.isLoading = false;
      }
    });
  }
}
