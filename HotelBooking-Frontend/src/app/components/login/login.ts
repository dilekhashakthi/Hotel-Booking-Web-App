import { Component } from '@angular/core';
import { Api } from '../../service/api/api';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {

  constructor(private api: Api, private router: Router) { }

  formData: any = {
    email: '',
    password: ''
  }

  error: any = null;

  async handleSubmit() {
    if (!this.formData.email || !this.formData.password) {
      this.showError("Please fill the all fields correctly");
      return;
    }

    this.api.loginUser(this.formData).subscribe({
      next: (res: any) => {
        if (res.status === 200) {
          this.api.encryptAndSaveToStorage('token', res.token);
          this.api.encryptAndSaveToStorage('role', res.role);
          this.router.navigate(['/home']);
        }
      },

      error: (err: any) => {
        this.showError(err?.error?.message ||
          err.message || "Unable to login: " + err);
      }
    })
  }

  showError(msg: string) {
    this.error = msg;
    setTimeout(() => {
      this.error = null;
    }, 5000);
  }
}