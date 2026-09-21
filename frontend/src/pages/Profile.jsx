import { useEffect, useState } from 'react'
import api, { getErrorMessage } from '../lib/api'
import ProfileForm from '../components/ProfileForm'
import { Loading, ErrorState } from '../components/StatusStates'

export default function Profile() {
  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [saved, setSaved] = useState(false)

  function load() {
    setLoading(true)
    setError('')
    api.get('/profile')
      .then((res) => setProfile(res.data))
      .catch((err) => setError(getErrorMessage(err, 'Could not load your profile.')))
      .finally(() => setLoading(false))
  }

  useEffect(load, [])

  if (loading) return <Loading text="Loading your profile..." />
  if (error) return <ErrorState message={error} onRetry={load} />

  return (
    <div className="grid">
      <div className="card span-6">
        <div className="card-label">YOUR NUMBERS</div>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <Stat label="BMI" value={`${profile.bmi} (${profile.bmiCategory})`} />
          <Stat label="BMR" value={`${profile.bmr} kcal/day`} />
          <Stat label="TDEE" value={`${profile.tdee} kcal/day`} />
          <Stat label="Daily target" value={`${profile.targetCalories} kcal`} />
          <Stat label="Macros" value={`P ${profile.proteinGrams}g · C ${profile.carbsGrams}g · F ${profile.fatGrams}g`} />
        </div>
      </div>

      <div className="card span-6">
        <div className="card-label">EDIT PROFILE</div>
        {saved && <div className="error-banner" style={{ background: 'var(--teal-soft)', color: 'var(--teal)' }}>Profile updated.</div>}
        <ProfileForm
          initialData={profile}
          onSaved={(updated) => { setProfile(updated); setSaved(true); setTimeout(() => setSaved(false), 2500) }}
        />
      </div>
    </div>
  )
}

function Stat({ label, value }) {
  return (
    <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13.5 }}>
      <span style={{ color: 'var(--text-secondary)' }}>{label}</span>
      <span style={{ fontWeight: 700 }}>{value}</span>
    </div>
  )
}
