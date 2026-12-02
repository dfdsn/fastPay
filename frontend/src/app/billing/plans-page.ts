import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { RouterLink } from '@angular/router';

import { failureMessage, problemCode } from '../session/unit-context.service';
import {
  BillingService,
  PLAN_LABELS,
  PlanCode,
  PlanTable,
  PlanVersion,
  PlansView,
  STATUS_LABELS,
  day,
  money,
  percent,
} from './billing.service';

type State = 'loading' | 'ready' | 'forbidden' | 'signed-out' | 'error';

/**
 * Tabela de planos da plataforma, na área do admin fastPay (H38, FR-49): versão vigente e histórico de cada
 * plano; nova versão só com início a partir de amanhã; cancelamento, com motivo, da versão que ainda não começou.
 * Condições já gravadas nos estabelecimentos não mudam.
 */
@Component({
  selector: 'fp-plans-page',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  template: `
    <p><a routerLink="/admin/estabelecimentos">Voltar aos estabelecimentos</a></p>
    <h1>Planos</h1>
    @switch (state()) {
      @case ('forbidden') {
        <p role="alert">Esta área é exclusiva da equipe fastPay.</p>
      }
      @case ('signed-out') {
        <p role="alert">Sua sessão não está ativa. Entre novamente.</p>
      }
      @case ('loading') {
        <div role="status"><p>Carregando…</p></div>
      }
      @case ('error') {
        <p role="alert">Não foi possível carregar. Verifique sua conexão e tente novamente.</p>
        <button mat-stroked-button type="button" (click)="load()">Tentar novamente</button>
      }
      @case ('ready') {
        <div role="status" aria-live="polite">
          @if (notice(); as message) {
            <p>{{ message }}</p>
          }
        </div>
        <p class="hint">
          Todos os planos têm as mesmas funções. Uma versão nova vale só para condições que começarem a
          partir da data dela; as condições já gravadas nos estabelecimentos não mudam.
        </p>
        @for (table of data()?.plans ?? []; track table.plan) {
          <mat-card appearance="outlined">
            <mat-card-header>
              <mat-card-title><h2>{{ table.label }}</h2></mat-card-title>
            </mat-card-header>
            <mat-card-content>
              @if (table.current; as current) {
                <p class="name">
                  Vigente: {{ money(current.monthlyFee) }} por mês e
                  {{ percent(current.commissionPercent) }} de comissão
                </p>
              }
              <ul class="items" [attr.aria-label]="'Versões do plano ' + table.label">
                @for (version of table.versions; track version.id) {
                  <li>
                    {{ statusLabel(version) }}: {{ money(version.monthlyFee) }} e
                    {{ percent(version.commissionPercent) }}, {{ period(version) }}
                    @if (version.cancelReason) {
                      (motivo: {{ version.cancelReason }})
                    }
                    @if (version.cancelable) {
                      @if (cancelling() === version.id) {
                        <mat-form-field appearance="outline">
                          <mat-label>Motivo do cancelamento</mat-label>
                          <input matInput [formControl]="cancelReason" maxlength="300" />
                        </mat-form-field>
                        <button mat-flat-button type="button" [disabled]="busy()" (click)="cancel(version)">
                          Confirmar cancelamento
                        </button>
                        <button mat-button type="button" (click)="cancelling.set(null)">Voltar</button>
                      } @else {
                        <button mat-button type="button" (click)="startCancel(version)">
                          Cancelar versão de {{ day(version.effectiveFrom) }}
                        </button>
                      }
                    }
                  </li>
                }
              </ul>
            </mat-card-content>
            <mat-card-actions>
              @if (editing() === table.plan) {
                <form [formGroup]="form" (ngSubmit)="publish(table.plan)" novalidate>
                  <mat-form-field appearance="outline">
                    <mat-label>Mensalidade (R$)</mat-label>
                    <input matInput formControlName="monthlyFee" inputmode="decimal" />
                  </mat-form-field>
                  <mat-form-field appearance="outline">
                    <mat-label>Comissão integrada (%)</mat-label>
                    <input matInput formControlName="commissionPercent" inputmode="decimal" />
                  </mat-form-field>
                  <mat-form-field appearance="outline">
                    <mat-label>Começa em</mat-label>
                    <input matInput type="date" formControlName="effectiveFrom" />
                    <mat-hint>A partir de amanhã</mat-hint>
                  </mat-form-field>
                  <div role="alert">
                    @if (formError(); as message) {
                      <p class="error">{{ message }}</p>
                    }
                  </div>
                  <button mat-flat-button type="submit" [disabled]="busy()">Publicar versão</button>
                  <button mat-button type="button" (click)="editing.set(null)">Voltar</button>
                </form>
              } @else {
                <button mat-stroked-button type="button" (click)="startEdit(table.plan)">
                  Nova versão do plano {{ table.label }}
                </button>
              }
            </mat-card-actions>
          </mat-card>
        }
      }
    }
  `,
  styles: `
    :host {
      display: block;
      max-width: 720px;
      margin: 0 auto;
    }
    h1,
    h2 {
      font: inherit;
      font-weight: 500;
    }
    mat-card {
      margin-bottom: 8px;
    }
    form {
      display: grid;
      gap: 12px;
      width: 100%;
    }
    .hint {
      color: var(--mat-sys-on-surface-variant);
    }
    .error {
      color: var(--mat-sys-error);
    }
    .items {
      padding-left: 20px;
    }
    .name {
      font-weight: 500;
    }
  `,
})
export class PlansPage {
  private readonly service = inject(BillingService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly money = money;
  protected readonly percent = percent;
  protected readonly day = day;

  protected readonly form = this.fb.group({
    monthlyFee: ['', Validators.required],
    commissionPercent: ['', Validators.required],
    effectiveFrom: ['', Validators.required],
  });
  protected readonly cancelReason = this.fb.control('');
  protected readonly state = signal<State>('loading');
  protected readonly data = signal<PlansView | null>(null);
  protected readonly busy = signal(false);
  protected readonly editing = signal<PlanCode | null>(null);
  protected readonly cancelling = signal<string | null>(null);
  protected readonly formError = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected statusLabel(version: PlanVersion): string {
    return STATUS_LABELS[version.status];
  }

  protected period(version: PlanVersion): string {
    if (version.initial && !version.until) {
      return 'tabela inicial';
    }
    return version.until
      ? `de ${day(version.effectiveFrom)} a ${day(version.until)}`
      : `a partir de ${day(version.effectiveFrom)}`;
  }

  protected load(): void {
    this.state.set('loading');
    this.service
      .plans()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (view) => {
          this.data.set(view);
          this.state.set('ready');
        },
        error: (error: unknown) => this.state.set(failureState(error)),
      });
  }

  protected startEdit(plan: PlanCode): void {
    this.form.reset();
    this.formError.set(null);
    this.editing.set(plan);
  }

  protected publish(plan: PlanCode): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.formError.set('Preencha mensalidade, comissão e data de início.');
      return;
    }
    const value = this.form.getRawValue();
    this.busy.set(true);
    this.formError.set(null);
    this.service
      .publishVersion(plan, {
        monthlyFee: value.monthlyFee.trim(),
        commissionPercent: value.commissionPercent.trim(),
        effectiveFrom: value.effectiveFrom,
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (table) => {
          this.busy.set(false);
          this.editing.set(null);
          this.replace(table);
          this.notice.set(
            `Nova versão do plano ${PLAN_LABELS[plan]} a partir de ${day(value.effectiveFrom)}.`,
          );
        },
        error: (error: unknown) => {
          this.busy.set(false);
          this.handle(error, (message) => this.formError.set(message));
        },
      });
  }

  protected startCancel(version: PlanVersion): void {
    this.cancelReason.reset();
    this.notice.set(null);
    this.cancelling.set(version.id);
  }

  protected cancel(version: PlanVersion): void {
    this.busy.set(true);
    this.service
      .cancelVersion(version.id, this.cancelReason.value.trim())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (table) => {
          this.busy.set(false);
          this.cancelling.set(null);
          this.replace(table);
          this.notice.set(`Versão de ${day(version.effectiveFrom)} cancelada.`);
        },
        error: (error: unknown) => {
          this.busy.set(false);
          this.handle(error, (message) => this.notice.set(message));
        },
      });
  }

  private replace(table: PlanTable): void {
    this.data.update((view) =>
      view ? { ...view, plans: view.plans.map((t) => (t.plan === table.plan ? table : t)) } : view,
    );
  }

  private handle(error: unknown, show: (message: string) => void): void {
    const state = failureState(error);
    if (state === 'forbidden' || state === 'signed-out') {
      this.state.set(state);
    } else {
      show(failureMessage(error));
    }
  }
}

function failureState(error: unknown): State {
  if (error instanceof HttpErrorResponse && error.status === 401) {
    return 'signed-out';
  }
  return problemCode(error) === 'ACESSO_RESTRITO_PLATAFORMA' ? 'forbidden' : 'error';
}
