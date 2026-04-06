import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth';

@Component({
    selector: 'app-settings',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './settings.html',
    styleUrl: './settings.css',
})
export class SettingsComponent implements OnInit {
    // Verify step
    showVerifyModal = false;
    verifyPassword = '';
    verifyError = '';
    showVerifyPassword = false;

    // Edit step
    isVerified = false;
    saveSuccess = false;
    saveError = '';

    // Editable fields (username is read-only)
    fullName = '';
    username = '';
    email = '';
    phone = '';
    newPassword = '';
    confirmNewPassword = '';
    showNewPassword = false;
    showConfirmNewPassword = false;

    constructor(private authService: AuthService) {
        this.username = (localStorage.getItem('userEmail') || '').trim().toLowerCase();
    }

    ngOnInit(): void {
        if (!this.username) {
            return;
        }

        this.authService.getProfile(this.username).subscribe((profile) => {
            this.fullName = profile.fullName;
            this.email = profile.email;
            this.phone = profile.phone;
        });
    }

    openSettings() {
        this.verifyPassword = '';
        this.verifyError = '';
        this.showVerifyModal = true;
    }

    closeModal() {
        this.showVerifyModal = false;
        this.verifyPassword = '';
        this.verifyError = '';
    }

    toggleVerifyPassword() {
        this.showVerifyPassword = !this.showVerifyPassword;
    }

    toggleNewPassword() {
        this.showNewPassword = !this.showNewPassword;
    }

    toggleConfirmNewPassword() {
        this.showConfirmNewPassword = !this.showConfirmNewPassword;
    }

    verifyAndUnlock() {
        this.verifyError = '';
        this.authService.login(this.username, this.verifyPassword).subscribe({
            next: () => {
                this.isVerified = true;
                this.showVerifyModal = false;
                this.verifyPassword = '';
            },
            error: () => {
                this.verifyError = 'Incorrect password. Please try again.';
            }
        });
    }

    saveChanges() {
        this.saveError = '';
        this.saveSuccess = false;

        if (!this.isVerified) {
            this.saveError = 'Please verify your password before saving changes.';
            return;
        }

        if (this.newPassword && this.newPassword !== this.confirmNewPassword) {
            this.saveError = 'New passwords do not match.';
            return;
        }

        this.authService.updateProfile(this.username, {
            fullName: this.fullName,
            email: this.email,
            phone: this.phone,
            newPassword: this.newPassword || undefined
        }).subscribe({
            next: (profile) => {
                this.fullName = profile.fullName;
                this.email = profile.email;
                this.phone = profile.phone;
                this.newPassword = '';
                this.confirmNewPassword = '';
                this.saveSuccess = true;
            },
            error: () => {
                this.saveError = 'Unable to save changes right now. Please try again.';
            }
        });
    }
}
