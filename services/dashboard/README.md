# AlertFlow Dashboard (frontend)

React + TypeScript + Vite, styled with Tailwind. Talks only to the `dashboard-bff`
(never directly to Postgres/Kafka/the microservices).

## Setup

```bash
npm install
cp .env.example .env   # adjust VITE_API_BASE_URL if the BFF isn't on localhost:8088
npm run dev
```

Opens on http://localhost:5173. Make sure the BFF's `alertflow.cors.allowed-origins`
includes this URL (it does by default).

## Pages

- `/` — Overview: KPIs, department breakdown, recent alerts
- `/alerts` — Alerts table with search/filters/pagination
- `/alerts/:id` — Alert details: classification, decision, SLA countdown,
  assignment attempts, notifications, timeline
- `/system` — Service health + Kafka consumer lag

## Real-time

`src/services/websocketService.ts` connects to the BFF's `/ws` STOMP endpoint and
subscribes to `/topic/alerts`. The Overview page shows a small banner when a new
update comes in and refreshes its recent-alerts list; the Alerts/Details pages
currently rely on their own polling/manual refresh rather than reacting to the
socket directly — wire `useRealtimeAlerts()` into them too if you want the alerts
table to update live during the demo instead of only Overview.

## Design intent

Deliberately plain: system font stack, a small neutral palette (grays + one blue
accent), simple bordered cards instead of shadows/gradients, no icon library. This
is an internal ops tool, not a marketing page — the goal is legibility, not polish.
