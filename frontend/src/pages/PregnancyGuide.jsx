import Icon from '../components/Icon'

// Phase 10: purely informational - no persistence, no personalization beyond what
// the person reads. Explicitly never gives personalized medical treatment, never
// suggests weight loss, never prescribes exercise - only general education plus
// a clear, repeated pointer to the person's own healthcare provider.
const SECTIONS = [
  {
    icon: 'apple',
    title: 'Nutrition basics',
    body: 'A generally balanced diet during pregnancy includes a variety of vegetables, fruits, whole grains, and protein sources. Folate, iron, and calcium are commonly emphasized nutrients - your healthcare provider can advise on any supplements that are right for you specifically.',
  },
  {
    icon: 'drop',
    title: 'Hydration',
    body: 'Staying well hydrated throughout the day is generally encouraged during pregnancy. If you experience persistent nausea that affects your ability to keep fluids down, contact your healthcare provider.',
  },
  {
    icon: 'dumbbell',
    title: 'General activity',
    body: 'Gentle, low-impact movement - such as walking or prenatal-appropriate stretching - is often suitable for many pregnancies, but the right activity level varies a great deal by individual and trimester. Always confirm any exercise routine with your own healthcare provider before starting or continuing it. HealthMate AI does not prescribe pregnancy exercise plans.',
  },
  {
    icon: 'moon',
    title: 'Rest and wellbeing',
    body: 'Many people need more rest during pregnancy, and sleep position/comfort needs can change as pregnancy progresses. Listening to your body and resting when needed is generally supported general guidance.',
  },
]

const WHEN_TO_CONTACT = [
  'Severe or persistent abdominal pain',
  'Heavy bleeding',
  'Severe headaches or vision changes',
  'Reduced or absent fetal movement (if applicable to your stage)',
  'Any symptom that feels sudden, severe, or worsening',
  'Anything else that concerns you - trust your own judgment and ask',
]

export default function PregnancyGuide() {
  return (
    <div className="feature-page">
      <div className="feature-hero" style={{ background: 'linear-gradient(130deg,#4b3b86,#8e6bc7)' }}>
        <div className="feature-icon"><Icon name="heart" size={28} /></div>
        <div>
          <span>HEALTHMATE AI</span>
          <h1>Pregnancy Wellness</h1>
          <p>General educational wellness information. This is not personalized medical advice or treatment.</p>
        </div>
      </div>

      <div className="feature-cards" style={{ gridTemplateColumns: 'repeat(2, 1fr)' }}>
        {SECTIONS.map((s) => (
          <div className="feature-card" key={s.title}>
            <Icon name={s.icon} size={23} />
            <h3>{s.title}</h3>
            <p>{s.body}</p>
          </div>
        ))}
      </div>

      <div className="card span-12" style={{ marginTop: 16 }}>
        <div className="card-label">IMPORTANT CONSIDERATIONS</div>
        <ul style={{ fontSize: 13.5, lineHeight: 1.9, paddingLeft: 20 }}>
          <li>HealthMate AI does not provide personalized medical treatment or diagnosis during pregnancy.</li>
          <li>Weight-loss diets and calorie-deficit plans are not appropriate during pregnancy - this app will not generate them for a pregnant user.</li>
          <li>Any exercise, diet, or supplement decisions should be confirmed with your own healthcare provider, who knows your individual situation.</li>
        </ul>
      </div>

      <div className="card span-12" style={{ marginTop: 16, borderColor: 'var(--gold)' }}>
        <div className="card-label">WHEN TO CONTACT A HEALTHCARE PROFESSIONAL</div>
        <ul style={{ fontSize: 13.5, lineHeight: 1.9, paddingLeft: 20 }}>
          {WHEN_TO_CONTACT.map((item) => <li key={item}>{item}</li>)}
        </ul>
      </div>

      <div className="medical-note">
        HealthMate AI provides general educational wellness information only. It is not a substitute for professional medical advice, diagnosis, or treatment during pregnancy. Always follow the guidance of your own qualified healthcare provider.
      </div>
    </div>
  )
}
