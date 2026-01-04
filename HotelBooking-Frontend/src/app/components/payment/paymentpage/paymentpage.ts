import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { loadStripe, Stripe, StripeCardElement, StripeElements } from '@stripe/stripe-js';
import { Api } from '../../../service/api/api';
import { ActivatedRoute, Router } from '@angular/router';
import { flatMap } from 'rxjs';


@Component({
  selector: 'app-paymentpage',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './paymentpage.html',
  styleUrl: './paymentpage.css',
})
export class Paymentpage implements OnInit {

  stripe: Stripe | null = null;
  elements: StripeElements | null = null;
  cardElements: StripeCardElement | null = null;

  clientSecret: any = null; // unique transaction id for every transaction
  error: any = null;
  processing: boolean = false;

  bookingReferenceNo: string | null = null;
  amount: number | null = null;

  constructor(private api: Api, private route: ActivatedRoute, private router: Router) { }

  async ngOnInit() {
    this.bookingReferenceNo = this.route.snapshot.paramMap.get("bookingReferenceNo");
    this.amount = parseFloat(this.route.snapshot.paramMap.get("amount") || "0");

    // load and initialize the strip.js
    this.stripe = await loadStripe("pk_test_51SZA9kCn8A9b6L8nJm3N54Iwxeiz4V2zRAN8tMA3OxGkE28AkVU5Py7qq6KgcqZWQOmKWbCeYz4Qq9q28ZugO8mO00QyUGEkEO");

    if (this.stripe) {
      this.elements = this.stripe.elements();
      this.cardElements = this.elements.create("card");
      this.cardElements.mount('#card-element');
    }
    // fetch transaction unique id
    this.fetchClientSecret();
  }

  fetchClientSecret(): void {
    const paymentData = {
      bookingReferenceNo: this.bookingReferenceNo,
      amount: this.amount
    }

    this.api.proceedForPayment(paymentData).subscribe({
      next: (res: any) => {
        this.clientSecret = res.transactionId;
      },
      error: (err) => {
        this.showError(err?.error?.message || "Failed to fetch transaction unique secrete");
      }
    });
  }

  showError(msg: string) {
    this.error = msg;
    setTimeout(() => {
      this.error = null;
    }, 5000);
  }

  // This is the method to call when a user click on pay now after he has filled his card details
  async handleSubmit(event: Event) {
    event.preventDefault();

    if (!this.stripe || !this.elements || !this.clientSecret || this.processing) {
      this.showError("Please fill in your card details properly");
      return;
    }
    
    this.processing = true;

    const {error, paymentIntent} = await this.stripe.confirmCardPayment(
      this.clientSecret, {
        payment_method:{
          card: this.cardElements!,
        }
      }
    )

    if (paymentIntent && paymentIntent.status === 'succeeded') {
      this.processing = false;
      this.handleUpdateBookingPayment('succeeded', paymentIntent.id); // update the boking status in the backend and send email to the user of the status
      this.router.navigate([`/payment-success/${this.bookingReferenceNo}`])
    }
    else if(error){
      this.processing = false;
      this.handleUpdateBookingPayment("failed", '', error.message);
      this.showError(error?.message || "Payment Error") // update the boking status in the backend and send email to the user of the status
    }
    else{
      this.showError("Unable to process transaction at the moment. Please try again")
    }
  }
  
  handleUpdateBookingPayment(
    paymentStatus: string,
    transactionId: string = '',
    failureReason: string = ''
  ) {
    console.log('INSIDE handlePaymentStatus()');
    if (!this.bookingReferenceNo || !this.amount) return;

    console.log('BOOKING REFERENCE: ' + this.bookingReferenceNo);
    console.log('BOOKING AMOUNT IS: ' + this.amount);

    console.log('Payment status is: ' + paymentStatus);
    console.log('transactionId IS: ' + transactionId);
    console.log('failureReason IS: ' + failureReason);

    const paymentData = {
      bookingReferenceNo: this.bookingReferenceNo,
      amount: this.amount,
      transactionId,
      success: paymentStatus === 'succeeded',
      failureReason,
    };

    this.api.updateBookingPayment(paymentData).subscribe({
      next: (res: any) => {
        console.log(res);
      },
      error: (err) => {
        this.showError(
          err?.error?.message || err?.message || 'Error updating payment status'
        );
        console.error(err);
      },
    });
  }
}