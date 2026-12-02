import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { failureMessage, problemCode } from '../session/unit-context.service';
import {
  BillingService,
  Condition,
  PLAN_LABELS,
  PlanCode,
  STATUS_LABELS,
  UnitConditions,
  day,
  money,
  percent,
} from './billing.service';

type State = 'loading' | 'ready' | 'forbidden' | 'signed-out' | 'not-found' | 'error';

/**
 * Condição comercial de um estabelecimento, na área do admin fastPay (H38, FR-49, FR-53): vigente, agendadas,
 * encerradas e canceladas; nova condição com os valores da tabela ou negociados (com motivo), começando hoje ou
 * depois; cancelamento, com motivo, da que ainda não começou.
 */
@Component({
  selector: 'fp-unit-conditions-page',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <p><a routerLink="/admin/estabelecimentos">Voltar aos estabelecimentos</a></p>
    @switch (state()) {
      @case ('forbidden') {
        <h1>Condições comerciais</h1>
        <p role="alert">Esta área é exclusiva da equipe fastPay.</p>
      }
      @case ('signed-out') {
        <h1>Condições comerciais</h1>
        <p role="alert">Sua sessão não está ativa. Entre novamente.</p>
      }
      @case ('not-found') {
        <h1>Condições comerciais</h1>
        <p role="alert">Estabelecimento não encontrado.</p>
      }
      @case ('loading') {
        <h1>Condições comerciais</h1>
        <div role="status"><p>Carregando…</p></div>
      }
      @case ('error') {
        <h1>Condições comerciais</h1>
        <p role="alert">Não foi possível carregar. Verifique sua conexão e tente novamente.</p>
        <button mat-stroked-button type="button" (click)="load()">Tentar novamente</button>
      }
      @case ('ready') {
        @if (data(); as unit) {
          <h1>Condições comerciais de {{ unit.establishmentName }}</h1>
          <div role="status" aria-live="polite">
            @if (notice(); as message) {
              <p>{{ message }}</p>
            }
          </div>
          @if (unit.current; as current) {
            <p class="current">
              Vigente: plano {{ current.planLabel }}, {{ money(current.monthlyFee) }} por mês e
              {{ percent(current.commissionPercent) }} de comissão
              @if (current.negotiated) {
                (negociada)
              }
            </p>
          } @else {
            <p class="current">Sem condição vigente hoje.</p>
          }

          <mat-card appearance="outlined">
            <mat-card-header>
              <mat-card-title><h2>Nova condição</h2></mat-card-title>
            </mat-card-header>
            <mat-card-content>
              <p class="hint">
                Os valores ficam gravados na condição: mudar a tabela depois não altera esta condição.
                Ela começa hoje ou numa data futura e substitui a anterior a partir dessa data.
              </p>
              <form [formGroup]="form" (ngSubmit)="assign()" novalidate>
                <mat-form-field appearance="outline">
                  <mat-label>Plano</mat-label>
                  <select matNativeControl formControlName="plan">
                    @for (code of plans; track code) {
                      <option [value]="code">{{ planLabel(code) }}</option>
                    }
                  </select>
                </mat-form-field>
                <mat-checkbox formControlName="negotiated">Valores negociados</mat-checkbox>
                @if (form.controls.negotiated.value) {
                  <mat-form-field appearance="outline">
                    <mat-label>Mensalidade (R$)</mat-label>
                    <input matInput formControlName="monthlyFee" inputmode="decimal" />
                    <mat-hint>De 0,00 a 99.999,99</mat-hint>
                  </mat-form-field>
                  <mat-form-field appearance="outline">
                    <mat-label>Comissão integrada (%)</mat-label>
                    <input matInput formControlName="commissionPercent" inputmode="decimal" />
                    <mat-hint>De 0 a 5, até 4 casas</mat-hint>
                  </mat-form-field>
                  <mat-form-field appearance="outline">
                    <mat-label>Motivo da negociação</mat-label>
                    <textarea matInput formControlName="reason" maxlength="300"></textarea>
                    <mat-hint>Interno da fastPay; o dono não vê.</mat-hint>
                  </mat-form-field>
                } @else {
                  <p class="hint">Usa a mensalidade e a comissão da tabela vigente na data de início.</p>
                }
                <mat-form-field appearance="outline">
                  <mat-label>Começa em</mat-label>
                  <input matInput type="date" formControlName="effectiveFrom" [min]="unit.today" />
                </mat-form-field>
                <div role="alert">
                  @if (formError(); as message) {
                    <p class="error">{{ message }}</p>
                  }
                </div>
                <button mat-flat-button type="submit" [disabled]="busy()">Gravar condição</button>
              </form>
            </mat-card-content>
          </mat-card>

          <h2>Histórico</h2>
          @if (unit.conditions.length === 0) {
            <p>Nenhuma condição definida ainda.</p>
          } @else {
            <ul class="items" aria-label="Condições do estabelecimento">
              @for (item of reversed(unit.conditions); track item.id) {
                <li>
                  <mat-card appearance="outlined">
                    <mat-card-content>
                      <p class="name">{{ statusLabel(item) }}: plano {{ item.planLabel }}</p>
                      <p>
                        {{ money(item.monthlyFee) }} por mês, {{ percent(item.commissionPercent) }} de
                        comissão{{ item.negotiated ? ' (negociada)' : '' }}
                      </p>
                      <p>{{ period(item) }}</p>
                      @if (item.reason) {
                        <p>Motivo: {{ item.reason }}</p>
                      }
                      @if (item.cancelReason) {
                        <p>Cancelada: {{ item.cancelReason }}</p>
                      }
                      @if (cancelling() === item.id) {
                        <mat-form-field appearance="outline">
                          <mat-label>Motivo do cancelamento</mat-label>
                          <textarea matInput [formControl]="cancelReason" maxlength="300"></textarea>
                        </mat-form-field>
                      }
                    </mat-card-content>
                    @if (item.cancelable) {
                      <mat-card-actions>
                        @if (cancelling() === item.id) {
                          <button mat-flat-button type="button" [disabled]="busy()" (click)="cancel(item)">
                            Confirmar cancelamento
                          </button>
                          <button mat-button type="button" (click)="cancelling.set(null)">Voltar</button>
                        } @else {
                          <button mat-stroked-button type="button" (click)="startCancel(item)">
                            Cancelar condição agendada para {{ day(item.effectiveFrom) }}
                          </button>
                        }
                      </mat-card-actions>
                    }
                  </mat-card>
                </li>
              }
            </ul>
          }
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
    form {
      display: grid;
      gap: 12px;
    }
    .hint {
      color: var(--mat-sys-on-surface-variant);
    }
    .error {
      color: var(--mat-sys-error);
    }
    .items {
      list-style: none;
      padding: 0;
      display: grid;
      gap: 8px;
    }
    .name,
    .current {
      font-weight: 500;
    }
  `,
})
export class UnitConditionsPage {
  private readonly service = inject(BillingService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly establishmentId = inject(ActivatedRoute).snapshot.paramMap.get('id') ?? '';
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly plans: PlanCode[] = ['INICIAL', 'PRO', 'PREMIUM'];
  protected readonly money = money;
  protected readonly percent = percent;
  protected readonly day = day;

  protected readonly form = this.fb.group({
    plan: this.fb.control<PlanCode>('INICIAL'),
    negotiated: [false],
    monthlyFee: [''],
    commissionPercent: [''],
    reason: [''],
    effectiveFrom: ['', Validators.required],
  });
  protected readonly cancelReason = this.fb.control('');
  protected readonly state = signal<State>('loading');
  protected readonly data = signal<UnitConditions | null>(null);
  protected readonly busy = signal(false);
  protected readonly cancelling = signal<string | null>(null);
  protected readonly formError = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected planLabel(code: PlanCode): string {
    return PLAN_LABELS[code];
  }

  protected statusLabel(item: Condition): string {
    return STATUS_LABELS[item.status];
  }

  protected period(item: Condition): string {
    return item.until
      ? `De ${day(item.effectiveFrom)} a ${day(item.until)}`
      : `A partir de ${day(item.effectiveFrom)}`;
  }

  protected reversed(items: Condition[]): Condition[] {
    return [...items].reverse();
  }

  protected load(): void {
    this.state.set('loading');
    this.service
      .unitConditions(this.establishmentId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (unit) => this.show(unit),
        error: (error: unknown) => this.state.set(failureState(error)),
      });
  }

  protected assign(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.formError.set('Informe a data de início.');
      return;
    }
    const value = this.form.getRawValue();
    this.busy.set(true);
    this.formError.set(null);
    this.notice.set(null);
    this.service
      .assign(this.establishmentId, {
        plan: value.plan,
        negotiated: value.negotiated,
        monthlyFee: value.negotiated ? value.monthlyFee.trim() : null,
        commissionPercent: value.negotiated ? value.commissionPercent.trim() : null,
        reason: value.negotiated ? value.reason.trim() : null,
        effectiveFrom: value.effectiveFrom,
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (unit) => {
          this.busy.set(false);
          this.form.reset();
          this.show(unit);
          this.notice.set(`Condição gravada a partir de ${day(value.effectiveFrom)}.`);
        },
        error: (error: unknown) => {
          this.busy.set(false);
          this.handle(error, (message) => this.formError.set(message));
        },
      });
  }

  protected startCancel(item: Condition): void {
    this.cancelReason.reset();
    this.notice.set(null);
    this.cancelling.set(item.id);
  }

  protected cancel(item: Condition): void {
    this.busy.set(true);
    this.service
      .cancelCondition(this.establishmentId, item.id, this.cancelReason.value.trim())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (unit) => {
          this.busy.set(false);
          this.cancelling.set(null);
          this.show(unit);
          this.notice.set(`Condição agendada para ${day(item.effectiveFrom)} cancelada.`);
        },
        error: (error: unknown) => {
          this.busy.set(false);
          this.handle(error, (message) => this.notice.set(message));
        },
      });
  }

  private show(unit: UnitConditions): void {
    this.data.set(unit);
    this.state.set('ready');
  }

  private handle(error: unknown, show: (message: string) => void): void {
    const state = failureState(error);
    if (state === 'forbidden' || state === 'signed-out' || state === 'not-found') {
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
  const code = problemCode(error);
  if (code === 'ACESSO_RESTRITO_PLATAFORMA') {
    return 'forbidden';
  }
  return code === 'ESTABELECIMENTO_NAO_ENCONTRADO' ? 'not-found' : 'error';
}
