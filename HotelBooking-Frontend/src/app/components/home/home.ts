import { Component } from '@angular/core';
import { Roomsearch } from '../roomsearch/roomsearch';
import { Roomresult } from '../roomresult/roomresult';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-home',
  imports: [CommonModule, Roomsearch, Roomresult],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  searchResults: any[] =[]; // store the result of searched room

  // handle the result comming from the roomsearch component
  handleSearchResult(result: any[]){
    this.searchResults = result;
  }
}
