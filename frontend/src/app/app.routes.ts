import { Routes } from '@angular/router';

import { signedInGuard } from './auth/signed-in.guard';
import { unitSelectedGuard } from './session/unit-selected.guard';

export const routes: Routes = [
  {
    path: '',
    title: 'fastPay',
    loadComponent: () => import('./status/status-page').then((m) => m.StatusPage),
  },
  {
    path: 'entrar',
    title: 'Entrar · fastPay',
    loadComponent: () => import('./auth/login-page').then((m) => m.LoginPage),
  },
  {
    path: 'esqueci-a-senha',
    title: 'Esqueci minha senha · fastPay',
    loadComponent: () => import('./auth/forgot-password-page').then((m) => m.ForgotPasswordPage),
  },
  {
    path: 'redefinir-senha',
    title: 'Criar nova senha · fastPay',
    loadComponent: () => import('./auth/reset-password-page').then((m) => m.ResetPasswordPage),
  },
  {
    path: 'verificacao',
    title: 'Verificação em duas etapas · fastPay',
    loadComponent: () => import('./auth/mfa-verify-page').then((m) => m.MfaVerifyPage),
  },
  {
    path: 'configurar-verificacao',
    title: 'Configurar verificação em duas etapas · fastPay',
    loadComponent: () => import('./auth/mfa-setup-page').then((m) => m.MfaSetupPage),
  },
  {
    path: 'convite',
    title: 'Convite · fastPay',
    loadComponent: () => import('./invitations/invitation-page').then((m) => m.InvitationPage),
  },
  {
    path: 'c',
    title: 'Sua comanda · fastPay',
    loadComponent: () => import('./guest/binding-page').then((m) => m.BindingPage),
  },
  {
    path: 'minhas-comandas',
    title: 'Minhas comandas · fastPay',
    loadComponent: () => import('./guest/guest-tabs-page').then((m) => m.GuestTabsPage),
  },
  {
    path: 'minha-comanda/:id',
    title: 'Sua comanda · fastPay',
    loadComponent: () => import('./guest/guest-tab-page').then((m) => m.GuestTabPage),
  },
  {
    path: 'privacidade-google',
    title: 'Conta Google · fastPay',
    loadComponent: () => import('./consumer/privacy-page').then((m) => m.PrivacyPage),
  },
  {
    path: 'meu-historico',
    title: 'Meu histórico · fastPay',
    loadComponent: () => import('./consumer/history-page').then((m) => m.HistoryPage),
  },
  {
    path: 'admin/estabelecimentos',
    title: 'Estabelecimentos · fastPay',
    canActivate: [signedInGuard],
    loadComponent: () =>
      import('./platform-admin/establishments-page').then((m) => m.EstablishmentsPage),
  },
  {
    path: 'admin/planos',
    title: 'Planos · fastPay',
    canActivate: [signedInGuard],
    loadComponent: () => import('./billing/plans-page').then((m) => m.PlansPage),
  },
  {
    path: 'admin/estabelecimentos/:id/condicoes',
    title: 'Condições comerciais · fastPay',
    canActivate: [signedInGuard],
    loadComponent: () =>
      import('./billing/unit-conditions-page').then((m) => m.UnitConditionsPage),
  },
  {
    path: 'unidades',
    title: 'Escolha a unidade · fastPay',
    canActivate: [signedInGuard],
    loadComponent: () => import('./session/unit-selection-page').then((m) => m.UnitSelectionPage),
  },
  {
    path: 'inicio',
    title: 'Início · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./session/unit-home-page').then((m) => m.UnitHomePage),
  },
  {
    path: 'equipe',
    title: 'Equipe · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./team/team-page').then((m) => m.TeamPage),
  },
  {
    path: 'comandas',
    title: 'Comandas · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./tabs/tabs-page').then((m) => m.TabsPage),
  },
  {
    path: 'comandas/:id',
    title: 'Pedido da comanda · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./orders/tab-orders-page').then((m) => m.TabOrdersPage),
  },
  {
    path: 'producao',
    title: 'Produção · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./production/production-page').then((m) => m.ProductionPage),
  },
  {
    path: 'entregas',
    title: 'Entregas · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./production/deliveries-page').then((m) => m.DeliveriesPage),
  },
  {
    path: 'atendimento',
    title: 'Atendimento · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./attendance/attendance-page').then((m) => m.AttendancePage),
  },
  {
    path: 'catalogo',
    title: 'Catálogo · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./catalog/catalog-page').then((m) => m.CatalogPage),
  },
  {
    path: 'configuracao',
    title: 'Configuração da unidade · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./settings/settings-page').then((m) => m.SettingsPage),
  },
  {
    path: 'logo',
    title: 'Logo da unidade · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./branding/branding-page').then((m) => m.BrandingPage),
  },
  {
    path: 'plano',
    title: 'Plano e condições · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () =>
      import('./billing/owner-conditions-page').then((m) => m.OwnerConditionsPage),
  },
  {
    path: 'acesso-de-suporte',
    title: 'Acesso de suporte · fastPay',
    canActivate: [signedInGuard, unitSelectedGuard],
    loadComponent: () => import('./support/support-grants-page').then((m) => m.SupportGrantsPage),
  },
  {
    path: 'admin/suporte',
    title: 'Suporte autorizado · fastPay',
    canActivate: [signedInGuard],
    loadComponent: () => import('./support/support-area-page').then((m) => m.SupportAreaPage),
  },
  { path: '**', redirectTo: '' },
];
