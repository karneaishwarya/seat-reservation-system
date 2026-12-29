import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Seat } from '../models/seat.model';
import { Reservation } from '../models/reservation.model';

@Injectable({
  providedIn: 'root'
})
export class SeatService {

  private apiUrl = 'http://localhost:8080/api/events';

  constructor(private http: HttpClient) {}

  getSeatsByEvent(eventId: number): Observable<Seat[]> {

    return this.http.get<Seat[]>(
      `${this.apiUrl}/${eventId}/seats`
    );

  }
  
bookSeats(
  eventId: number,
  seatId: number,
  userId: number,
  idempotencyKey: string
): Observable<any> {

  const request = {
    userId: userId,
    seatId: seatId
  };

  const headers = {
    'Idempotency-Key': idempotencyKey
  };

  return this.http.post<any>(
    `${this.apiUrl}/events/${eventId}/reservations`,
    request,
    { headers }
  );
}
reserveMultipleSeats(
  eventId: number,
  seatIds: number[],
  idempotencyKey: string
) {
  return this.http.post(
    `${this.apiUrl}/events/${eventId}/reservations/bulk`,
    { seatIds },
    {
      headers: {
        'Idempotency-Key': idempotencyKey
      }
    }
  );
}
getMyBookings(): Observable<Reservation[]> {

  return this.http.get<Reservation[]>(
    'http://localhost:8080/api/reservations/my-bookings'
  );

}
}