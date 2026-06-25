# PocketTrack — Web App

React 18 + Vite + React Router + Recharts

## Prerequisites
- Node.js 18+
- PocketTrack Spring Boot backend running on port 8080

## Getting Started

```bash
npm install
npm run dev        # dev server on http://localhost:3000
npm run build      # production build → dist/
npm run preview    # preview production build
```

## Project Structure

```
src/
├── api/                # Axios API calls per resource
│   ├── client.js       # Axios instance + JWT interceptors
│   ├── authApi.js
│   ├── dashboardApi.js
│   ├── expensesApi.js
│   ├── incomesApi.js
│   └── userApi.js
├── context/
│   └── AuthContext.jsx # JWT auth state + login/logout
├── hooks/
│   ├── useDashboard.js
│   └── useTransactions.js
├── components/
│   ├── ui/             # Reusable: Button, Input, Card, Modal, Toast…
│   ├── Sidebar.jsx
│   ├── MobileNav.jsx
│   ├── TransactionForm.jsx
│   └── TransactionTable.jsx
├── pages/
│   ├── LoginPage.jsx
│   ├── RegisterPage.jsx
│   ├── DashboardPage.jsx
│   ├── TransactionsPage.jsx
│   └── ProfilePage.jsx
└── utils/
    ├── constants.js    # Design tokens, category lists, colors
    └── formatters.js   # Currency + date formatters
```

## CORS
Add this to your Spring Boot SecurityConfig:
```java
.cors(cors -> cors.configurationSource(request -> {
    var cfg = new CorsConfiguration();
    cfg.setAllowedOrigins(List.of("http://localhost:3000", "https://your-domain.com"));
    cfg.setAllowedMethods(List.of("*"));
    cfg.setAllowedHeaders(List.of("*"));
    return cfg;
}))
```

## Deployment
Build with `npm run build` then deploy the `dist/` folder to:
- **Vercel**: `vercel --prod`
- **Netlify**: drag & drop `dist/`
- **Nginx**: serve `dist/` with `try_files $uri /index.html`