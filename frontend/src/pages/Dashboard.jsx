import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip
} from 'recharts'

import api from '../lib/api'
import { useAuth } from '../context/AuthContext'
import { Loading } from '../components/StatusStates'
import Icon from '../components/Icon'

export default function Dashboard() {
  const { user } = useAuth()
  const [profile, setProfile] = useState(null)
  const [today, setToday] = useState(null)
  const [progress, setProgress] = useState(null)
  const [chart, setChart] = useState(null)
  const [dailyLog, setDailyLog] = useState(null)
  const [loading, setLoading] = useState(true)
  const [stepsInput, setStepsInput] = useState('')
  const [logging, setLogging] = useState(false)

  function loadDailyLog() {
    api.get('/daily-log/today').then((res) => setDailyLog(res.data)).catch(() => setDailyLog(null))
  }

  useEffect(() => {
    Promise.allSettled([
      api.get('/profile'),
      api.get('/food-log/today'),
      api.get('/progress/summary'),
      api.get('/progress/chart'),
      api.get('/daily-log/today')
    ])
      .then(([p, f, pr, c, d]) => {
        if (p.status === 'fulfilled') setProfile(p.value.data)
        if (f.status === 'fulfilled') setToday(f.value.data)
        if (pr.status === 'fulfilled') setProgress(pr.value.data)
        if (c.status === 'fulfilled') setChart(c.value.data)
        if (d.status === 'fulfilled') setDailyLog(d.value.data)
      })
      .finally(() => setLoading(false))
  }, [])

  // FIX: profile has no "fullName" field (name lives in the auth session, not the
  // profile calculations response) - this previously always fell back to a hardcoded name.
  const name = user?.fullName || 'there'

  const calories = today?.totalCalories ?? 0
  const calorieTarget = today?.targetCalories ?? profile?.targetCalories ?? 2000

  const protein = today?.totalProtein ?? 0
  // FIX: the real field from the backend is "proteinGrams" - this previously always
  // fell back to a hardcoded 100g target regardless of the user's actual calculation.
  const proteinTarget = profile?.proteinGrams ?? 100

  const calPct = Math.min(100, Math.round((calories / Math.max(calorieTarget, 1)) * 100))
  const proteinPct = Math.min(100, Math.round((protein / Math.max(proteinTarget, 1)) * 100))

  const waterMl = dailyLog?.waterMl ?? 0
  const waterTargetMl = dailyLog?.waterTargetMl ?? 2500
  const waterPct = Math.min(100, Math.round((waterMl / waterTargetMl) * 100))

  const steps = dailyLog?.steps ?? 0
  const stepsTarget = dailyLog?.stepsTarget ?? 10000
  const stepsPct = Math.min(100, Math.round((steps / stepsTarget) * 100))

  const trend = chart?.weightTrend || []
  const meals = useMemo(() => (today?.logs || []).slice(0, 4), [today])

  // FIX: this used to be 4 hardcoded "done" checkmarks regardless of real activity.
  // Now it's computed from real food-log data already returned by /progress/chart -
  // a day counts as "done" if any calories were actually logged that day.
  const weekDays = useMemo(() => {
    const calorieTrend = chart?.calorieTrend || []
    const loggedDates = new Set(calorieTrend.filter((d) => d.totalCalories > 0).map((d) => d.date))
    const days = []
    for (let i = 6; i >= 0; i--) {
      const d = new Date()
      d.setDate(d.getDate() - i)
      const iso = d.toISOString().slice(0, 10)
      days.push({ label: d.toLocaleDateString('en-US', { weekday: 'short' }).slice(0, 3), done: loggedDates.has(iso) })
    }
    return days
  }, [chart])

  const streak = useMemo(() => {
    let count = 0
    for (let i = weekDays.length - 1; i >= 0; i--) {
      if (weekDays[i].done) count++
      else break
    }
    return count
  }, [weekDays])

  async function logWater(amountMl) {
    setLogging(true)
    try {
      const res = await api.post('/daily-log/water', { amountMl })
      setDailyLog(res.data)
    } finally {
      setLogging(false)
    }
  }

  async function saveSteps(e) {
    e.preventDefault()
    if (!stepsInput) return
    setLogging(true)
    try {
      const res = await api.post('/daily-log/steps', { steps: Number(stepsInput) })
      setDailyLog(res.data)
      setStepsInput('')
    } finally {
      setLogging(false)
    }
  }

  if (loading) {
    return <Loading text="Preparing your wellness dashboard..." />
  }

  return (
    <div className="dashboard-page">

      {/* WELCOME */}
      <section className="welcome-row">
        <div className="welcome-banner">
          <div>
            <h1>Good day, {name}! <span>👋</span></h1>
            <p>Small steps today, a healthier tomorrow.</p>
          </div>
          <div className="banner-leaves">⌁</div>
        </div>

        <div className="quote-card">
          <small>
            {new Date().toLocaleDateString('en-IN', { weekday: 'short', day: '2-digit', month: 'short', year: 'numeric' })}
          </small>
          <p>"Consistency today creates the lifestyle you love."</p>
        </div>

        <Link to="/food" className="log-food-btn">
          <Icon name="plus" size={18} />
          Log Food
        </Link>
      </section>

      {/* METRICS */}
      <section className="metric-grid">
        <Metric icon="flame" title="Calories" value={calories.toLocaleString()} target={`${calorieTarget.toLocaleString()} kcal`} pct={calPct} tone="pink" />
        <Metric icon="dumbbell" title="Protein" value={`${Math.round(protein)}g`} target={`/${Math.round(proteinTarget)}g`} pct={proteinPct} tone="purple" />
        <Metric icon="drop" title="Water" value={`${(waterMl / 1000).toFixed(1)}L`} target={`/ ${(waterTargetMl / 1000).toFixed(1)}L`} pct={waterPct} tone="blue" />
        <Metric icon="shoe" title="Steps" value={steps.toLocaleString()} target={`/ ${stepsTarget.toLocaleString()}`} pct={stepsPct} tone="gold" />
      </section>

      {/* QUICK LOG: water + steps - real backend-connected actions, replacing the old fake "0" placeholders */}
      <section className="quick-log-row">
        <div className="quick-log-card">
          <span>Log water</span>
          <div className="quick-log-actions">
            <button className="btn btn-ghost" disabled={logging} onClick={() => logWater(250)}>+250ml</button>
            <button className="btn btn-ghost" disabled={logging} onClick={() => logWater(500)}>+500ml</button>
          </div>
        </div>
        <form className="quick-log-card" onSubmit={saveSteps}>
          <span>Log today's steps</span>
          <div className="quick-log-actions">
            <input type="number" min="0" placeholder="e.g. 6500" value={stepsInput} onChange={(e) => setStepsInput(e.target.value)} />
            <button className="btn btn-primary" disabled={logging || !stepsInput}>Save</button>
          </div>
        </form>
      </section>

      {/* MAIN DASHBOARD GRID */}
      <section className="dashboard-grid">
        <div className="panel meals-panel">
          <div className="panel-head">
            <h2><Icon name="sparkle" size={18} />Today's Meals</h2>
            <Link to="/food">View all<Icon name="arrow" size={16} /></Link>
          </div>
          <div className="meal-list">
            {meals.length ? (
              meals.map((m, i) => <Meal key={m.id || i} name={m.foodName} meal={m.mealType} kcal={m.calories} done />)
            ) : (
              <div className="empty-dashboard">No meals logged yet. <Link to="/food">Log your first meal →</Link></div>
            )}
          </div>
          <div className="meal-mood">
            <div className="botanical">❧</div>
            <p>Good<br />Food<br />Brighter<br />Mood ♥</p>
          </div>
        </div>

        <div className="panel streak-panel">
          <div className="streak-top">
            <div className="calendar-icon"><Icon name="calendar" size={25} /><b>{streak}</b></div>
            <div>
              <h2>Day streak <span>🔥</span></h2>
              <p>{streak > 0 ? "Keep it up — don't break the chain!" : 'Log a meal today to start your streak.'}</p>
            </div>
          </div>
          <div className="week">
            {weekDays.map((d, i) => <span key={i} className={d.done ? 'done' : ''}>{d.done ? '✓' : '•'}</span>)}
            <div>{weekDays.map((d, i) => <i key={i}>{d.label}</i>)}</div>
          </div>
        </div>

        <div className="panel progress-panel">
          <div className="panel-head">
            <h2><Icon name="chart" size={18} />Weight Progress</h2>
          </div>
          <div className="weight-head">
            <strong>{progress?.currentWeight ?? '—'} kg</strong>
            <span>{progress?.weightChangeKg != null ? `${progress.weightChangeKg > 0 ? '+' : ''}${progress.weightChangeKg} kg change` : 'Start tracking today'}</span>
          </div>
          <div className="chart-wrap">
            {trend.length ? (
              <ResponsiveContainer width="100%" height={190}>
                <LineChart data={trend}>
                  <CartesianGrid stroke="var(--grid-line)" strokeDasharray="3 4" />
                  <XAxis dataKey="date" tick={{ fontSize: 10, fill: 'var(--text-muted)' }} />
                  <YAxis tick={{ fontSize: 10, fill: 'var(--text-muted)' }} domain={['auto', 'auto']} />
                  <Tooltip contentStyle={{ background: 'var(--card)', border: '1px solid var(--border)', borderRadius: 12, color: 'var(--text-primary)' }} />
                  <Line type="monotone" dataKey="weightKg" stroke="var(--pink)" strokeWidth={3} dot={{ r: 3, strokeWidth: 2 }} />
                </LineChart>
              </ResponsiveContainer>
            ) : (
              <div className="chart-empty">Add more weight entries to see your trend.</div>
            )}
          </div>
        </div>

        <div className="panel ai-panel">
          <div className="panel-head"><h2><Icon name="sparkle" size={18} />AI Wellness Assistant</h2></div>
          <div className="ai-content">
            <div className="ai-prompts">
              <button onClick={() => { window.location.href = '/ai-chat' }}>Give me a high protein diet plan<Icon name="arrow" size={16} /></button>
              <button onClick={() => { window.location.href = '/ai-chat' }}>Suggest a 20-min home workout<Icon name="arrow" size={16} /></button>
              <button onClick={() => { window.location.href = '/ai-chat' }}>How can I improve my sleep?<Icon name="arrow" size={16} /></button>
              <Link to="/ai-chat" className="ai-input">Ask anything...<span>➤</span></Link>
            </div>
            <div className="ai-bot">
              <Icon name="bot" size={62} />
              <small>Here for a<br />Healthier You ♡</small>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}

function Metric({ icon, title, value, target, pct, tone }) {
  return (
    <div className={`metric-card ${tone}`}>
      <div className="metric-ring" style={{ '--pct': `${pct * 3.6}deg` }}>
        <div><Icon name={icon} size={31} /></div>
      </div>
      <div className="metric-copy">
        <span>{title}</span>
        <strong>{value}</strong>
        <small>{target}</small>
      </div>
      <b className="metric-pct">{pct}%</b>
    </div>
  )
}

function Meal({ name, meal, kcal, done }) {
  return (
    <div className="meal-row">
      <div className="meal-thumb">
        {meal === 'BREAKFAST' ? '🥣' : meal === 'LUNCH' ? '🥗' : meal === 'DINNER' ? '🍲' : '🍎'}
      </div>
      <div>
        <strong>{name}</strong>
        <span>{meal?.toLowerCase()} · {kcal} kcal</span>
      </div>
      <span className={`meal-check ${done ? 'done' : ''}`}>{done ? '✓' : '+'}</span>
    </div>
  )
}
