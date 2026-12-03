import { api } from './client'
import type { Product, CartItem, Order, CheckoutResult } from '../types'

export const catalogApi = {
  list: async (q?: string, category?: string): Promise<Product[]> => {
    const { data } = await api.get('/catalog/products', { params: { q, category } })
    return data
  },
  get: async (id: string): Promise<Product> => {
    const { data } = await api.get(`/catalog/products/${id}`)
    return data
  },
  categories: async (): Promise<string[]> => {
    const { data } = await api.get('/catalog/categories')
    return data
  },
}

export const cartApi = {
  get: async (): Promise<CartItem[]> => {
    const { data } = await api.get('/cart')
    return data
  },
  add: async (productId: string, qty = 1): Promise<CartItem[]> => {
    const { data } = await api.post('/cart/items', null, { params: { productId, qty } })
    return data
  },
  update: async (productId: string, qty: number): Promise<CartItem[]> => {
    const { data } = await api.patch(`/cart/items/${productId}`, null, { params: { qty } })
    return data
  },
  remove: async (productId: string): Promise<CartItem[]> => {
    const { data } = await api.delete(`/cart/items/${productId}`)
    return data
  },
  clear: async (): Promise<CartItem[]> => {
    const { data } = await api.delete('/cart')
    return data
  },
}

export const recApi = {
  forYou: async (): Promise<Product[]> => {
    const { data } = await api.get('/recommendations/for-you')
    return data
  },
  alsoBuy: async (id: string): Promise<Product[]> => {
    const { data } = await api.get(`/recommendations/also-buy/${id}`)
    return data
  },
  similar: async (id: string): Promise<Product[]> => {
    const { data } = await api.get(`/recommendations/similar/${id}`)
    return data
  },
}

export const orderApi = {
  mine: async (): Promise<Order[]> => {
    const { data } = await api.get('/orders')
    return data
  },
  checkout: async (cartId?: string): Promise<CheckoutResult> => {
    const { data } = await api.post('/payments/checkout', null, { params: { cartId } })
    return data
  },
}

export const assistantApi = {
  chat: async (message: string): Promise<string> => {
    const { data } = await api.post('/assistant/chat', { message })
    return data.reply
  },
}

export const eventApi = {
  track: async (productId: string, type: 'VIEW' | 'CART' | 'PURCHASE'): Promise<void> => {
    await api.post('/events', { productId, type })
  },
}