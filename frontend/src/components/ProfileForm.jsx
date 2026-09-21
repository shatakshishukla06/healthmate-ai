import { useState } from 'react'
import api from '../lib/api'
import { getErrorMessage } from '../lib/api'

const emptyForm = {
  age: '', gender: 'FEMALE', heightCm: '', weightKg: '', targetWeightKg: '',
  activityLevel: 'MODERATE', goal: 'WEIGHT_LOSS', fitnessLevel: 'BEGINNER',
  dietPreference: 'VEGETARIAN', allergies: '',
}

// ONE form, used by BOTH the onboarding page (new users) and the profile page
// (editing later) - so profile logic only ever lives in one place.
export default function ProfileForm({ initialData, onSaved, submitLabel = 'Save profile' }) {
  const [form, setForm] = useState(initialData || emptyForm)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const payload = {
        ...form,
        age: Number(form.age),
        heightCm: Number(form.heightCm),
        weightKg: Number(form.weightKg),
        targetWeightKg: form.targetWeightKg ? Number(form.targetWeightKg) : null,
      }
      const res = await api.put('/profile', payload)
      onSaved(res.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Could not save your profile. Please check the fields.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      {error && <div className="error-banner">{error}</div>}

      <div className="field-row">
        <div className="field">
          <label>Age</label>
          <input type="number" min="10" max="100" required value={form.age} onChange={(e) => update('age', e.target.value)} />
        </div>
        <div className="field">
          <label>Gender</label>
          <select value={form.gender} onChange={(e) => update('gender', e.target.value)}>
            <option value="FEMALE">Female</option>
            <option value="MALE">Male</option>
            <option value="OTHER">Other</option>
          </select>
        </div>
      </div>

      <div className="field-row">
        <div className="field">
          <label>Height (cm)</label>
          <input type="number" step="0.1" required value={form.heightCm} onChange={(e) => update('heightCm', e.target.value)} />
        </div>
        <div className="field">
          <label>Weight (kg)</label>
          <input type="number" step="0.1" required value={form.weightKg} onChange={(e) => update('weightKg', e.target.value)} />
        </div>
      </div>

      <div className="field-row">
        <div className="field">
          <label>Target weight (kg) - optional</label>
          <input type="number" step="0.1" value={form.targetWeightKg || ''} onChange={(e) => update('targetWeightKg', e.target.value)} />
        </div>
        <div className="field">
          <label>Goal</label>
          <select value={form.goal} onChange={(e) => update('goal', e.target.value)}>
            <option value="WEIGHT_LOSS">Weight loss</option>
            <option value="WEIGHT_GAIN">Weight gain</option>
            <option value="MAINTAIN">Maintain</option>
          </select>
        </div>
      </div>

      <div className="field-row">
        <div className="field">
          <label>Activity level</label>
          <select value={form.activityLevel} onChange={(e) => update('activityLevel', e.target.value)}>
            <option value="SEDENTARY">Sedentary</option>
            <option value="LIGHT">Light</option>
            <option value="MODERATE">Moderate</option>
            <option value="ACTIVE">Active</option>
            <option value="VERY_ACTIVE">Very active</option>
          </select>
        </div>
        <div className="field">
          <label>Fitness level</label>
          <select value={form.fitnessLevel} onChange={(e) => update('fitnessLevel', e.target.value)}>
            <option value="BEGINNER">Beginner</option>
            <option value="INTERMEDIATE">Intermediate</option>
            <option value="ADVANCED">Advanced</option>
          </select>
        </div>
      </div>

      <div className="field-row">
        <div className="field">
          <label>Diet preference</label>
          <select value={form.dietPreference} onChange={(e) => update('dietPreference', e.target.value)}>
            <option value="VEGETARIAN">Vegetarian</option>
            <option value="NON_VEGETARIAN">Non-vegetarian</option>
            <option value="VEGAN">Vegan</option>
            <option value="EGGETARIAN">Eggetarian</option>
          </select>
        </div>
        <div className="field">
          <label>Allergies (comma-separated, or "none")</label>
          <input value={form.allergies || ''} onChange={(e) => update('allergies', e.target.value)} placeholder="e.g. dairy, nuts" />
        </div>
      </div>

      <button className="btn btn-primary btn-block" disabled={loading}>
        {loading ? 'Saving...' : submitLabel}
      </button>
    </form>
  )
}
