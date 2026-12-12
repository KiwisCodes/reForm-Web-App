import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'auth',
    loadChildren: () => import('@features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },
  {
    path: 'workspace',
    loadChildren: () =>
      import('@features/workspace/workspace.routes').then((m) => m.WORKSPACE_ROUTES),
  },
  {
    path: 'builder',
    loadChildren: () =>
      import('@features/form-builder/form-builder.routes').then((m) => m.FORM_BUILDER_ROUTES),
  },
  {
    path: 'forms',
    loadChildren: () =>
      import('@features/form-runner/form-runner.routes').then((m) => m.FORM_RUNNER_ROUTES),
  },
  {
    path: 'submissions',
    loadChildren: () =>
      import('@features/submissions/submissions.routes').then((m) => m.SUBMISSIONS_ROUTES),
  },
];
