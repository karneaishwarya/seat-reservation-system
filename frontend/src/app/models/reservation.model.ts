export interface Reservation {
  id: number;
  userId: number;
  status: string;
  createdAt: string;
  expiresAt?: string;

  seat: {
    id: number;
    seatNumber: string;
  };
}