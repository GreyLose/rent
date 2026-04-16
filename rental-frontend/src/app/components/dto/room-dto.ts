import { Review } from './review-dto';

export interface Room {
  id: number;
  name: string;
  city: string;
  address?: string;       
  price: number;            
  status: string;            
  rating?: number;           
  photos: string[];         
  area?: number;              
  description?: string;     
  ownerName?: string;       
  amenities?: string[];       
  reviews?: Review[];         
}