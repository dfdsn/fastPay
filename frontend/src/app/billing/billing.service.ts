import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { AuthService } from '../auth/auth.service';

export type PlanCode = 'INICIAL' | 'PRO' | 'PREMIUM';
export type ConditionStatus = 'VIGENTE' | 'FUTURA' | 'ENCERRADA' | 'CANCELADA';

/** Valores como texto decimal: mensalidade com 2 casas ("100.00"), comissão com 4 ("1.0000"). */
export interface PlanVersion {
  id: string;
  monthlyFee: string;
  commissionPercent: string;
  effectiveFrom: string;
  until: string | null;
  status: ConditionStatus;
  initial: boolean;
  createdAt: string;
  canceledAt: string | null;
  cancelReason: string | null;
  cancelable: boolean;
}

export interface PlanTable {
  plan: PlanCode;
  label: string;
  current: PlanVersion | null;
  versions: PlanVersion[];
}

export interface PlansView {
  today: string;
  plans: PlanTable[];
}

/** {@code reason} e {@code cancelReason} só chegam para o admin fastPay. */
export interface Condition {
  id: string;
  plan: PlanCode;
  planLabel: string;
  monthlyFee: string;
  commissionPercent: string;
  negotiated: boolean;
  reason: string | null;
  effectiveFrom: string;
  until: string | null;
  status: ConditionStatus;
  createdAt: string;
  canceledAt: string | null;
  cancelReason: string | null;
  cancelable: boolean;
}

export interface UnitConditions {
  establishmentId: string;
  establishmentName: string;
  today: string;
  current: Condition | null;
  conditions: Condition[];
}

export interface ConditionDraft {
  plan: PlanCode;
  negotiated: boolean;
  monthlyFee: string | null;
  commissionPercent: string | null;
  reason: string | null;
  effectiveFrom: string;
}

export const PLAN_LABELS: Record<PlanCode, string> = {
  INICIAL: 'Inicial',
  PRO: 'Pro',
  PREMIUM: 'Premium',
};

export const STATUS_LABELS: Record<ConditionStatus, string> = {
  VIGENTE: 'Vigente',
  FUTURA: 'Agendada',
  ENCERRADA: 'Encerrada',
  CANCELADA: 'Cancelada',
};

/** "1234.50" → "R$ 1.234,50". */
export function money(value: string): string {
  return Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

/** "0.6000" → "0,6%" (sem zeros à direita). */
export function percent(value: string): string {
  return `${Number(value).toLocaleString('pt-BR', { maximumFractionDigits: 4 })}%`;
}

/** "2026-12-02" → "02/12/2026", sem passar por fuso. */
export function day(value: string): string {
  const [y, m, d] = value.split('-');
  return `${d}/${m}/${y}`;
}

/** Planos e condições comerciais (H38, FR-49). Autorização sempre no servidor. */
@Injectable({ providedIn: 'root' })
export class BillingService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  plans(): Observable<PlansView> {
    return this.http.get<PlansView>('/api/v1/billing/plans');
  }

  publishVersion(
    plan: PlanCode,
    version: { monthlyFee: string; commissionPercent: string; effectiveFrom: string },
  ): Observable<PlanTable> {
    return this.auth.withCsrf(() =>
      this.http.post<PlanTable>(`/api/v1/billing/plans/${plan}/versions`, version),
    );
  }

  cancelVersion(id: string, reason: string): Observable<PlanTable> {
    return this.auth.withCsrf(() =>
      this.http.post<PlanTable>(`/api/v1/billing/plans/versions/${id}/cancel`, { reason }),
    );
  }

  unitConditions(establishmentId: string): Observable<UnitConditions> {
    return this.http.get<UnitConditions>(`/api/v1/billing/establishments/${establishmentId}/conditions`);
  }

  assign(establishmentId: string, draft: ConditionDraft): Observable<UnitConditions> {
    return this.auth.withCsrf(() =>
      this.http.post<UnitConditions>(
        `/api/v1/billing/establishments/${establishmentId}/conditions`,
        draft,
      ),
    );
  }

  cancelCondition(establishmentId: string, id: string, reason: string): Observable<UnitConditions> {
    return this.auth.withCsrf(() =>
      this.http.post<UnitConditions>(
        `/api/v1/billing/establishments/${establishmentId}/conditions/${id}/cancel`,
        { reason },
      ),
    );
  }

  /** Condições da unidade escolhida, para o dono. */
  ownConditions(): Observable<UnitConditions> {
    return this.http.get<UnitConditions>('/api/v1/establishment/commercial-conditions');
  }
}
