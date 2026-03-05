# 4398_Group6
CS4398.Group6

# SingleWallet (CS4398 Group 6)

SingleWallet is a full-stack banking app where users can connect and manage multiple bank accounts in one place.

## Project Areas

This repository is split into two main parts:

1. **Back-end** (Spring Boot, Java) in `src/main/java`
2. **Front-end** (Angular, TypeScript) in `frontend/`

---

## Back-end

The back-end powers business logic, APIs, persistence, and authentication/session-related flows for the application.

Current location and structure:
- `src/main/java/com/GroupSix/SingleWallet/controller` - API endpoints
- `src/main/java/com/GroupSix/SingleWallet/service` - business logic
- `src/main/java/com/GroupSix/SingleWallet/repository` - data access
- `src/main/java/com/GroupSix/SingleWallet/model` - domain/entity models
- `src/main/resources/application.properties` - runtime configuration

Back-end documentation is intentionally minimal in this file for now, since this section is owned by other teammates and will be expanded by them.

---

## Front-end

The front-end is built with Angular and provides the user interface for login/registration, dashboard views, account management, transaction history, and transfer flows.

### Front-end Tech Stack

- Angular (standalone components)
- TypeScript
- Angular Router + route guard (`auth-guard`)
- Angular HttpClient with proxy to the Spring Boot API

### Front-end Folder Structure

```text
frontend/
├── angular.json
├── package.json
├── proxy.conf.json
├── public/
└── src/
	├── index.html
	├── main.ts
	├── styles.css
	└── app/
		├── components/
		│   └── navbar/
		├── guards/
		│   └── auth-guard.ts
		├── pages/
		│   ├── login/
		│   ├── register/
		│   ├── dashboard/
		│   ├── accounts/
		│   ├── transactions/
		│   └── transfers/
		├── services/
		│   ├── auth.ts
		│   └── accounts.ts
		└── app.routes.ts
```

### Front-end Routes

- Public routes: `/login`, `/register`
- Protected routes: `/dashboard`, `/accounts`, `/transactions`, `/transfer`
- Root (`/`) redirects to `/login`

### Front-end Setup

From the repository root:

```bash
cd frontend
npm install
```

Start the Angular dev server:

```bash
ng serve
```

If `ng serve` does not work (for example, `ng` is not recognized), use:

```bash
npx ng serve
```

Why this works:
- `ng` uses a global Angular CLI from your system `PATH`
- `npx ng` uses the local CLI inside this project (`frontend/node_modules`)

Front-end runs at `http://localhost:4200` and expects the back-end API at `http://localhost:8080`.

---

## More Details

- Front-end detailed guide: `frontend/README.md`
- Project structure details: `PROJECT_STRUCTURE.md`
