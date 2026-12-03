import { useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import { assistantApi } from '../api/hooks'

interface Msg { role: 'user' | 'ai'; text: string }

export default function Assistant() {
  const [messages, setMessages] = useState<Msg[]>([
    { role: 'ai', text: 'Hi! I can help you find products. What are you shopping for?' },
  ])
  const [input, setInput] = useState('')

  const send = useMutation({
    mutationFn: (text: string) => assistantApi.chat(text),
    onSuccess: (reply) => setMessages((m) => [...m, { role: 'ai', text: reply }]),
  })

  function submit(e: React.FormEvent) {
    e.preventDefault()
    const text = input.trim()
    if (!text) return
    setMessages((m) => [...m, { role: 'user', text }])
    setInput('')
    send.mutate(text)
  }

  return (
    <div className="mx-auto w-full md:max-w-2xl">
      <div className="card flex h-[60vh] min-h-[20rem] flex-col md:h-[32rem]">
        <div className="border-b border-slate-100 px-4 py-3 font-semibold text-slate-800">AI Shopping Assistant</div>
        <div className="flex-1 space-y-3 overflow-y-auto p-3 sm:p-4">
          {messages.map((m, i) => (
            <div key={i} className={`flex ${m.role === 'user' ? 'justify-end' : 'justify-start'}`}>
              <div className={`max-w-[85%] rounded-2xl px-3 py-2 text-sm sm:max-w-[80%] sm:px-4 ${
                m.role === 'user' ? 'bg-brand-600 text-white' : 'bg-slate-100 text-slate-700'
              }`}>{m.text}</div>
            </div>
          ))}
          {send.isPending && <div className="text-sm text-slate-400">Thinking...</div>}
        </div>
        <form onSubmit={submit} className="flex gap-2 border-t border-slate-100 p-2 sm:p-3">
          <input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask about products..."
            className="flex-1 rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-brand-500"
          />
          <button className="btn-primary px-3 sm:px-4" disabled={send.isPending}>Send</button>
        </form>
      </div>
    </div>
  )
}