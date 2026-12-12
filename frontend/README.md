# reForm Frontend (Angular 21 LTS + TypeScript)

Enterprise SPA foundation for the reForm platform, built on Angular 21 LTS (standalone, zoneless, strict TypeScript, SCSS, ESLint, Prettier, and Vitest).

## Tech Stack

- **Framework**: Angular 21 LTS (`@angular/core`, `@angular/router`, `@angular/forms`)
- **Language**: TypeScript 5.9 (`strict: true`, `strictTemplates: true`)
- **Styling**: SCSS with layered CSS (`@layer reset, base, theme, components, utilities`) and design tokens
- **Linting & Formatting**: `angular-eslint`, `typescript-eslint`, Prettier
- **Unit Testing**: Vitest (`@angular/build:unit-test`)
- **Dev Proxy**: `proxy.conf.json` (`/api` and `/ws` -> `http://localhost:8080`)

## Commands

```bash
npm start          # Start Angular dev server on http://localhost:4200
npm run build      # Production build (dist/reform-frontend)
npm test           # Run Vitest unit tests
npm run lint       # Run ESLint across TS and HTML templates
npm run typecheck  # Run strict TypeScript typecheck
npm run format     # Format src/**/*.{ts,html,scss} with Prettier
```

## Production Structure

```text
src/
├── environments/                 # Environment configs (prod & dev)
├── styles/                       # Global SCSS tokens, reset, utilities
└── app/
    ├── app.config.ts             # Root providers (router, HttpClient, interceptors, env token)
    ├── app.routes.ts             # Top-level lazy feature route definitions
    ├── core/                     # Singletons: auth guards/interceptors, config, HTTP, layout, models
    ├── shared/                   # Reusable UI components, directives, pipes, utilities
    └── features/                 # Domain-driven lazy-loaded feature areas
        ├── auth/
        ├── workspace/
        ├── form-builder/
        ├── form-runner/
        └── submissions/
```
