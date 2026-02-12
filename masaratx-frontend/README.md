# masaratx Frontend

Responsive Angular frontend application for the masaratx Platform with clean architecture.

## Architecture

This frontend follows clean architecture principles with clear separation of concerns:

### Core Layer (`src/app/core/`)
- **Models**: Domain models and interfaces
- **Services**: Business logic and API communication
- **Guards**: Route protection (AuthGuard)
- **Interceptors**: HTTP interceptors for authentication and error handling

### Features Layer (`src/app/features/`)
- **Auth**: Authentication (login, register)
- **Dashboard**: Main dashboard with statistics
- **Workflows**: Workflow management
- **Requests**: Request management and approval
- **Users**: User management

### Shared Layer (`src/app/shared/`)
- **Components**: Reusable UI components (Header, Loading)
- **Directives**: Custom directives (if needed)
- **Pipes**: Custom pipes (if needed)

## Prerequisites

- Node.js 18+ and npm
- Angular CLI 17+

## Installation

```bash
cd masaratx-frontend
npm install
```

## Development

Start the development server:

```bash
npm start
```

The application will be available at `http://localhost:4200`

## Build

Build for production:

```bash
npm run build
```

The build artifacts will be stored in the `dist/` directory.

## Project Structure

```
masaratx-frontend/
├── src/
│   ├── app/
│   │   ├── core/              # Core functionality
│   │   │   ├── guards/        # Route guards
│   │   │   ├── interceptors/  # HTTP interceptors
│   │   │   ├── models/        # Domain models
│   │   │   └── services/      # Business services
│   │   ├── features/          # Feature modules
│   │   │   ├── auth/          # Authentication
│   │   │   ├── dashboard/     # Dashboard
│   │   │   ├── workflows/     # Workflows
│   │   │   ├── requests/      # Requests
│   │   │   └── users/         # Users
│   │   ├── shared/            # Shared components
│   │   │   └── components/   # Reusable components
│   │   ├── app.component.*    # Root component
│   │   ├── app.module.ts      # Root module
│   │   └── app-routing.module.ts
│   ├── assets/                # Static assets
│   ├── environments/          # Environment configs
│   ├── index.html
│   ├── main.ts
│   └── styles.scss            # Global styles
├── angular.json
├── package.json
└── tsconfig.json
```

## Features

- ✅ Responsive design (mobile-first)
- ✅ Clean architecture
- ✅ JWT authentication
- ✅ Route guards
- ✅ HTTP interceptors
- ✅ Modern UI with SCSS
- ✅ Lazy-loaded feature modules
- ✅ TypeScript strict mode

## API Configuration

Update the API URLs in `src/environments/environment.ts`:

```typescript
export const environment = {
  production: false,
  apiGatewayUrl: 'http://localhost:8080',
  // ... other service URLs
};
```

## Authentication

The application uses JWT tokens stored in localStorage. The `AuthInterceptor` automatically adds the token to all HTTP requests.

## Routing

- `/` - Redirects to dashboard
- `/auth/login` - Login page
- `/dashboard` - Main dashboard (protected)
- `/workflows` - Workflow management (protected)
- `/requests` - Request management (protected)
- `/users` - User management (protected)

## Styling

The application uses SCSS with:
- CSS custom properties (variables)
- Responsive breakpoints
- Utility classes
- Component-scoped styles

## Testing

Run unit tests:

```bash
npm test
```

## Linting

Run linting:

```bash
npm run lint
```

