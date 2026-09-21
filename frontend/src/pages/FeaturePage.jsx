import { Link } from 'react-router-dom'
import Icon from '../components/Icon'

export default function FeaturePage({type}){
 const data={
  period:{title:'Period Wellness',icon:'drop',desc:'A private space for cycle-aware wellness planning, self-care reminders, and educational guidance.',cards:['Cycle notes','Self-care routines','Wellness education']},
  pregnancy:{title:'Pregnancy Guide',icon:'heart',desc:'General educational wellness information for pregnancy. For medical decisions, always consult a qualified healthcare professional.',cards:['Nutrition education','Gentle activity ideas','Questions for your clinician']},
  settings:{title:'Settings',icon:'settings',desc:'Manage your HealthMate AI experience, appearance, and account preferences.',cards:['Dark / light mode','Account preferences','Privacy & wellness notice']},
 }[type]
 return <div className="feature-page"><div className="feature-hero"><div className="feature-icon"><Icon name={data.icon} size={28}/></div><div><span>HEALTHMATE AI</span><h1>{data.title}</h1><p>{data.desc}</p></div></div><div className="feature-cards">{data.cards.map((x,i)=><div className="feature-card" key={x}><Icon name={i===0?'calendar':i===1?'heart':'sparkle'} size={23}/><h3>{x}</h3><p>This module is ready for the next product phase and keeps the same visual language as your dashboard.</p></div>)}</div><div className="medical-note">HealthMate AI provides general wellness information and is not a substitute for professional medical advice.</div><Link to="/dashboard" className="btn btn-primary">Back to Dashboard <Icon name="arrow" size={16}/></Link></div>
}
