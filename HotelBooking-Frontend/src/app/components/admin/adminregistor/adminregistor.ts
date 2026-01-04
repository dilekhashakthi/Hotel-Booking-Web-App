import { Component } from '@angular/core';
import { Api } from '../../../service/api/api';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-adminregistor',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './adminregistor.html',
  styleUrl: './adminregistor.css',
})
export class Adminregistor {

  constructor(private api: Api, private router: Router) { }

  formData: any = {
    firstName: '',
    lastName: '',
    email: '',
    phoneNumber: '',
    password: '',
    role: '',
  };

  message: string | null = null;

  handleSubmit() {
    if (
      !this.formData.email ||
      !this.formData.firstName ||
      !this.formData.lastName ||
      !this.formData.phoneNumber ||
      !this.formData.password ||
      !this.formData.role
    ) {
      this.showError('All fields are required');
      return;
    }

    this.api.registerUser(this.formData).subscribe({
      next: (res) => {
        this.router.navigate(['/admin']);
      },
      error: (err) => {
        this.showError(
          err?.error?.message ||
          err.message ||
          'Unable To Register a user: ' + err
        );
      },
    });
  }

  showError(msg: string) {
    this.message = msg;
    setTimeout(() => {
      this.message = null;
    }, 4000);
  }
}
