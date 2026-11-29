
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from './auth.service';

export interface ClaimRequest {
  policyNumber: string;
  claimType: string;
  description: string;
  incidentDate: string;
  claimAmount: number;
  currency: string;
  market: string;
}

export interface Claim {
  id: number;
  claimantName: string;
  officerName: string | null;
  policyNumber: string;
  claimType: string;
  status: string;
  description: string;
  incidentDate: string;
  claimAmount: number;
  approvedAmount: number | null;
  currency: string;
  market: string;
  createdAt: string;
  updatedAt: string;
}

export interface ClaimHistory {
  id: number;
  oldStatus: string | null;
  newStatus: string;
  remarks: string;
  changedBy: string;
  changedAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class ClaimService {

  private http = inject(HttpClient);
  private auth = inject(AuthService);

  getMyClaims() {
    return this.http.get<Claim[]>(
      '/api/claims/my',
      { headers: this.auth.getHeaders() }
    );
  }

  submitClaim(request: ClaimRequest) {
    return this.http.post<Claim>(
      '/api/claims',
      request,
      { headers: this.auth.getHeaders() }
    );
  }

  getClaim(id: number) {
    return this.http.get<Claim>(
      `/api/claims/${id}`,
      { headers: this.auth.getHeaders() }
    );
  }

  getHistory(id: number) {
    return this.http.get<ClaimHistory[]>(
      `/api/claims/${id}/history`,
      { headers: this.auth.getHeaders() }
    );
  }

  provideInformation(id: number, remarks: string) {
    return this.http.patch<Claim>(
      `/api/claims/${id}/provide-info`,
      { remarks },
      { headers: this.auth.getHeaders() }
    );
  }
}
