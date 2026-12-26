# Restaurante frontend

Next.js (App Router, JavaScript).

```bash
npm install
npm run dev      # http://localhost:5173
```

Port 5173 is the origin allowed by the backend's CORS rule. The API is expected at
`http://localhost:8080`; set `NEXT_PUBLIC_API_URL` in `.env.local` to change it.

| Role | Screens |
|---|---|
| Guest | Menu (view only), sign in / register |
| Customer | Menu, cart, order tracking, payment |
| Cook | Menu, order board (advances order status) |
| Manager | Menu items (CRUD, stock), orders (read-only), payments, team |
