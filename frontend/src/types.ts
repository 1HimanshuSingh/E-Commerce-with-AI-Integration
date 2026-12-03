export interface Product {
  id: string
  name: string
  description: string
  price: number
  category: string
  brand: string
  imageUrl: string
  rating: number
  reviewCount: number
}

export interface CartItem {
  productId: string
  name: string
  price: number
  qty: number
  imageUrl: string
}

export interface OrderItem {
  id?: number
  productId: string
  name: string
  price: number
  qty: number
}

export interface Order {
  id: string
  userId: string
  email: string
  status: string
  total: number
  currency: string
  createdAt: string
  items: OrderItem[]
}

export interface AuthResponse {
  token: string
  user: { id: string; email: string; name: string; role: string }
}

export interface CheckoutResult {
  orderId: string
  sessionId: string
  url: string
}