export interface Review {
  id: number;
  roomId: number;
  userId: number
  userName: string;
  rating: number;
  comment: string;
  date: string;
}