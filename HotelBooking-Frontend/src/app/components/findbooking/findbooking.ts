import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../../service/api/api';

@Component({
  selector: 'app-findbooking',
  imports: [CommonModule, FormsModule],
  templateUrl: './findbooking.html',
  styleUrl: './findbooking.css',
})
export class Findbooking {

  constructor(private api: Api) { }

  confirmationCode: string = '';
  bookingDetails: any = null;
  error: any = null;

  handleSearch() {
    if (!this.confirmationCode.trim()) {
      this.showError("Please enter the booking confirmation code.");
      return;
    }
    this.api.getBookingsByReferenceNo(this.confirmationCode).subscribe({
      next: (res) => {
        this.bookingDetails = res.booking;
      },
      error: (err) => {
        this.showError(err?.error?.message || "Error fetching booking details");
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
