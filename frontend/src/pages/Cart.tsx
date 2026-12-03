import { Link } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { cartApi } from '../api/hooks'

export default function Cart() {
  const qc = useQueryClient()
  const { data: items } = useQuery({ queryKey: ['cart'], queryFn: cartApi.get })

  const update = useMutation({ mutationFn: ({ id, qty }: { id: string; qty: number }) => cartApi.update(id, qty), onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }) })
  const remove = useMutation({ mutationFn: (id: string) => cartApi.remove(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }) })

  const total = items?.reduce((s, i) => s + i.price * i.qty, 0) ?? 0

  if (!items || items.length === 0) {
    return (
      <div className="card p-10 text-center">
        <p className="text-slate-500">Your cart is empty.</p>
        <Link to="/catalog" className="btn-primary mt-4">Browse catalog</Link>
      </div>
    )
  }

  return (
    <div className="grid gap-6 md:grid-cols-3">
      <div className="space-y-3 md:col-span-2">
        {items.map((i) => (
          <div key={i.productId} className="card flex items-center gap-4 p-3">
            <img src={i.imageUrl} alt={i.name} className="h-16 w-16 rounded object-cover" />
            <div className="flex-1">
              <div className="font-medium text-slate-800">{i.name}</div>
              <div className="text-sm text-slate-500">${i.price.toFixed(2)}</div>
            </div>
            <input
              type="number"
              min={1}
              value={i.qty}
              onChange={(e) => update.mutate({ id: i.productId, qty: Math.max(1, Number(e.target.value)) })}
              className="w-16 rounded border border-slate-300 px-2 py-1 text-center"
            />
            <button className="text-sm text-brand-600 hover:underline" onClick={() => remove.mutate(i.productId)}>Remove</button>
          </div>
        ))}
      </div>
      <div className="card h-fit p-5">
        <div className="flex justify-between text-slate-700"><span>Subtotal</span><span>${total.toFixed(2)}</span></div>
        <div className="mt-2 flex justify-between font-semibold text-slate-900"><span>Total</span><span>${total.toFixed(2)}</span></div>
        <Link to="/checkout" className="btn-primary mt-4 w-full">Checkout</Link>
      </div>
    </div>
  )
}