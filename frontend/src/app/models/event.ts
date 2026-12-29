export interface EventItem {
  id: number;
  nameOfEvent: string;
  venue: string;
  eventDate: string;
  artist: string;
  ticketPrice: number;

  category?: string;
  description?: string;
}