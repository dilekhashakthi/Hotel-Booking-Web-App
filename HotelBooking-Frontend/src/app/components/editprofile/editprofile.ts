import { Component, OnInit } from '@angular/core';
import { Api } from '../../service/api/api';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-editprofile',
  imports: [CommonModule],
  templateUrl: './editprofile.html',
  styleUrl: './editprofile.css',
})
export class Editprofile implements OnInit {
  user: any = null;
  error: any = null;

  constructor(private api: Api, private router: Router) { }

  ngOnInit(): void {
    this.fetchUserProfile();
  }

  // Fetch user profile on component initialization
  fetchUserProfile(): void {
    this.api.myProfile(null).subscribe({
      next: (response: any) => {
        this.user = response.user;
        console.log(this.user);
      },
      error: (err) => {
        this.showError(err?.error?.message || "Error fetching user profile")
      }
    })
  }

  // Handle error
  showError(msg: string) {
    this.error = msg;
    setTimeout(() => {
      this.error = null;
    }, 5000);
  }

  // Handle account deletion
  handleDeleteProfile(): void{
    if (
      !window.confirm(
        "Are you sure you want to delete your account? If you delete your account, you will lose access to your profile"
      )
    ) {
      return;
    }

    this.api.deleteAccount(null).subscribe({
      next:()=> {
        this.api.logout(); // Clear authentication data before navigating
        this.router.navigate(['/signup']);
      },
      error:(err) => {
        this.showError(err?.error?.message || "Error deleting account");
        
      }
    })
  }
}