import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-paymentsuccess',
  imports: [RouterLink],
  templateUrl: './paymentsuccess.html',
  styleUrl: './paymentsuccess.css',
})
export class Paymentsuccess implements OnInit{

  bookingReferenceNo: string = '';

  constructor(private route:ActivatedRoute){}

  ngOnInit(): void {
    this.bookingReferenceNo = this.route.snapshot.paramMap.get('bookingReferenceNo') || '';
  }
}