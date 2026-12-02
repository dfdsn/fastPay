import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { RouterLink } from '@angular/router';

import { problemCode } from '../session/unit-context.service';
import {
  BillingService,
  Condition,
  STATUS_LABELS,
  UnitConditions,
  day,
  money,
  percent,
} from './billing.service';

type State = 'loading' | 'ready' | 'forbidden' | 'error';

/**
 * Plano e condições comerciais da unidade, para o dono (H38, FR-49): só consulta. A condição é definida pela
 * fastPay; uma mudança agendada aparece com a data em que começa.
 */
@Component({
  selector: 'fp-owner-conditions-page',
  imports: [RouterLink, MatButtonModule, MatCardModule],
  template: `
    <p><a routerLink="/inicio">Voltar ao início</a></p>
    <h1>Plano e condições comerciais</h1>
    @switch (state()) {
      @case ('forbidden') {
        <p role="alert">Só o administrador do estabelecimento consulta o plano e as condições.</p>
      }
      @case ('loading') {
        <div role="status"><p>Carregando…</p></div>
      }
      @case ('error') {
        <p role="alert">Não foi possível carregar. Verifique sua conexão e tente novamente.</p>
        <button mat-stroked-button type="button" (click)="load()">Tentar novamente</button>
      }
      @case ('ready') {
        @if (data(); as unit) {
          @if (unit.current; as current) {
            <mat-card appearance="outlined">
              <mat-card-content>
                <p class="name">Plano {{ current.planLabel }}</p>
                <p>Mensalidade: {{ money(current.monthlyFee) }}</p>
                <p>Comissão sobre pagamentos pelo fastPay: {{ percent(current.commissionPercent) }}</p>
                <p>{{ period(current) }}</p>
                @if (current.negotiated) {
                  <p>Condição negociada com a fastPay.</p>
                }
              </mat-card-content>
            </mat-card>
          } @else {
            <p>Ainda não há plano vigente. A fastPay define o plano antes da ativação.</p>
          }
          @if (others(unit).length > 0) {
            <h2>Agendadas e anteriores</h2>
            <ul class="items" aria-label="Outras condições">
              @for (item of others(unit); track item.id) {
                <li>
                  {{ statusLabel(item) }}: plano {{ item.planLabel }}, {{ money(item.monthlyFee) }} por
                  mês e {{ percent(item.commissionPercent) }} de comissão, {{ lower(period(item)) }}
                </li>
              }
            </ul>
          }
          <p class="hint">
            Mudanças de plano valem a partir do ciclo seguinte à data de início e não alteram pagamentos
            já feitos. Para mudar o plano, fale com a fastPay.
          </p>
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
    .hint {
      color: var(--mat-sys-on-surface-variant);
    }
    .name {
      font-weight: 500;
    }
  `,
})
export class OwnerConditionsPage {
  private readonly service = inject(BillingService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly money = money;
  protected readonly percent = percent;
  protected readonly state = signal<State>('loading');
  protected readonly data = signal<UnitConditions | null>(null);

  constructor() {
    this.load();
  }

  protected statusLabel(item: Condition): string {
    return STATUS_LABELS[item.status];
  }

  protected period(item: Condition): string {
    return item.until
      ? `De ${day(item.effectiveFrom)} a ${day(item.until)}`
      : `A partir de ${day(item.effectiveFrom)}`;
  }

  protected lower(text: string): string {
    return text.charAt(0).toLowerCase() + text.slice(1);
  }

  /** Agendadas primeiro, depois as anteriores da mais recente para a mais antiga. */
  protected others(unit: UnitConditions): Condition[] {
    return [...unit.conditions].filter((c) => c.status !== 'VIGENTE').reverse();
  }

  protected load(): void {
    this.state.set('loading');
    this.service
      .ownConditions()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (unit) => {
          this.data.set(unit);
          this.state.set('ready');
        },
        error: (error: unknown) =>
          this.state.set(
            problemCode(error) === 'PERMISSAO_NEGADA' ||
              (error instanceof HttpErrorResponse && error.status === 403)
              ? 'forbidden'
              : 'error',
          ),
      });
  }
}
