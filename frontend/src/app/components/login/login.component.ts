import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { LoginRequest } from '../../models/login-request.model';
import { LoginResponse } from '../../models/login-response.model';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  email = '';
  password = '';

  showPassword = false;
  errorMessage = '';
  loading = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  login() {

  this.errorMessage = '';

  const request: LoginRequest = {
    email: this.email,
    password: this.password
  };

  this.loading = true;

  this.authService.login(request).subscribe({

    next: (response: LoginResponse) => {

      this.loading = false;

      // Store JWT token
      this.authService.saveToken(response.token);

      console.log('Login successful');

      console.log(
        'Stored token:',
        this.authService.getToken()
      );

    },

    error: (error) => {

      this.loading = false;

      this.errorMessage =
        error.error?.message || 'Invalid email or password';

    }

  });

}

}