import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-pagination',
  imports: [CommonModule],
  templateUrl: './pagination.html',
  styleUrl: './pagination.css',
})
export class Pagination {

  @Input() roomPerPage: number = 10; // Number of rooms per page
  @Input() totalRooms: number = 0; // Total number of room
  @Input() currentPage: number = 1; // Current page
  @Output() paginate: EventEmitter<number> = new EventEmitter<number>(); // Emit page

  // Method to paginate the page numbers
  get pageNumber(): number[] {
    const pageCount = Math.ceil(this.totalRooms / this.roomPerPage);
    return Array.from({ length: pageCount }, (_, i) => i + 1);
  }

  // Method to handel page change
  onPageChange(pageNumber: number): void {
    this.paginate.emit(pageNumber); // Emit the page number to parent componet
  }

}
