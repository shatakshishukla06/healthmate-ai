import { useEffect, useState } from 'react'
import api, { getErrorMessage } from '../lib/api'
import { Loading, EmptyState } from '../components/StatusStates'

const mealIcons = { BREAKFAST: '🌅', LUNCH: '☀️', SNACK: '🍎', DINNER: '🌙' }

export default function DietPlanner() {
  const [plan, setPlan] = useState(null)
  const [loading, setLoading] = useState(true)
  const [generating, setGenerating] = useState(false)
  const [error, setError] = useState('')

  function load() {
    setLoading(true)
    api.get('/diet-plan')
      .then((res) => setPlan(res.data))
      .catch(() => setPlan(null))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  async function generate() {
    setGenerating(true)
    setError('')
    try {
      const res = await api.post('/diet-plan/generate')
      setPlan(res.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Could not generate a diet plan.'))
    } finally {
      setGenerating(false)
    }
  }

  if (loading) return <Loading text="Loading your diet plan..." />

  return (
    <div>
      {error && <div className="error-banner">{error}</div>}

      <div style={{ marginBottom: 18 }}>
        <button className="btn btn-primary" onClick={generate} disabled={generating}>
          {generating ? 'Generating...' : plan ? 'Regenerate plan' : 'Generate plan'}
        </button>
      </div>

      {!plan ? (
        <EmptyState
          title="No diet plan yet"
          description="Generate a personalized plan based on your calorie target, diet preference, and allergies."
          actionLabel={generating ? 'Generating...' : 'Generate my plan'}
          onAction={generate}
        />
      ) : (
        <>
          <div className="grid" style={{ marginBottom: 16 }}>
            <div className="card span-3"><div className="card-label">TARGET</div><Big value={`${plan.targetCalories}`} unit="kcal" /></div>
            <div className="card span-3"><div className="card-label">TOTAL</div><Big value={`${plan.totalCalories}`} unit="kcal" /></div>
            <div className="card span-3"><div className="card-label">PROTEIN</div><Big value={`${plan.totalProtein}`} unit="g" /></div>
            <div className="card span-3"><div className="card-label">CARBS / FAT</div><Big value={`${plan.totalCarbs}/${plan.totalFat}`} unit="g" /></div>
          </div>

          <div className="grid">
            {['BREAKFAST', 'LUNCH', 'SNACK', 'DINNER'].map((meal) => {
              const item = plan.items.find((i) => i.mealType === meal)
              if (!item) return null
              return (
                <div className="card span-6" key={meal}>
                  <div className="card-label">{mealIcons[meal]} {meal}</div>
                  <div style={{ fontFamily: 'var(--font-serif)', fontSize: 18, fontWeight: 600 }}>{item.foodName}</div>
                  <div style={{ fontSize: 12.5, color: 'var(--text-secondary)', marginTop: 4 }}>{item.quantity} serving(s) · {item.calories} kcal</div>
                  <div style={{ fontSize: 11.5, color: 'var(--text-muted)', marginTop: 8 }}>
                    P {item.protein}g · C {item.carbs}g · F {item.fat}g
                  </div>
                </div>
              )
            })}
          </div>
        </>
      )}
    </div>
  )
}

function Big({ value, unit }) {
  return (
    <div style={{ fontFamily: 'var(--font-serif)', fontSize: 22, fontWeight: 700 }}>
      {value} <span style={{ fontSize: 12, fontFamily: 'var(--font-sans)', color: 'var(--text-muted)' }}>{unit}</span>
    </div>
  )
}
