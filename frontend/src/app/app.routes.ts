import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home.component';
import { SeatSelectionComponent } from './components/seat-selection/seat-selection.component';
import { MyBookingsComponent } from './components/my-bookings/my-bookings.component';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';

export const routes: Routes = [
  {
    path: '',
    component: HomeComponent
  },
  {
  path: 'seat-selection/:eventId',
  component: SeatSelectionComponent
},
{
  path: 'my-bookings',
  component: MyBookingsComponent
},
{
  path: 'login',
  component: LoginComponent
},
{
  path: 'register',
  component: RegisterComponent
},
{
    path: '**',
    redirectTo: ''
  }
];