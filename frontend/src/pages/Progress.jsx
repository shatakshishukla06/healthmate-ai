import { useEffect, useState } from 'react'
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts'
import api, { getErrorMessage } from '../lib/api'
import { Loading } from '../components/StatusStates'

export default function Progress() {
  const [summary, setSummary] = useState(null)
  const [chart, setChart] = useState(null)
  const [weight, setWeight] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  function load() {
    Promise.all([api.get('/progress/summary'), api.get('/progress/chart')])
      .then(([s, c]) => { setSummary(s.data); setChart(c.data) })
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  async function logWeight(e) {
    e.preventDefault()
    setError('')
    try {
      await api.post('/progress/weight', { weightKg: Number(weight) })
      setWeight('')
      load()
    } catch (err) {
      setError(getErrorMessage(err, 'Could not save your weight entry.'))
    }
  }

  if (loading) return <Loading text="Loading your progress..." />

  return (
    <div className="grid">
      <div className="card span-3"><div className="card-label">CURRENT</div><Big value={summary.currentWeight} unit="kg" /></div>
      <div className="card span-3"><div className="card-label">STARTING</div><Big value={summary.startingWeight} unit="kg" /></div>
      <div className="card span-3"><div className="card-label">CHANGE</div><Big value={summary.weightChangeKg} unit="kg" /></div>
      <div className="card span-3"><div className="card-label">PROGRESS</div><Big value={summary.progressPercentage != null ? summary.progressPercentage : '—'} unit={summary.progressPercentage != null ? '%' : ''} /></div>

      <div className="card span-6">
        <div className="card-label">LOG TODAY'S WEIGHT</div>
        {error && <div className="error-banner">{error}</div>}
        <form onSubmit={logWeight} style={{ display: 'flex', gap: 10 }}>
          <input type="number" step="0.1" required placeholder="e.g. 67.5" value={weight} onChange={(e) => setWeight(e.target.value)} style={{ flex: 1, padding: '10px 12px', borderRadius: 10, border: '1px solid var(--border)', background: 'var(--bg)', color: 'var(--text-primary)' }} />
          <button className="btn btn-primary">Save</button>
        </form>
      </div>

      <div className="card span-6">
        <div className="card-label">LAST 7 DAYS</div>
        <div style={{ display: 'flex', gap: 20, fontSize: 13 }}>
          <span>Avg calories: {summary.avgDailyCaloriesLast7Days ?? '—'}</span>
          <span>Workouts: {summary.workoutPlansGeneratedLast7Days}</span>
          <span>Burned: {summary.totalCaloriesBurnedLast7Days} kcal</span>
        </div>
      </div>

      <div className="card span-12">
        <div className="card-label">WEIGHT TREND</div>
        <ResponsiveContainer width="100%" height={220}>
          <LineChart data={chart.weightTrend}>
            <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
            <XAxis dataKey="date" tick={{ fontSize: 11 }} />
            <YAxis tick={{ fontSize: 11 }} domain={['auto', 'auto']} />
            <Tooltip />
            <Line type="monotone" dataKey="weightKg" stroke="#EC4899" strokeWidth={2.5} dot={{ r: 3 }} />
          </LineChart>
        </ResponsiveContainer>
      </div>

      <div className="card span-6">
        <div className="card-label">CALORIE INTAKE (7 DAYS)</div>
        <ResponsiveContainer width="100%" height={180}>
          <BarChart data={chart.calorieTrend}>
            <XAxis dataKey="date" tick={{ fontSize: 10 }} />
            <YAxis tick={{ fontSize: 10 }} />
            <Tooltip />
            <Bar dataKey="totalCalories" fill="#7C3AED" radius={[6, 6, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>

      <div className="card span-6">
        <div className="card-label">CALORIES BURNED (7 DAYS)</div>
        <ResponsiveContainer width="100%" height={180}>
          <BarChart data={chart.workoutTrend}>
            <XAxis dataKey="date" tick={{ fontSize: 10 }} />
            <YAxis tick={{ fontSize: 10 }} />
            <Tooltip />
            <Bar dataKey="caloriesBurned" fill="#F59E0B" radius={[6, 6, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>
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
