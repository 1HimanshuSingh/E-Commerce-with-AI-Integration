import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { catalogApi } from '../api/hooks'
import ProductCard from '../components/ProductCard'

export default function Catalog() {
  const [q, setQ] = useState('')
  const [category, setCategory] = useState<string | undefined>(undefined)
  const { data: categories } = useQuery({ queryKey: ['categories'], queryFn: catalogApi.categories })
  const { data: products } = useQuery({
    queryKey: ['products', q, category],
    queryFn: () => catalogApi.list(q || undefined, category),
  })

  return (
    <div>
      <div className="mb-6 flex flex-wrap items-center gap-3">
        <input
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="Search products..."
          className="w-64 rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-brand-500"
        />
        <div className="flex flex-wrap gap-2">
          <button
            onClick={() => setCategory(undefined)}
            className={`rounded-full px-3 py-1 text-sm ${!category ? 'bg-brand-600 text-white' : 'bg-white text-slate-600 border border-slate-300'}`}
          >All</button>
          {categories?.map((c) => (
            <button
              key={c}
              onClick={() => setCategory(c)}
              className={`rounded-full px-3 py-1 text-sm ${category === c ? 'bg-brand-600 text-white' : 'bg-white text-slate-600 border border-slate-300'}`}
            >{c}</button>
          ))}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
        {products?.map((p) => <ProductCard key={p.id} product={p} />)}
      </div>
      {products?.length === 0 && <p className="text-slate-500">No products found.</p>}
    </div>
  )
}