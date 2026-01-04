import { Component } from '@angular/core';
import { Api } from '../../service/api/api';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-register',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {

  constructor(private api: Api, private router: Router) { }

  formData: any = {
    firstName: '',
    lastName: '',
    email: '',
    phoneNumber: '',
    password: ''
  }

  error: any = null;

  handleSubmit() {
    if (
      !this.formData.firstName ||
      !this.formData.lastName ||
      !this.formData.email ||
      !this.formData.phoneNumber ||
      !this.formData.password
    ) {
      this.showError("Please all fields are required");
      return;
    }
    this.api.registerUser(this.formData).subscribe({
      next: (res: any) => {
        this.router.navigate(['/login']);
      },
      error: (err: any) => {
        this.showError(err?.error?.message ||
          err.message || "Unable to register a user: "
          + err);
      }
    });
  }

  showError(msg: string) {
    this.error = msg;
    setTimeout(() => {
      this.error = null;
    }, 5000);
  }

}
