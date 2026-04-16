import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import { RoomList } from './components/room-list/room-list';
import { MyBookings } from './components/my-bookings/my-bookings';
import { authGuard } from './guards/auth-guard';
import { RoomDetail } from './components/room-detail/room-detail';
import { Register } from './components/register/register';
import { ProfileComponent } from './components/profile/profile';
import { CreateRoomComponent } from './components/create-room/create-room';

export const routes: Routes = [
  
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: '', redirectTo: 'rooms', pathMatch: 'full' },
  { path: 'rooms', component: RoomList },
  { path: 'rooms/create', component: CreateRoomComponent },
  { path: 'rooms/:id', component: RoomDetail },
  { path: 'bookings/my', component: MyBookings, canActivate: [authGuard] },
  { path: 'profile', component: ProfileComponent }
];