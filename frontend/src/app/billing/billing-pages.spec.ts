import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';

import { comCookieCsrf } from '../auth/auth-testing';
import { Condition, PlansView, UnitConditions, day, money, percent } from './billing.service';
import { OwnerConditionsPage } from './owner-conditions-page';
import { PlansPage } from './plans-page';
import { UnitConditionsPage } from './unit-conditions-page';

const URL_LOJA = '/api/v1/billing/establishments/loja-1/conditions';

function condicao(parcial: Partial<Condition>): Condition {
  return {
    id: 'c-1',
    plan: 'PRO',
    planLabel: 'Pro',
    monthlyFee: '200.00',
    commissionPercent: '0.6000',
    negotiated: false,
    reason: null,
    effectiveFrom: '2026-12-02',
    until: null,
    status: 'VIGENTE',
    createdAt: '2026-12-02T12:00:00Z',
    canceledAt: null,
    cancelReason: null,
    cancelable: false,
    ...parcial,
  };
}

const VIGENTE = condicao({ until: '2027-01-01' });
const AGENDADA = condicao({
  id: 'c-2',
  plan: 'PREMIUM',
  planLabel: 'Premium',
  monthlyFee: '350.00',
  commissionPercent: '0.2000',
  negotiated: true,
  reason: 'volume alto',
  effectiveFrom: '2027-01-02',
  status: 'FUTURA',
  cancelable: true,
});

const LOJA: UnitConditions = {
  establishmentId: 'loja-1',
  establishmentName: 'Bar do Zé',
  today: '2026-12-02',
  current: VIGENTE,
  conditions: [VIGENTE, AGENDADA],
};

const PLANOS: PlansView = {
  today: '2026-12-02',
  plans: [
    {
      plan: 'INICIAL',
      label: 'Inicial',
      current: null,
      versions: [],
    },
  ],
};
PLANOS.plans[0].versions = [
  {
    id: 'v-1',
    monthlyFee: '100.00',
    commissionPercent: '1.0000',
    effectiveFrom: '2026-01-01',
    until: null,
    status: 'VIGENTE',
    initial: true,
    createdAt: '2026-01-01T00:00:00Z',
    canceledAt: null,
    cancelReason: null,
    cancelable: false,
  },
];
PLANOS.plans[0].current = PLANOS.plans[0].versions[0];

describe('formatos de condição comercial', () => {
  it('dinheiro, percentual e data em português', () => {
    expect(money('1234.50').replace(/\s/g, ' ')).toBe('R$ 1.234,50');
    expect(percent('0.6000')).toBe('0,6%');
    expect(percent('1.0000')).toBe('1%');
    expect(day('2027-01-02')).toBe('02/01/2027');
  });
});

describe('UnitConditionsPage', () => {
  let http: HttpTestingController;
  let element: HTMLElement;
  let detect: () => void;

  function abrir(): void {
    comCookieCsrf(true);
    TestBed.configureTestingModule({
      imports: [UnitConditionsPage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: 'loja-1' }) } },
        },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(UnitConditionsPage);
    element = fixture.nativeElement as HTMLElement;
    detect = () => fixture.detectChanges();
    detect();
  }

  function preencher(nome: string, valor: string): void {
    const campo = element.querySelector<HTMLInputElement | HTMLTextAreaElement>(
      `[formcontrolname="${nome}"]`,
    )!;
    campo.value = valor;
    campo.dispatchEvent(new Event('input'));
  }

  afterEach(() => http.verify());

  it('mostra a vigente, a agendada com motivo interno e permite cancelar a agendada', () => {
    abrir();
    http.expectOne(URL_LOJA).flush(LOJA);
    detect();
    const texto = element.textContent ?? '';
    expect(texto).toContain('Condições comerciais de Bar do Zé');
    expect(texto).toContain('Vigente: plano Pro');
    expect(texto).toContain('Agendada: plano Premium');
    expect(texto).toContain('Motivo: volume alto');
    expect(texto).toContain('De 02/12/2026 a 01/01/2027');

    const botoes = [...element.querySelectorAll<HTMLButtonElement>('button')];
    botoes.find((b) => b.textContent?.includes('Cancelar condição agendada'))!.click();
    detect();
    const motivo = element.querySelector<HTMLTextAreaElement>('mat-card-content textarea:not([formcontrolname])')!;
    motivo.value = 'dono desistiu';
    motivo.dispatchEvent(new Event('input'));
    [...element.querySelectorAll<HTMLButtonElement>('button')]
      .find((b) => b.textContent?.includes('Confirmar cancelamento'))!
      .click();
    const pedido = http.expectOne(`${URL_LOJA}/c-2/cancel`);
    expect(pedido.request.body).toEqual({ reason: 'dono desistiu' });
    pedido.flush({
      ...LOJA,
      conditions: [VIGENTE, { ...AGENDADA, status: 'CANCELADA', cancelable: false }],
    });
    detect();
    expect(element.textContent).toContain('Condição agendada para 02/01/2027 cancelada.');
  });

  it('grava condição negociada e mostra a recusa do servidor', () => {
    abrir();
    http.expectOne(URL_LOJA).flush({ ...LOJA, current: null, conditions: [] });
    detect();
    expect(element.textContent).toContain('Sem condição vigente hoje.');

    element.querySelector<HTMLInputElement>('input[type="checkbox"]')!.click();
    detect();
    preencher('monthlyFee', '150');
    preencher('commissionPercent', '0,5');
    preencher('reason', 'parceria');
    preencher('effectiveFrom', '2026-12-10');
    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    const pedido = http.expectOne(URL_LOJA);
    expect(pedido.request.body).toEqual({
      plan: 'INICIAL',
      negotiated: true,
      monthlyFee: '150',
      commissionPercent: '0,5',
      reason: 'parceria',
      effectiveFrom: '2026-12-10',
    });
    pedido.flush(
      { code: 'DADOS_INVALIDOS', detail: 'Escreva o motivo, de 5 a 300 caracteres.', field: 'reason' },
      { status: 400, statusText: 'Bad Request' },
    );
    detect();
    expect(element.querySelector('[role="alert"]')?.textContent).toContain('Escreva o motivo');
  });

  it('avisa quando não é admin fastPay', () => {
    abrir();
    http
      .expectOne(URL_LOJA)
      .flush({ code: 'ACESSO_RESTRITO_PLATAFORMA' }, { status: 403, statusText: 'Forbidden' });
    detect();
    expect(element.textContent).toContain('Esta área é exclusiva da equipe fastPay.');
  });
});

