import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../store/auth'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  return (
    <header className="border-b border-slate-200 bg-white">
      <nav className="mx-auto flex max-w-6xl items-center gap-6 px-4 py-3">
        <Link to="/" className="flex items-center gap-2">
          <span className="h-6 w-6 rounded bg-brand-600" />
          <span className="text-lg font-bold text-slate-800">
            Ruby<span className="text-brand-600">&</span>Slate
          </span>
        </Link>
        <div className="flex flex-1 items-center gap-4 text-sm">
          <Link to="/catalog" className="text-slate-600 hover:text-brand-600">Catalog</Link>
          <Link to="/assistant" className="text-slate-600 hover:text-brand-600">AI Assistant</Link>
          <Link to="/orders" className="text-slate-600 hover:text-brand-600">Orders</Link>
        </div>
        <div className="flex items-center gap-3 text-sm">
          <Link to="/cart" className="btn-ghost">Cart</Link>
          {user ? (
            <>
              <span className="text-slate-500">{user.name}</span>
              <button
                className="btn-primary"
                onClick={() => { logout(); navigate('/') }}
              >Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" className="text-slate-600 hover:text-brand-600">Login</Link>
              <Link to="/register" className="btn-primary">Sign up</Link>
            </>
          )}
        </div>
      </nav>
    </header>
  )
}