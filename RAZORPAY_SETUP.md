# Razorpay Setup for Render Deployment

## 1. Get Razorpay Test Keys
1. Go to: https://dashboard.razorpay.com
2. Sign up / log in
3. **Settings** → **API Keys** → **Generate Test Keys**
4. Copy:
   - **Key ID** (starts with `rzp_test_`)
   - **Key Secret**

## 2. Add to Render Dashboard
**Render Dashboard** → **ecommerce-backend** → **Environment** → Add (all `sync: false`):

| Key | Value |
|-----|-------|
| `RAZORPAY_KEY_ID` | `rzp_test_xxxxxxxxxxxx` |
| `RAZORPAY_KEY_SECRET` | `xxxxxxxxxxxxxxxx` |
| `RAZORPAY_WEBHOOK_SECRET` | *(leave blank for now)* |
| `RAZORPAY_CURRENCY` | `inr` |

Save → auto-redeploy → wait for green.

## 3. Register Webhook (after backend is green)
1. Copy your Render URL (e.g., `https://ecommerce-backend-abc123.onrender.com`)
2. **Razorpay Dashboard** → **Settings** → **Webhooks** → **Add Webhook**
3. URL: `https://<your-render-url>.onrender.com/api/payments/webhook`
4. Events to select:
   - `payment.captured`
   - `payment.failed`
5. Click **Create**
6. Click the webhook → copy **Signing Secret** (starts with `whsec_`)

## 4. Add Webhook Secret to Render
**Render Dashboard** → **Environment** → Add:
- `RAZORPAY_WEBHOOK_SECRET` = `whsec_xxxxxxxxxxxx`
- Save → redeploys → wait for green.

## 5. Frontend (Vercel) Environment Variables
**Vercel Dashboard** → Project → Settings → Environment Variables:

| Key | Value |
|-----|-------|
| `VITE_API_BASE_URL` | `https://<your-render-url>.onrender.com/api` |
| `VITE_RAZORPAY_KEY_ID` | `rzp_test_xxxxxxxxxxxx` |

## 6. Test Payment
Use Razorpay test card:
- **Success**: `4111 1111 1111 1111` / any future date / any CVV
- **Failure**: `4000 0000 0000 0002`

## Notes
- Test mode keys: `rzp_test_` / `whsec_` (use for development)
- Live mode keys: `rzp_live_` / `whsec_` (use for production)
- Disable IP whitelist in Razorpay Dashboard → Settings → API Keys for test keys