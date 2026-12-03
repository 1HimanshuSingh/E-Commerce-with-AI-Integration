import { Link } from 'react-router-dom'
import type { Product } from '../types'

export default function ProductCard({ product }: { product: Product }) {
  return (
    <Link to={`/product/${product.id}`} className="card overflow-hidden transition hover:shadow-md">
      <img src={product.imageUrl} alt={product.name} className="h-40 w-full object-cover" />
      <div className="p-3">
        <div className="text-xs uppercase tracking-wide text-slate-400">{product.category}</div>
        <div className="mt-1 line-clamp-1 font-medium text-slate-800">{product.name}</div>
        <div className="mt-1 flex items-center justify-between">
          <span className="font-semibold text-brand-600">${product.price.toFixed(2)}</span>
          <span className="text-xs text-slate-400">★ {product.rating}</span>
        </div>
      </div>
    </Link>
  )
}