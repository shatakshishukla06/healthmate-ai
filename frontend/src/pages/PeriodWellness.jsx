import { useEffect, useState } from 'react'
import api, { getErrorMessage } from '../lib/api'
import Icon from '../components/Icon'
import { Loading } from '../components/StatusStates'

// Phase 10: cycle tracking is purely informational and wellness-focused.
// Every calculated field is clearly labeled "(estimated)" - this is never
// framed as medically precise, and nothing here diagnoses anything.
export default function PeriodWellness() {
  const [cycle, setCycle] = useState(null)
  const [loading, setLoading] = useState(true)
  const [editing, setEditing] = useState(false)
  const [form, setForm] = useState({ periodStartDate: '', averageCycleLength: 28, symptoms: '', notes: '' })
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  function load() {
    setLoading(true)
    api.get('/cycle')
      .then((res) => { setCycle(res.data); setForm(res.data) })
      .catch(() => setCycle(null))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSaving(true)
    try {
      const res = await api.post('/cycle', {
        ...form,
        averageCycleLength: Number(form.averageCycleLength),
      })
      setCycle(res.data)
      setEditing(false)
    } catch (err) {
      setError(getErrorMessage(err, 'Could not save your cycle information.'))
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Loading text="Loading your cycle information..." />

  const showForm = editing || !cycle

  return (
    <div className="feature-page">
      <div className="feature-hero" style={{ background: 'linear-gradient(130deg,#8a4b78,#c76b9c)' }}>
        <div className="feature-icon"><Icon name="drop" size={28} /></div>
        <div>
          <span>HEALTHMATE AI</span>
          <h1>Period Wellness</h1>
          <p>A private space for cycle-aware wellness guidance. Estimates only - not a medical prediction tool.</p>
        </div>
      </div>

      {showForm ? (
        <div className="card span-12" style={{ marginTop: 16, maxWidth: 480 }}>
          <div className="card-label">{cycle ? 'UPDATE YOUR CYCLE INFO' : 'ADD YOUR CYCLE INFO'}</div>
          {error && <div className="error-banner">{error}</div>}
          <form onSubmit={handleSubmit}>
            <div className="field">
              <label>Last period start date</label>
              <input type="date" required value={form.periodStartDate || ''}
                onChange={(e) => setForm((f) => ({ ...f, periodStartDate: e.target.value }))} />
            </div>
            <div className="field">
              <label>Average cycle length (days)</label>
              <input type="number" min="15" max="60" required value={form.averageCycleLength}
                onChange={(e) => setForm((f) => ({ ...f, averageCycleLength: e.target.value }))} />
            </div>
            <div className="field">
              <label>Symptoms (optional)</label>
              <input placeholder="e.g. cramps, bloating, fatigue" value={form.symptoms || ''}
                onChange={(e) => setForm((f) => ({ ...f, symptoms: e.target.value }))} />
            </div>
            <div className="field">
              <label>Notes (optional)</label>
              <textarea rows={3} value={form.notes || ''}
                onChange={(e) => setForm((f) => ({ ...f, notes: e.target.value }))} />
            </div>
            <button className="btn btn-primary btn-block" disabled={saving}>
              {saving ? 'Saving...' : 'Save'}
            </button>
            {cycle && (
              <button type="button" className="btn btn-ghost btn-block" style={{ marginTop: 10 }} onClick={() => setEditing(false)}>
                Cancel
              </button>
            )}
          </form>
        </div>
      ) : (
        <>
          <div className="grid" style={{ marginTop: 16 }}>
            <div className="card span-4">
              <div className="card-label">LAST PERIOD</div>
              <div style={{ fontFamily: 'var(--serif)', fontSize: 20, fontWeight: 700 }}>{cycle.periodStartDate}</div>
            </div>
            <div className="card span-4">
              <div className="card-label">AVERAGE CYCLE</div>
              <div style={{ fontFamily: 'var(--serif)', fontSize: 20, fontWeight: 700 }}>{cycle.averageCycleLength} days</div>
            </div>
            <div className="card span-4">
              <div className="card-label">CURRENT PHASE</div>
              <div style={{ fontFamily: 'var(--serif)', fontSize: 16, fontWeight: 700 }}>{cycle.currentPhaseEstimate}</div>
            </div>
          </div>

          <div className="grid" style={{ marginTop: 16 }}>
            <div className="card span-6">
              <div className="card-label">ESTIMATED NEXT PERIOD</div>
              <div style={{ fontFamily: 'var(--serif)', fontSize: 20, fontWeight: 700 }}>{cycle.estimatedNextPeriodDate}</div>
              <p style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 6 }}>
                In about {cycle.daysUntilEstimatedPeriod} day(s) - this is an estimate based on your average cycle length, not a guarantee.
              </p>
            </div>
            <div className="card span-6">
              <div className="card-label">GENERAL WELLNESS SUGGESTION</div>
              <p style={{ fontSize: 13.5, lineHeight: 1.6 }}>{cycle.wellnessTip}</p>
            </div>
          </div>

          {(cycle.symptoms || cycle.notes) && (
            <div className="card span-12" style={{ marginTop: 16 }}>
              <div className="card-label">YOUR NOTES</div>
              {cycle.symptoms && <p style={{ fontSize: 13, marginBottom: 6 }}><strong>Symptoms:</strong> {cycle.symptoms}</p>}
              {cycle.notes && <p style={{ fontSize: 13 }}><strong>Notes:</strong> {cycle.notes}</p>}
            </div>
          )}

          <button className="btn btn-ghost" style={{ marginTop: 16 }} onClick={() => setEditing(true)}>
            Update cycle info
          </button>
        </>
      )}

      <div className="medical-note">
        HealthMate AI provides general wellness information for educational purposes. Cycle phase and next-period estimates are calculated approximations, not medical predictions. If you experience severe or unusual symptoms, please consult a qualified healthcare professional.
      </div>
    </div>
  )
}
