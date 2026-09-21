// Small, reusable pieces every page uses instead of writing its own
// loading spinner / error box / empty state from scratch each time.

export function Loading({ text = 'Loading...' }) {
  return (
    <div className="state-box">
      <p>{text}</p>
    </div>
  )
}

export function ErrorState({ message, onRetry }) {
  return (
    <div className="state-box">
      <h3>Something went wrong</h3>
      <p>{message}</p>
      {onRetry && <button className="btn btn-ghost" onClick={onRetry}>Try again</button>}
    </div>
  )
}

export function EmptyState({ title, description, actionLabel, onAction }) {
  return (
    <div className="state-box">
      <h3>{title}</h3>
      <p>{description}</p>
      {actionLabel && <button className="btn btn-primary" onClick={onAction}>{actionLabel}</button>}
    </div>
  )
}
