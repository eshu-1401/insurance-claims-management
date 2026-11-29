
import {
  Component,
  OnInit,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  ClaimService,
  Claim,
  ClaimRequest,
  ClaimHistory
} from '../services/claim.service';

@Component({
  selector: 'app-customer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './customer.html',
  styleUrl: './customer.css'
})
export class Customer implements OnInit {

  private claimService = inject(ClaimService);

  claims: Claim[] = [];
  history: ClaimHistory[] = [];

  selectedClaim: Claim | null = null;

  showForm = false;
  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';
  remarks = '';

  today = new Date().toISOString().split('T')[0];

  form: ClaimRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadClaims();
  }

  emptyForm(): ClaimRequest {
    return {
      policyNumber: '',
      claimType: 'MOTOR',
      description: '',
      incidentDate: '',
      claimAmount: 0,
      currency: 'INR',
      market: 'India'
    };
  }

  get activeClaims(): number {
    return this.claims.filter(
      c => c.status !== 'SETTLED'
        && c.status !== 'REJECTED'
    ).length;
  }

  get closedClaims(): number {
    return this.claims.length - this.activeClaims;
  }

  loadClaims(): void {

    this.loading = true;

    this.claimService.getMyClaims().subscribe({

      next: claims => {
        this.claims = claims;
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'Unable to load claims.';
      }
    });
  }

  toggleForm(): void {
    this.showForm = !this.showForm;
    this.errorMessage = '';
    this.successMessage = '';
  }

  submitClaim(): void {

    this.errorMessage = '';
    this.successMessage = '';

    if (!this.form.policyNumber.trim()
        || !this.form.description.trim()
        || !this.form.incidentDate
        || !this.form.market.trim()
        || this.form.claimAmount <= 0) {

      this.errorMessage =
        'Please enter all required claim details.';
      return;
    }

    if (this.form.incidentDate > this.today) {
      this.errorMessage =
        'Incident date cannot be in the future.';
      return;
    }

    this.saving = true;

    this.claimService.submitClaim(this.form)
      .subscribe({

        next: claim => {
          this.saving = false;
          this.successMessage =
            `Claim #${claim.id} submitted successfully.`;

          this.form = this.emptyForm();
          this.showForm = false;
          this.loadClaims();
        },

        error: error => {
          this.saving = false;

          this.errorMessage =
            error.status === 400
              ? 'Invalid claim details. Please check your inputs.'
              : 'Unable to submit claim.';
        }
      });
  }

  viewClaim(claim: Claim): void {

    this.selectedClaim = claim;
    this.history = [];
    this.remarks = '';
    this.errorMessage = '';
    this.successMessage = '';

    this.claimService.getHistory(claim.id)
      .subscribe({

        next: history => {
          if (this.selectedClaim?.id === claim.id) {
            this.history = history;
          }
        },

        error: () => {
          this.errorMessage =
            'Unable to load claim history.';
        }
      });
  }

  closeDetails(): void {
    this.selectedClaim = null;
    this.history = [];
    this.remarks = '';
  }

  provideInformation(): void {

    if (!this.selectedClaim || !this.remarks.trim()) {
      this.errorMessage =
        'Please enter the requested information.';
      return;
    }

    const id = this.selectedClaim.id;

    this.saving = true;
    this.errorMessage = '';

    this.claimService.provideInformation(
      id,
      this.remarks
    ).subscribe({

      next: claim => {
        this.saving = false;
        this.viewClaim(claim);
        this.successMessage =
          'Information submitted successfully.';
        this.loadClaims();
      },

      error: () => {
        this.saving = false;
        this.errorMessage =
          'Unable to submit information.';
      }
    });
  }
}