describe('PlansPage', () => {
  let http: HttpTestingController;
  let element: HTMLElement;
  let detect: () => void;

  beforeEach(() => {
    comCookieCsrf(true);
    TestBed.configureTestingModule({
      imports: [PlansPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(PlansPage);
    element = fixture.nativeElement as HTMLElement;
    detect = () => fixture.detectChanges();
    detect();
    http.expectOne('/api/v1/billing/plans').flush(PLANOS);
    detect();
  });

  afterEach(() => http.verify());

  it('mostra a tabela vigente e publica nova versão', () => {
    expect(element.textContent).toContain('Vigente: R$');
    expect(element.textContent).toContain('1% de comissão');
    [...element.querySelectorAll<HTMLButtonElement>('button')]
      .find((b) => b.textContent?.includes('Nova versão do plano Inicial'))!
      .click();
    detect();
    for (const [nome, valor] of [
      ['monthlyFee', '120'],
      ['commissionPercent', '0.9'],
      ['effectiveFrom', '2027-02-01'],
    ]) {
      const campo = element.querySelector<HTMLInputElement>(`input[formcontrolname="${nome}"]`)!;
      campo.value = valor;
      campo.dispatchEvent(new Event('input'));
    }
    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    const pedido = http.expectOne('/api/v1/billing/plans/INICIAL/versions');
    expect(pedido.request.body).toEqual({
      monthlyFee: '120',
      commissionPercent: '0.9',
      effectiveFrom: '2027-02-01',
    });
    pedido.flush(PLANOS.plans[0]);
    detect();
    expect(element.textContent).toContain('Nova versão do plano Inicial a partir de 01/02/2027.');
  });
});

describe('OwnerConditionsPage', () => {
  let http: HttpTestingController;
  let element: HTMLElement;
  let detect: () => void;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [OwnerConditionsPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(OwnerConditionsPage);
    element = fixture.nativeElement as HTMLElement;
    detect = () => fixture.detectChanges();
    detect();
  });

  afterEach(() => http.verify());

  it('dono vê a vigente e a agendada, sem ações', () => {
    http
      .expectOne('/api/v1/establishment/commercial-conditions')
      .flush({ ...LOJA, conditions: [VIGENTE, { ...AGENDADA, reason: null }] });
    detect();
    const texto = element.textContent ?? '';
    expect(texto).toContain('Plano Pro');
    expect(texto).toContain('Comissão sobre pagamentos pelo fastPay: 0,6%');
    expect(texto).toContain('Agendada: plano Premium');
    expect(texto).toContain('a partir de 02/01/2027');
    expect(element.querySelectorAll('form').length).toBe(0);
  });

  it('gerente recebe aviso de acesso restrito', () => {
    http
      .expectOne('/api/v1/establishment/commercial-conditions')
      .flush({ code: 'PERMISSAO_NEGADA' }, { status: 403, statusText: 'Forbidden' });
    detect();
    expect(element.querySelector('[role="alert"]')?.textContent).toContain(
      'Só o administrador do estabelecimento',
    );
  });
});
