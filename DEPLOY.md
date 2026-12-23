# Deploying Wish2Gift (Vercel + Neon)

The site and API ship as one container built from `Dockerfile.vercel`.
The app is in `backend/app`. The older folders under `backend/` are no longer used.

## Environment variables (set in Vercel)

| Name | Value |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://<neon-host>/<database>?sslmode=require` |
| `DATABASE_USERNAME` | Neon role |
| `DATABASE_PASSWORD` | Neon password |
| `JWT_SECRET` | A new random string, 32 characters or more |
| `RAZORPAY_KEY_ID` | Test key to start with |
| `RAZORPAY_KEY_SECRET` | Test secret |
| `RAZORPAY_WEBHOOK_SECRET` | The secret you choose when adding the webhook |

Tables are created on first start.

## Razorpay
- Turn on automatic payment capture.
- Add a webhook for `order.paid` at `https://<your-domain>/api/v1/payments/webhook`.

## Not built yet
Payouts, emails (invitations, password reset), editing events, a host screen for
RSVPs and messages (`GET /api/v1/events/{id}/guests` returns them), rate limiting.
