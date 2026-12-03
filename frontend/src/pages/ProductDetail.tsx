import { useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { cartApi, catalogApi, eventApi, recApi } from '../api/hooks'
import ProductCard from '../components/ProductCard'

export default function ProductDetail() {
  const { id } = useParams<{ id: string }>()
  const qc = useQueryClient()
  const { data: product } = useQuery({ queryKey: ['product', id], queryFn: () => catalogApi.get(id!), enabled: !!id })
  const { data: alsoBuy } = useQuery({ queryKey: ['also-buy', id], queryFn: () => recApi.alsoBuy(id!), enabled: !!id })

  useEffect(() => {
    if (id) eventApi.track(id, 'VIEW')
  }, [id])

  const add = useMutation({
    mutationFn: () => cartApi.add(id!, 1),
    onSuccess: () => {
      eventApi.track(id!, 'CART')
      qc.invalidateQueries({ queryKey: ['cart'] })
    },
  })

  if (!product) return <p className="text-slate-500">Loading...</p>

  return (
    <div className="space-y-10">
      <div className="grid gap-6 md:grid-cols-2">
        <img src={product.imageUrl} alt={product.name} className="card w-full object-cover" />
        <div>
          <div className="text-xs uppercase tracking-wide text-slate-400">{product.category} · {product.brand}</div>
          <h1 className="mt-2 text-3xl font-bold text-slate-800">{product.name}</h1>
          <div className="mt-2 text-slate-500">★ {product.rating} ({product.reviewCount} reviews)</div>
          <div className="mt-4 text-2xl font-semibold text-brand-600">${product.price.toFixed(2)}</div>
          <p className="mt-4 text-slate-600">{product.description}</p>
          <button className="btn-primary mt-6" onClick={() => add.mutate()} disabled={add.isPending}>
            {add.isPending ? 'Adding...' : 'Add to cart'}
          </button>
        </div>
      </div>

      {alsoBuy && alsoBuy.length > 0 && (
        <section>
          <h2 className="mb-4 text-xl font-semibold text-slate-800">Customers also buy</h2>
          <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
            {alsoBuy.map((p) => <ProductCard key={p.id} product={p} />)}
          </div>
        </section>
      )}
    </div>
  )
}