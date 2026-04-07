import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService, UserProfile } from '../../services/auth';
import { finalize } from 'rxjs';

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
    isVerifying = false;

    // Edit step
    isVerified = false;
    saveSuccess = false;
    saveError = '';
    showSaveDecisionModal = false;

    // Editable fields (username is read-only)
    fullName = '';
    username = '';
    email = '';
    phone = '';
    newPassword = '';
    confirmNewPassword = '';
    showNewPassword = false;
    showConfirmNewPassword = false;
    private baselineProfile: UserProfile | null = null;

    constructor(private authService: AuthService, private cdr: ChangeDetectorRef) {
        const sessionUsername = localStorage.getItem('userUsername') || localStorage.getItem('userEmail') || '';
        this.username = sessionUsername.trim().toLowerCase();
    }

    private refreshView(): void {
        this.cdr.detectChanges();
    }

    ngOnInit(): void {
        if (!this.username) {
            return;
        }

        this.authService.getProfile(this.username).subscribe((profile) => {
            this.applyProfile(profile);
        });
    }

    private applyProfile(profile: UserProfile) {
        this.fullName = profile.fullName;
        this.email = profile.email;
        this.phone = profile.phone;
        this.baselineProfile = profile;
    }

    private hasUnsavedChanges(): boolean {
        if (!this.baselineProfile) {
            return false;
        }

        return this.fullName !== this.baselineProfile.fullName ||
            this.email !== this.baselineProfile.email ||
            this.phone !== this.baselineProfile.phone ||
            !!this.newPassword;
    }

    openSettings() {
        this.verifyPassword = '';
        this.verifyError = '';
        this.showVerifyModal = true;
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
        if (this.isVerifying) {
            return;
        }

        const password = this.verifyPassword.trim();
        if (!password) {
            return;
        }

        this.verifyError = '';
        this.isVerifying = true;

        this.authService.verifyPassword(this.username, password).pipe(
            finalize(() => {
                this.isVerifying = false;
                this.refreshView();
            })
        ).subscribe({
            next: () => {
                this.isVerified = true;
                this.showVerifyModal = false;
                this.verifyPassword = '';
                this.saveError = '';
                this.verifyError = '';

                this.authService.getProfile(this.username).subscribe({
                    next: (profile) => {
                        this.applyProfile(profile);
                        this.refreshView();
                    },
                    error: () => {
                        this.saveError = 'Could not refresh your saved profile details right now.';
                        this.refreshView();
                    }
                });

                this.refreshView();
            },
            error: () => {
                this.verifyError = 'Incorrect password. Please try again.';
                this.refreshView();
            }
        });
    }

    closeModal() {
        if (this.isVerifying) {
            return;
        }

        this.showVerifyModal = false;
        this.verifyPassword = '';
        this.verifyError = '';
        this.refreshView();
    }

    closeSaveDecisionModal() {
        if (this.isVerifying) {
            return;
        }

        this.showSaveDecisionModal = false;
    }

    saveChanges() {
        this.showSaveDecisionModal = false;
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
                this.applyProfile(profile);
                this.newPassword = '';
                this.confirmNewPassword = '';
                this.saveSuccess = true;
            },
            error: () => {
                this.saveError = 'Unable to save changes right now. Please try again.';
            }
        });
    }

    askSaveOrDiscard() {
        this.saveError = '';
        this.saveSuccess = false;

        if (!this.isVerified) {
            this.saveError = 'Please verify your password before saving changes.';
            return;
        }

        if (!this.hasUnsavedChanges()) {
            this.saveError = 'No changes to save.';
            return;
        }

        this.showSaveDecisionModal = true;
    }

    discardChanges() {
        if (this.baselineProfile) {
            this.fullName = this.baselineProfile.fullName;
            this.email = this.baselineProfile.email;
            this.phone = this.baselineProfile.phone;
        }

        this.newPassword = '';
        this.confirmNewPassword = '';
        this.showSaveDecisionModal = false;
        this.saveError = '';
        this.saveSuccess = false;
    }

}
