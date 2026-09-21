import { Routes, Route, Navigate } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute'
import AppLayout from './components/AppLayout'

import Login from './pages/Login'
import Register from './pages/Register'
import Onboarding from './pages/Onboarding'
import Dashboard from './pages/Dashboard'
import FoodTracker from './pages/FoodTracker'
import DietPlanner from './pages/DietPlanner'
import WorkoutPlanner from './pages/WorkoutPlanner'
import Progress from './pages/Progress'
import AiChat from './pages/AiChat'
import Profile from './pages/Profile'
import PeriodWellness from './pages/PeriodWellness'
import PregnancyGuide from './pages/PregnancyGuide'
import Settings from './pages/Settings'

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      {/* Everything below requires a logged-in user */}
      <Route element={<ProtectedRoute />}>
        <Route path="/onboarding" element={<Onboarding />} />

        <Route element={<AppLayout />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/food" element={<FoodTracker />} />
          <Route path="/diet-plan" element={<DietPlanner />} />
          <Route path="/workout-plan" element={<WorkoutPlanner />} />
          <Route path="/progress" element={<Progress />} />
          <Route path="/ai-chat" element={<AiChat />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/period-wellness" element={<PeriodWellness />} />
          <Route path="/pregnancy-guide" element={<PregnancyGuide />} />
          <Route path="/settings" element={<Settings />} />
          <Route path="/my-plan" element={<DietPlanner />} />
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}
