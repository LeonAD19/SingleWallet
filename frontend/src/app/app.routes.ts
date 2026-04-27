import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login';
import { RegisterComponent } from './pages/register/register';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { AccountsComponent } from './pages/accounts/accounts';
import { TransactionsComponent } from './pages/transactions/transactions';
import { TransferComponent } from './pages/transfers/transfers';
import { RecurringComponent } from './pages/recurring/recurring';
import { SettingsComponent } from './pages/settings/settings';
import { AssistantComponent } from './pages/assistant/assistant';
import { NavbarComponent } from './components/navbar/navbar';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },
    {
        path:'',
        component: NavbarComponent,
        canActivate: [authGuard],
        children:[
            { path: 'dashboard', component: DashboardComponent},
            { path: 'accounts', component: AccountsComponent},
            { path: 'transactions', component: TransactionsComponent},
            { path: 'transfer', component: TransferComponent},
            { path: 'recurring', component: RecurringComponent},
            { path: 'settings', component: SettingsComponent},
            { path: 'assistant', component: AssistantComponent},
        ]
    }
];
