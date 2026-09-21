import { useEffect, useRef, useState } from 'react'
import api, { getErrorMessage } from '../lib/api'
import Icon from '../components/Icon'

// Phase 9: maps each risk level to an accessible label + icon. Text label is ALWAYS
// shown alongside the color, never color alone - so it reads fine for colorblind users
// and doesn't rely on the emoji rendering to be understood.
const RISK_META = {
  GREEN: { label: 'General wellness', icon: 'check', className: 'risk-green' },
  YELLOW: { label: 'Consider professional evaluation', icon: 'alert', className: 'risk-yellow' },
  RED: { label: 'Seek medical attention promptly', icon: 'alert', className: 'risk-red' },
}

export default function AiChat() {
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')
  const bottomRef = useRef(null)

  useEffect(() => {
    api.get('/ai/chat/history').then((res) => {
      // History reloads only carry plain text (risk cards are shown live, not re-computed
      // after a refresh - see the Phase 9/10 completion notes for why).
      setMessages(res.data.map((m) => ({ role: m.role, content: m.content })))
    })
  }, [])

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  async function send(e) {
    e.preventDefault()
    const trimmed = input.trim()
    if (!trimmed || sending) return

    setError('')
    setMessages((prev) => [...prev, { role: 'USER', content: trimmed }])
    setInput('')
    setSending(true)

    try {
      const res = await api.post('/ai/chat', { message: trimmed })
      setMessages((prev) => [...prev, {
        role: 'ASSISTANT',
        content: res.data.message,
        riskLevel: res.data.riskLevel,
        riskTitle: res.data.riskTitle,
        possibleConsiderations: res.data.possibleConsiderations,
        recommendations: res.data.recommendations,
      }])
    } catch (err) {
      setError(getErrorMessage(err, 'The AI assistant is unavailable right now.'))
    } finally {
      setSending(false)
    }
  }

  return (
    <div className="chat-wrap">
      <div className="chat-disclaimer">
        HealthMate AI provides general wellness information and is not a substitute for professional medical advice.
      </div>

      <div className="chat-messages">
        {messages.length === 0 && (
          <div className="state-box">
            <h3>Ask me anything about your health</h3>
            <p>Try: "Suggest a dinner within my calorie target", "What workout should I do today?", or "I've been feeling tired lately."</p>
          </div>
        )}
        {messages.map((m, i) => (
          <div key={i}>
            <div className={`bubble ${m.role === 'USER' ? 'user' : 'assistant'}`}>
              {m.content}
            </div>
            {m.riskLevel && RISK_META[m.riskLevel] && (
              <RiskCard
                level={m.riskLevel}
                title={m.riskTitle}
                considerations={m.possibleConsiderations}
                recommendations={m.recommendations}
              />
            )}
          </div>
        ))}
        {sending && <div className="bubble assistant">Thinking...</div>}
        <div ref={bottomRef} />
      </div>

      {error && <div className="error-banner">{error}</div>}

      <form className="chat-input-row" onSubmit={send}>
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask HealthMate AI..."
          maxLength={1000}
        />
        <button className="btn btn-primary" disabled={sending || !input.trim()}>Send</button>
      </form>
    </div>
  )
}

// Phase 9: the actual "wellness risk" card. Deliberately calm wording throughout -
// no bold red banners, no alarming icons, text label always present next to the color.
function RiskCard({ level, title, considerations, recommendations }) {
  const meta = RISK_META[level]
  return (
    <div className={`risk-card ${meta.className}`}>
      <div className="risk-card-head">
        <Icon name={meta.icon} size={18} />
        <div>
          <span className="risk-card-label">{meta.label}</span>
          {title && <strong>{title}</strong>}
        </div>
      </div>

      {considerations?.length > 0 && (
        <div className="risk-card-section">
          <span>Possible considerations</span>
          <ul>{considerations.map((c, i) => <li key={i}>{c}</li>)}</ul>
        </div>
      )}

      {recommendations?.length > 0 && (
        <div className="risk-card-section">
          <span>General suggestions</span>
          <ul>{recommendations.map((r, i) => <li key={i}>{r}</li>)}</ul>
        </div>
      )}

      <p className="risk-card-disclaimer">
        This is general wellness information, not a diagnosis. Always consult a qualified healthcare professional for medical concerns.
      </p>
    </div>
  )
}
