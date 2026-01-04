import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Register } from './components/register/register';
import { Profile } from './components/profile/profile';
import { Guard } from './service/guard/guard';
import { Editprofile } from './components/editprofile/editprofile';
import { Home } from './components/home/home';
import { Rooms } from './components/rooms/rooms';
import { Roomdetails } from './components/roomdetails/roomdetails';
import { Findbooking } from './components/findbooking/findbooking';
import { Paymentpage } from './components/payment/paymentpage/paymentpage';
import { Paymentsuccess } from './components/payment/paymentsuccess/paymentsuccess';
import { Paymentfailure } from './components/payment/paymentfailure/paymentfailure';
import { Adminhome } from './components/admin/adminhome/adminhome';
import { Manageroom } from './components/admin/manageroom/manageroom';
import { Editroom } from './components/admin/editroom/editroom';
import { Addroom } from './components/admin/addroom/addroom';
import { Managebookings } from './components/admin/managebookings/managebookings';
import { Updatebookings } from './components/admin/updatebookings/updatebookings';
import { Adminregistor } from './components/admin/adminregistor/adminregistor';

export const routes: Routes = [
    { path: "", redirectTo: "/home", pathMatch: "full" },

    { path: "login", component: Login },
    { path: "register", component: Register },
    { path: "home", component: Home },

    { path: "rooms", component: Rooms },
    { path: "room-details/:id", component: Roomdetails, canActivate: [Guard] },
    { path: "find-booking", component: Findbooking,  canActivate: [Guard]},

    { path: "profile", component: Profile, canActivate: [Guard] },
    { path: "edit-profile", component: Editprofile, canActivate: [Guard] },

    { path: "payment/:bookingReferenceNo/:amount", component: Paymentpage, canActivate: [Guard] },
    { path: "payment-success/:bookingReferenceNo", component: Paymentsuccess, canActivate: [Guard] },
    { path: "payment-failure/:bookingReferenceNo", component: Paymentfailure, canActivate: [Guard] },

    { path: "admin", component: Adminhome, canActivate: [Guard], data:{requiredAdmin: true} },
    { path: "admin/manage-room", component: Manageroom, canActivate: [Guard], data:{requiredAdmin: true} },
    { path: "admin/add-room", component: Addroom, canActivate: [Guard], data:{requiredAdmin: true} },
    { path: "admin/edit-room/:id", component: Editroom, canActivate: [Guard], data:{requiredAdmin: true} },
    
    { path: "admin/manage-bookings", component: Managebookings, canActivate: [Guard], data:{requiredAdmin: true} },
    { path: "admin/edit-booking/:bookingCode", component: Updatebookings, canActivate: [Guard], data:{requiredAdmin: true} },
    
    { path: "admin/register", component: Adminregistor, canActivate: [Guard], data:{requiredAdmin: true} },

];