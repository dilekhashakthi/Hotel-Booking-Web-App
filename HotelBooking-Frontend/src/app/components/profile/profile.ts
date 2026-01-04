import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Api } from '../../service/api/api';
import { Router } from '@angular/router';

@Component({
  selector: 'app-profile',
  imports: [CommonModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css',
})
export class Profile implements OnInit {
  user: any = null;
  bookings: any[] = [];
  error: any = null;

  constructor(private api: Api, private router: Router) { }

  ngOnInit(): void {
    this.fecthUserProfile();
  }

  // Fetch user profile and bookings
  fecthUserProfile() {
    this.api.myProfile(null).subscribe({
      next: (response: any) => {
        this.user = response; // Assign the user profile data
        // Fetch booking after the user profile is fetched
        this.api.myBookings(null).subscribe({
          next: (bookingResponse: any) => {
            this.bookings = bookingResponse.bookings;
          },
          error: (err: any) => {
            this.showError(err?.error?.message ||
              err.message || "Error getting my bookings: " + err);
          }
        });
      },
      error: (err: any) => {
        this.showError(err?.error?.message ||
          err.message || "Error getting profile info: "
          + err);
      }
    });
  }

  // Handle error
  showError(msg: string) {
    this.error = msg;
    setTimeout(() => {
      this.error = null;
    }, 5000);
  }

  // Handle logout
  handleLogout(){
    this.api.logout();
    this.router.navigate(['/home']);
  }

  // Handle to edit profile page
  handleEditProfile(){
    this.router.navigate(['/edit-profile']);
  }
}