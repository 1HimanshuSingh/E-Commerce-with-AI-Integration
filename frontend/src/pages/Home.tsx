import { Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { catalogApi, recApi } from '../api/hooks'
import ProductCard from '../components/ProductCard'

export default function Home() {
  const { data: products } = useQuery({ queryKey: ['products'], queryFn: () => catalogApi.list() })
  const { data: forYou } = useQuery({ queryKey: ['for-you'], queryFn: recApi.forYou })

  const rails = forYou && forYou.length ? forYou : products

  return (
    <div className="space-y-10">
      <section className="overflow-hidden rounded-2xl bg-gradient-to-r from-brand-700 via-brand-600 to-slate-800 px-8 py-14 text-white">
        <h1 className="text-4xl font-bold">Shop smarter with AI</h1>
        <p className="mt-3 max-w-xl text-white/80">
          Discover products picked for you. Our AI tracks what shoppers love and suggests
          what you will too.
        </p>
        <div className="mt-6 flex gap-3">
          <Link to="/catalog" className="btn-primary bg-white text-brand-700 hover:bg-slate-100">
            Browse catalog
          </Link>
          <Link to="/assistant" className="btn-ghost border-white/40 bg-transparent text-white hover:bg-white/10">
            Ask AI assistant
          </Link>
        </div>
      </section>

      <section>
        <h2 className="mb-4 text-xl font-semibold text-slate-800">Recommended for you</h2>
        <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
          {rails?.slice(0, 8).map((p) => <ProductCard key={p.id} product={p} />)}
        </div>
      </section>
    </div>
  )
}