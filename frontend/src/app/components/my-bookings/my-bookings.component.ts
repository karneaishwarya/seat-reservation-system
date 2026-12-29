
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { SeatService } from '../../services/seat.service';
import { Reservation } from '../../models/reservation.model';

@Component({
  selector: 'app-my-bookings',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './my-bookings.component.html',
  styleUrl: './my-bookings.component.css'
})
export class MyBookingsComponent implements OnInit {

  bookings: Reservation[] = [];

  loading = false;
  errorMessage = '';

  constructor(private seatService: SeatService) {}

  ngOnInit(): void {
    this.loadBookings();
  }

  loadBookings(): void {

    this.loading = true;
    this.errorMessage = '';

    this.seatService.getMyBookings().subscribe({

      next: (response) => {
        this.bookings = response;
        this.loading = false;
      },

      error: (error) => {
        console.error('Unable to fetch bookings:', error);

        this.errorMessage =
          error.error?.message || 'Unable to load your bookings.';

        this.loading = false;
      }

    });
  }
}
