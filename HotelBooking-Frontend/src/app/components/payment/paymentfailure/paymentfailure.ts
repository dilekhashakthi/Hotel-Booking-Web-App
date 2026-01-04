import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-paymentfailure',
  imports: [RouterLink],
  templateUrl: './paymentfailure.html',
  styleUrl: './paymentfailure.css',
})
export class Paymentfailure implements OnInit{
  bookingReferenceNo: string = '';

  constructor(private route:ActivatedRoute){}

  ngOnInit(): void {
    this.bookingReferenceNo = this.route.snapshot.paramMap.get('bookingReferenceNo') || '';
  }
}
