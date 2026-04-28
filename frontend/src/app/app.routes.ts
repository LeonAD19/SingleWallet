import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login';
import { RegisterComponent } from './pages/register/register';
import { ForgotPasswordComponent } from './pages/forgot-password/forgot-password';
import { ResetPasswordComponent } from './pages/reset-password/reset-password';
import { ForgotUsernameComponent } from './pages/forgot-username/forgot-username';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { AccountsComponent } from './pages/accounts/accounts';
import { TransactionsComponent } from './pages/transactions/transactions';
import { TransferComponent } from './pages/transfers/transfers';
import { RecurringComponent } from './pages/recurring/recurring';
import { SettingsComponent } from './pages/settings/settings';
import { AssistantComponent } from './pages/assistant/assistant';
import { NavbarComponent } from './components/navbar/navbar';
import { authGuard } from './guards/auth-guard';
import { walletDataResolver } from './resolvers/wallet-data.resolver';

export const routes: Routes = [
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },
    { path: 'forgot-password', component: ForgotPasswordComponent },
    { path: 'reset-password', component: ResetPasswordComponent },
    { path: 'forgot-username', component: ForgotUsernameComponent },
    {
        path:'',
        component: NavbarComponent,
        canActivate: [authGuard],
        children:[
            { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
            { path: 'dashboard', component: DashboardComponent, resolve: { walletData: walletDataResolver }},
            { path: 'accounts', component: AccountsComponent},
            { path: 'transactions', component: TransactionsComponent, resolve: { walletData: walletDataResolver }},
            { path: 'transfer', component: TransferComponent},
            { path: 'recurring', component: RecurringComponent},
            { path: 'settings', component: SettingsComponent},
            { path: 'assistant', component: AssistantComponent},
        ]
    },
    { path: '**', redirectTo: 'login' }
];
