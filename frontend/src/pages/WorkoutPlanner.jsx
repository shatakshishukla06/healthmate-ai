import { useEffect, useState } from 'react'
import api, { getErrorMessage } from '../lib/api'
import { Loading, EmptyState } from '../components/StatusStates'

const categoryTag = { WARMUP: 'Warm-up', MAIN: 'Main', COOLDOWN: 'Cool-down' }

export default function WorkoutPlanner() {
  const [plan, setPlan] = useState(null)
  const [loading, setLoading] = useState(true)
  const [generating, setGenerating] = useState(false)
  const [error, setError] = useState('')

  function load() {
    setLoading(true)
    api.get('/workout-plan')
      .then((res) => setPlan(res.data))
      .catch(() => setPlan(null))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  async function generate() {
    setGenerating(true)
    setError('')
    try {
      const res = await api.post('/workout-plan/generate')
      setPlan(res.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Could not generate a workout plan.'))
    } finally {
      setGenerating(false)
    }
  }

  if (loading) return <Loading text="Loading your workout plan..." />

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
          title="No workout plan yet"
          description="Generate a home workout based on your fitness level - no equipment needed."
          actionLabel={generating ? 'Generating...' : 'Generate my workout'}
          onAction={generate}
        />
      ) : (
        <>
          <div className="grid" style={{ marginBottom: 16 }}>
            <div className="card span-6">
              <div className="card-label">TOTAL DURATION</div>
              <div style={{ fontFamily: 'var(--font-serif)', fontSize: 22, fontWeight: 700 }}>{plan.totalDurationMinutes} min</div>
            </div>
            <div className="card span-6">
              <div className="card-label">CALORIES BURNED</div>
              <div style={{ fontFamily: 'var(--font-serif)', fontSize: 22, fontWeight: 700 }}>{plan.totalCaloriesBurned} kcal</div>
            </div>
          </div>

          <div className="card span-12">
            <div className="card-label">{plan.fitnessLevel} WORKOUT</div>
            {plan.items.map((item, i) => (
              <div key={i} className="item-row">
                <div className="item-icon">🏋️</div>
                <div>
                  <div className="item-name">{item.exerciseName}</div>
                  <div className="item-meta">{item.muscleGroup} · {item.durationMinutes} min · {item.instructions}</div>
                </div>
                <span className="tag">{categoryTag[item.category]}</span>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  )
}
