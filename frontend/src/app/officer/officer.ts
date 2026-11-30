
import {
  Component,
  OnInit,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  OfficerService,
  Dashboard
} from '../services/officer.service';

import {
  Claim,
  ClaimHistory
} from '../services/claim.service';

import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-officer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './officer.html',
  styleUrl: './officer.css'
})
export class Officer implements OnInit {

  private officerService = inject(OfficerService);
  private auth = inject(AuthService);

  dashboard: Dashboard | null = null;

  claims: Claim[] = [];
  history: ClaimHistory[] = [];

  selectedClaim: Claim | null = null;

  statusFilter = 'ALL';
  searchText = '';

  action = '';
  remarks = '';
  approvedAmount: number | null = null;

  saving = false;
  errorMessage = '';
  successMessage = '';

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {

    this.officerService.getDashboard().subscribe({
      next: data => {
        this.dashboard = data;
      },
      error: () => {
        this.errorMessage = 'Unable to load dashboard.';
      }
    });

    this.officerService.getAllClaims().subscribe({
      next: claims => {
        this.claims = claims;
      },
      error: () => {
        this.errorMessage = 'Unable to load claims.';
      }
    });
  }

  get filteredClaims(): Claim[] {

    const search = this.searchText.toLowerCase().trim();

    return this.claims.filter(claim => {

      const statusMatches =
        this.statusFilter === 'ALL'
        || claim.status === this.statusFilter;

      const searchMatches =
        claim.policyNumber.toLowerCase().includes(search)
        || claim.claimantName.toLowerCase().includes(search)
        || String(claim.id).includes(search);

      return statusMatches && searchMatches;
    });
  }

  viewClaim(claim: Claim): void {

    this.selectedClaim = claim;
    this.history = [];
    this.action = '';
    this.remarks = '';
    this.approvedAmount = null;
    this.errorMessage = '';
    this.successMessage = '';

    this.officerService.getHistory(claim.id).subscribe({
      next: history => {
        if (this.selectedClaim?.id === claim.id) {
          this.history = history;
        }
      },
      error: () => {
        this.errorMessage = 'Unable to load claim history.';
      }
    });
  }

  closeDetails(): void {
    this.selectedClaim = null;
    this.history = [];
    this.action = '';
    this.remarks = '';
  }

  assignClaim(): void {

    if (!this.selectedClaim || this.saving) {
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    this.officerService.assignClaim(
      this.selectedClaim.id
    ).subscribe({

      next: claim => {
        this.saving = false;
        this.viewClaim(claim);
        this.successMessage =
          'Claim assigned successfully.';
        this.loadData();
      },

      error: error => {
        this.handleError(error);
      }
    });
  }

  chooseAction(action: string): void {
    this.action = action;
    this.remarks = '';
    this.approvedAmount = null;
    this.errorMessage = '';
    this.successMessage = '';
  }

  submitAction(): void {

    if (!this.selectedClaim || this.saving || !this.action) {
      return;
    }

    if (!this.remarks.trim()) {
      this.errorMessage = 'Remarks are required.';
      return;
    }

    if (this.action === 'approve') {

      if (this.approvedAmount === null
          || this.approvedAmount <= 0
          || this.approvedAmount >
             this.selectedClaim.claimAmount) {

        this.errorMessage =
          'Approved amount must be positive and cannot exceed the claimed amount.';

        return;
      }
    }

    const amount = this.action === 'approve'
      ? this.approvedAmount ?? undefined
      : undefined;

    this.saving = true;
    this.errorMessage = '';

    this.officerService.performAction(
      this.selectedClaim.id,
      this.action,
      this.remarks,
      amount
    ).subscribe({

      next: claim => {
        this.saving = false;
        this.viewClaim(claim);
        this.successMessage =
          'Claim updated successfully.';
        this.loadData();
      },

      error: error => {
        this.handleError(error);
      }
    });
  }

  private handleError(error: any): void {

    this.saving = false;

    if (error.status === 403) {
      this.errorMessage =
        'You do not have permission for this operation.';
    } else if (error.status === 409) {
      this.errorMessage =
        'Claim status has changed or this action is not allowed. Refresh the claims list.';
    } else if (error.status === 400) {
      this.errorMessage =
        'Invalid details. Please check the entered values.';
    } else {
      this.errorMessage =
        'Unable to complete the operation.';
    }
  }
}
