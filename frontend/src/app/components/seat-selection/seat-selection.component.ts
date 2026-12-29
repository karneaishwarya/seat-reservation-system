
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { forkJoin } from 'rxjs';

import { Seat } from '../../models/seat.model';
import { SeatService } from '../../services/seat.service';

@Component({
  selector: 'app-seat-selection',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './seat-selection.component.html',
  styleUrl: './seat-selection.component.css'
})
export class SeatSelectionComponent implements OnInit {

  eventId!: number;

  ticketPrice = 0;

  seats: Seat[] = [];

  selectedSeats: Seat[] = [];

  loading = false;

  errorMessage = '';

bookingLoading = false;

bookingSuccessMessage = '';

bookingErrorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private seatService: SeatService,
    private location: Location
  ) {}

  ngOnInit(): void {

    // Get ticket price from navigation state
    const navigationState = this.location.getState() as {
      ticketPrice?: number
    };

    this.ticketPrice = Number(
      navigationState.ticketPrice ?? 0
    );

    // Get event ID from URL
    this.route.paramMap.subscribe(params => {

      this.eventId = Number(params.get('eventId'));

      this.selectedSeats = [];

      this.loadSeats();

    });

  }

  // Fetch seats from Spring Boot
  loadSeats(): void {

    this.loading = true;

    this.errorMessage = '';

    this.seatService.getSeatsByEvent(this.eventId)
      .subscribe({

        next: (response) => {

          this.seats = response;

          this.loading = false;

          console.log('Seats received:', this.seats);

        },

        error: (error) => {

          console.error('Error fetching seats:', error);

          this.errorMessage =
            'Unable to load seats. Please try again.';

          this.loading = false;

        }

      });

  }

  // Select or deselect seat
  selectSeat(seat: Seat): void {

    if (seat.status !== 'AVAILABLE') {
      return;
    }

    const existingSeat = this.selectedSeats.find(
      s => s.id === seat.id
    );

    if (existingSeat) {

      // Deselect seat
      this.selectedSeats = this.selectedSeats.filter(
        s => s.id !== seat.id
      );

    } else {

      // Maximum two seats allowed
      if (this.selectedSeats.length >= 2) {

        alert('You can select maximum 2 seats.');

        return;

      }

      // Select seat
      this.selectedSeats = [
        ...this.selectedSeats,
        seat
      ];

    }

  }

  // Check whether seat is selected
  isSeatSelected(seat: Seat): boolean {

    return this.selectedSeats.some(
      s => s.id === seat.id
    );

  }

  // Calculate total amount
  getTotalAmount(): number {

    return this.selectedSeats.length * this.ticketPrice;

  }

  // Prepare booking request

proceedToBooking() {

  if (this.selectedSeats.length === 0) {
    return;
  }

  this.bookingLoading = true;

  this.bookingErrorMessage = '';
  this.bookingSuccessMessage = '';

  const idempotencyKey = crypto.randomUUID();

  const seatIds = this.selectedSeats.map(
    seat => seat.id
  );

  this.seatService.reserveMultipleSeats(
  this.eventId,
  seatIds,
  idempotencyKey
).subscribe({

    next: (response: any) => {

      this.bookingLoading = false;

      // Update booked seat status immediately
      this.seats = this.seats.map(seat => {

        if (seatIds.includes(seat.id)) {
          return {
            ...seat,
            status: 'BOOKED'
          };
        }

        return seat;

      });

      // Clear selected seats
      this.selectedSeats = [];

      this.bookingSuccessMessage =
        'Seats booked successfully!';

      console.log('Booking response:', response);

    },

    error: (error) => {

      this.bookingLoading = false;

      if (error.status === 409) {
        this.bookingErrorMessage =
          'One or more seats are already booked. Please select different seats.';
      } else {
        this.bookingErrorMessage =
          error.error?.message ||
          'Booking failed. Please try again.';
      }

    }

  });

}
  getSelectedSeatNumbers(): string {
  return this.selectedSeats.length > 0
    ? this.selectedSeats.map(seat => seat.seatNumber).join(', ')
    : 'None';
  }

}
