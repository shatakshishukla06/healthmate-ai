import { useNavigate } from 'react-router-dom'
import ProfileForm from '../components/ProfileForm'
import Logo from '../components/Logo'

export default function Onboarding() {
  const navigate = useNavigate()

  return (
    <div className="auth-wrap">
      <div className="auth-card" style={{ maxWidth: 460 }}>
        <div style={{ marginBottom: 18 }}><Logo /></div>
        <h2 className="auth-title">Let's set up your profile</h2>
        <p className="auth-sub">This helps us calculate your calorie target, diet plan, and workouts.</p>

        <ProfileForm
          submitLabel="Finish setup"
          onSaved={() => navigate('/dashboard')}
        />
      </div>
    </div>
  )
}
