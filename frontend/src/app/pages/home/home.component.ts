import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { EventService } from '../../services/event.service';
import { EventItem } from '../../models/event';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {

  events: EventItem[] = [];

  loading = true;
  errorMessage = '';

  selectedEvent: EventItem | null = null;

  constructor(private eventService: EventService, private router: Router) {}
  

  ngOnInit(): void {
    this.loadEvents();
  }

  loadEvents(): void {

    this.loading = true;
    this.errorMessage = '';

    this.eventService.getAllEvents().subscribe({

      next: (response) => {
        this.events = response;
        this.loading = false;

        console.log('Events loaded:', response);
      },

      error: (error) => {
        console.error('Error loading events:', error);

        this.errorMessage =
          'Unable to load events. Please try again later.';

        this.loading = false;
      }

    });
  }

  selectEvent(event: EventItem): void {
    this.selectedEvent = event;

    console.log('Selected event:', event);
  }
  bookSeats(event: any): void {

  this.router.navigate(
    ['/seat-selection', event.id],
    {
      state: {
        ticketPrice: event.ticketPrice
      }
    }
  );

}
}