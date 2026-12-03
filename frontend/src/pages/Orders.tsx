import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { orderApi } from '../api/hooks'

export default function Orders() {
  const { data: orders } = useQuery({ queryKey: ['orders'], queryFn: orderApi.mine })

  if (!orders || orders.length === 0) {
    return (
      <div className="card p-10 text-center">
        <p className="text-slate-500">No orders yet.</p>
        <Link to="/catalog" className="btn-primary mt-4">Start shopping</Link>
      </div>
    )
  }

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold text-slate-800">Your orders</h1>
      {orders.map((o) => (
        <div key={o.id} className="card p-4">
          <div className="flex items-center justify-between">
            <div>
              <div className="font-medium text-slate-800">Order #{o.id.slice(0, 8)}</div>
              <div className="text-sm text-slate-500">{new Date(o.createdAt).toLocaleString()}</div>
            </div>
            <span className={`rounded-full px-3 py-1 text-sm ${o.status === 'PAID' ? 'bg-green-100 text-green-700' : 'bg-slate-100 text-slate-600'}`}>
              {o.status}
            </span>
          </div>
          <div className="mt-3 space-y-1">
            {o.items.map((it, idx) => (
              <div key={idx} className="flex justify-between text-sm text-slate-600">
                <span>{it.name} × {it.qty}</span>
                <span>${(it.price * it.qty).toFixed(2)}</span>
              </div>
            ))}
          </div>
          <div className="mt-3 flex justify-between border-t border-slate-100 pt-2 font-semibold text-slate-800">
            <span>Total</span><span>${o.total.toFixed(2)}</span>
          </div>
        </div>
      ))}
    </div>
  )
}