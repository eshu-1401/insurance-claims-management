
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from './auth.service';
import { Claim, ClaimHistory } from './claim.service';

export interface OfficerWorkload {
  officerId: number;
  officerName: string;
  totalAssigned: number;
  activeClaims: number;
  settledClaims: number;
  rejectedClaims: number;
}

export interface Dashboard {
  totalClaims: number;
  submittedClaims: number;
  underReviewClaims: number;
  informationRequiredClaims: number;
  approvedClaims: number;
  rejectedClaims: number;
  settledClaims: number;
  outstandingClaims: number;
  unassignedClaims: number;
  outstandingLiability: Record<string, number>;
  settledAmounts: Record<string, number>;
  officerWorkload: OfficerWorkload[];
}

@Injectable({
  providedIn: 'root'
})
export class OfficerService {

  private http = inject(HttpClient);
  private auth = inject(AuthService);

  private base = '/api/officer/claims';

  getDashboard() {
    return this.http.get<Dashboard>(
      '/api/officer/dashboard',
      { headers: this.auth.getHeaders() }
    );
  }

  getAllClaims() {
    return this.http.get<Claim[]>(
      this.base,
      { headers: this.auth.getHeaders() }
    );
  }

  assignClaim(id: number) {
    return this.http.patch<Claim>(
      `${this.base}/${id}/assign`,
      {},
      { headers: this.auth.getHeaders() }
    );
  }

  performAction(
    id: number,
    action: string,
    remarks: string,
    approvedAmount?: number
  ) {
    return this.http.patch<Claim>(
      `${this.base}/${id}/${action}`,
      { remarks, approvedAmount },
      { headers: this.auth.getHeaders() }
    );
  }

  getHistory(id: number) {
    return this.http.get<ClaimHistory[]>(
      `${this.base}/${id}/history`,
      { headers: this.auth.getHeaders() }
    );
  }
}
