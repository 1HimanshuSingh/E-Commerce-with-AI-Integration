import { useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import { orderApi } from '../api/hooks'

export default function Checkout() {
  const [error, setError] = useState<string | null>(null)
  const checkout = useMutation({
    mutationFn: () => orderApi.checkout(),
    onSuccess: (res) => {
      window.location.href = res.url
    },
    onError: (e: any) => setError(e?.response?.data?.message || 'Checkout failed'),
  })

  return (
    <div className="mx-auto max-w-md">
      <div className="card p-8 text-center">
        <h1 className="text-2xl font-bold text-slate-800">Checkout</h1>
        <p className="mt-2 text-slate-500">You will be redirected to Stripe to complete payment securely.</p>
        {error && <p className="mt-4 text-sm text-brand-600">{error}</p>}
        <button className="btn-primary mt-6 w-full" onClick={() => checkout.mutate()} disabled={checkout.isPending}>
          {checkout.isPending ? 'Redirecting...' : 'Pay with Stripe'}
        </button>
      </div>
    </div>
  )
}