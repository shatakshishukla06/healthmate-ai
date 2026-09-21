import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import api, { getErrorMessage } from '../lib/api'
import { Loading } from '../components/StatusStates'

export default function FoodTracker() {
  const [summary, setSummary] = useState(null)
  const [searchParams] = useSearchParams()
  const [query, setQuery] = useState('')
  const [results, setResults] = useState([])
  const [selectedFood, setSelectedFood] = useState(null)
  const [quantity, setQuantity] = useState(1)
  const [mealType, setMealType] = useState('BREAKFAST')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [aiInput, setAiInput] = useState('')
  const [aiResult, setAiResult] = useState(null)
  const [aiLoading, setAiLoading] = useState(false)
  const [aiError, setAiError] = useState('')
  const [aiMealType, setAiMealType] = useState('LUNCH')
  const [aiLogLoading, setAiLogLoading] = useState(false)
  const [aiLogMessage, setAiLogMessage] = useState('')

  function loadSummary() {
    api.get('/food-log/today').then((res) => setSummary(res.data)).finally(() => setLoading(false))
  }

  useEffect(loadSummary, [])

  useEffect(() => {
    const initialQuery = searchParams.get('query') || ''
    if (!initialQuery) return
    setQuery(initialQuery)
    api.get(`/foods/search?query=${encodeURIComponent(initialQuery)}`).then((res) => setResults(res.data)).catch(() => setResults([]))
  }, [searchParams])

  async function search(e) {
    e.preventDefault()
    if (!query.trim()) return
    const res = await api.get(`/foods/search?query=${encodeURIComponent(query)}`)
    setResults(res.data)
  }

  async function logFood(e) {
    e.preventDefault()
    setError('')
    try {
      await api.post('/food-log', { foodId: selectedFood.id, quantity: Number(quantity), mealType })
      setSelectedFood(null)
      setQuery('')
      setResults([])
      loadSummary()
    } catch (err) {
      setError(getErrorMessage(err, 'Could not log this food.'))
    }
  }

  async function analyzeFood(e) {
    e.preventDefault()
    if (!aiInput.trim()) return
    setAiLoading(true)
    setAiError('')
    setAiResult(null)
    try {
      const res = await api.post('/ai/food-suggestion', { input: aiInput.trim() })
      setAiResult(res.data)
    } catch (err) {
      setAiError(getErrorMessage(err, 'Food AI could not analyze this right now.'))
    } finally {
      setAiLoading(false)
    }
  }

  async function logAiFood() {
    if (!aiResult?.foodName) return
    setAiLogLoading(true)
    setAiLogMessage('')
    setAiError('')
    try {
      await api.post('/ai/food-suggestion/log', {
        foodName: aiResult.foodName,
        estimatedCalories: Number(aiResult.estimatedCalories) || 0,
        protein: Number(aiResult.protein) || 0,
        carbs: Number(aiResult.carbs) || 0,
        fat: Number(aiResult.fat) || 0,
        fiber: Number(aiResult.fiber) || 0,
        quantity: 1,
        mealType: aiMealType
      })
      setAiLogMessage(`${aiResult.foodName} was added to today's food log.`)
      loadSummary()
    } catch (err) {
      setAiError(getErrorMessage(err, 'Could not add this AI meal to your food log.'))
    } finally {
      setAiLogLoading(false)
    }
  }

  function useAiMatch() {
    if (!aiResult?.matchedFoodId) return
    setSelectedFood({ id: aiResult.matchedFoodId, name: aiResult.matchedFoodName })
  }

  if (loading) return <Loading text="Loading your food log..." />

  const pct = summary ? Math.min(100, Math.round((summary.totalCalories / summary.targetCalories) * 100)) : 0

  return (
    <div className="grid">
      <div className="card span-12" style={{ background: 'linear-gradient(135deg, rgba(99,102,241,.14), rgba(168,85,247,.10))' }}>
        <div className="card-label">✨ SMART FOOD AI</div>
        <div style={{ fontFamily: 'var(--font-serif)', fontSize: 28, fontWeight: 700, marginBottom: 6 }}>What should I eat?</div>
        <p style={{ margin: '0 0 16px', color: 'var(--text-secondary)', fontSize: 13 }}>Tell me what you ate or what ingredients you have. I’ll estimate nutrition and suggest goal-friendly options.</p>
        <form onSubmit={analyzeFood} style={{ display: 'flex', gap: 10 }}>
          <input value={aiInput} onChange={(e) => setAiInput(e.target.value)} placeholder="e.g. 2 eggs, 2 roti and curd" style={{ flex: 1 }} />
          <button className="btn btn-primary" disabled={aiLoading}>{aiLoading ? 'Analyzing...' : 'Analyze Food'}</button>
        </form>
        {aiError && <div className="error-banner" style={{ marginTop: 12 }}>{aiError}</div>}

        {aiResult && (
          <div style={{ marginTop: 18, paddingTop: 18, borderTop: '1px solid var(--border)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, alignItems: 'flex-start' }}>
              <div>
                <div className="item-name" style={{ fontSize: 18 }}>{aiResult.foodName}</div>
                <div style={{ color: 'var(--text-secondary)', fontSize: 12.5, marginTop: 4 }}>{aiResult.description}</div>
              </div>
              <span className="tag">{aiResult.goalFit} fit</span>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: 8, marginTop: 16 }}>
              {[['Calories', aiResult.estimatedCalories, 'kcal'], ['Protein', aiResult.protein, 'g'], ['Carbs', aiResult.carbs, 'g'], ['Fat', aiResult.fat, 'g'], ['Fiber', aiResult.fiber, 'g']].map(([label, value, unit]) => (
                <div key={label} className="mini-stat"><span>{label}</span><strong>{value ?? '—'}{unit}</strong></div>
              ))}
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16, marginTop: 16 }}>
              <div>
                <div className="card-label">AI NOTES</div>
                {aiResult.healthNotes?.map((x) => <div key={x} style={{ fontSize: 12.5, marginBottom: 7 }}>• {x}</div>)}
                {aiResult.suggestions?.map((x) => <div key={x} style={{ fontSize: 12.5, marginBottom: 7 }}>💡 {x}</div>)}
              </div>
              <div>
                <div className="card-label">BETTER ALTERNATIVES</div>
                {aiResult.betterAlternatives?.map((x) => <div key={x.name} style={{ fontSize: 12.5, marginBottom: 8 }}><strong>{x.name}</strong> — {x.reason}</div>)}
              </div>
            </div>
            <div style={{ display: 'flex', gap: 10, alignItems: 'center', flexWrap: 'wrap', marginTop: 14 }}>
              <select value={aiMealType} onChange={(e) => setAiMealType(e.target.value)} style={{ minWidth: 130 }}>
                <option value="BREAKFAST">Breakfast</option>
                <option value="LUNCH">Lunch</option>
                <option value="SNACK">Snack</option>
                <option value="DINNER">Dinner</option>
              </select>
              <button type="button" className="btn btn-primary" disabled={aiLogLoading} onClick={logAiFood}>
                {aiLogLoading ? 'Adding...' : '🍽️ Log This AI Food'}
              </button>
              {aiResult.matchedFoodId && (
                <button type="button" className="btn btn-ghost" onClick={useAiMatch}>Use database match</button>
              )}
            </div>
            {aiLogMessage && <div style={{ marginTop: 10, fontSize: 12.5, color: 'var(--success, #4ade80)' }}>{aiLogMessage}</div>}
          </div>
        )}
      </div>

      <div className="card span-12">
        <div className="card-label">TODAY'S TOTAL</div>
        <div style={{ fontFamily: 'var(--font-serif)', fontSize: 26, fontWeight: 700 }}>
          {summary.totalCalories} <span style={{ fontSize: 14, fontFamily: 'var(--font-sans)', color: 'var(--text-muted)' }}>/ {summary.targetCalories} kcal</span>
        </div>
        <div className="bar-track" style={{ marginTop: 10 }}><div className="bar-fill" style={{ width: `${pct}%`, background: 'var(--pink)' }} /></div>
        <div style={{ display: 'flex', gap: 20, marginTop: 12, fontSize: 12.5, color: 'var(--text-secondary)' }}>
          <span>Protein: {summary.totalProtein}g</span><span>Carbs: {summary.totalCarbs}g</span><span>Fat: {summary.totalFat}g</span>
        </div>
      </div>

      <div className="card span-6">
        <div className="card-label">LOG A FOOD</div>
        {error && <div className="error-banner">{error}</div>}
        <form onSubmit={search}>
          <div className="field"><label>Search foods</label><input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="e.g. dal, rice, paneer" /></div>
          <button className="btn btn-ghost" type="submit">Search</button>
        </form>
        {results.length > 0 && <div style={{ marginTop: 14 }}>{results.map((f) => (
          <div key={f.id} className="item-row" style={{ cursor: 'pointer' }} onClick={() => setSelectedFood(f)}>
            <div className="item-icon">🍲</div><div><div className="item-name">{f.name}</div><div className="item-meta">{f.servingDescription} · {f.calories} kcal</div></div>
            {selectedFood?.id === f.id && <span className="tag">Selected</span>}
          </div>
        ))}</div>}
        {selectedFood && <form onSubmit={logFood} style={{ marginTop: 16, paddingTop: 16, borderTop: '1px solid var(--border)' }}>
          <div className="field-row"><div className="field"><label>Servings</label><input type="number" step="0.5" min="0.5" value={quantity} onChange={(e) => setQuantity(e.target.value)} /></div>
            <div className="field"><label>Meal</label><select value={mealType} onChange={(e) => setMealType(e.target.value)}><option value="BREAKFAST">Breakfast</option><option value="LUNCH">Lunch</option><option value="SNACK">Snack</option><option value="DINNER">Dinner</option></select></div></div>
          <button className="btn btn-primary btn-block">Log {selectedFood.name}</button>
        </form>}
      </div>

      <div className="card span-6">
        <div className="card-label">LOGGED TODAY</div>
        {summary.logs.length === 0 ? <p style={{ fontSize: 13, color: 'var(--text-secondary)' }}>Nothing logged yet today.</p> : summary.logs.map((log) => (
          <div key={log.id} className="item-row"><div className="item-icon">✓</div><div><div className="item-name">{log.foodName}</div><div className="item-meta">{log.mealType} · {log.quantity} serving(s)</div></div><div className="item-value">{log.calories} kcal</div></div>
        ))}
      </div>
    </div>
  )
}
