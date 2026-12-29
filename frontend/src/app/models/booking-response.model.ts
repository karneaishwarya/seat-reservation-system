export interface BookingResponse {

  bookingBatchId: number;

  reservations: {
    id: number;
    seatId: number;
    status: string;
  }[];
}