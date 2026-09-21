const paths = {
  home: <><path d="m3 10 9-7 9 7"/><path d="M5 9v11h14V9"/><path d="M9 20v-6h6v6"/></>,
  calendar: <><rect x="3" y="4" width="18" height="17" rx="3"/><path d="M8 2v4M16 2v4M3 9h18"/><path d="M8 13h3M13 13h3M8 17h3"/></>,
  apple: <><path d="M12 7c-2.7-3.1-6.6-.8-6.6 3.7 0 5.2 3.2 9.3 6.6 9.3s6.6-4.1 6.6-9.3C18.6 6.2 14.7 3.9 12 7Z"/><path d="M12 6c-.1-2.2 1.2-3.6 3.3-4"/><path d="M9 3c1.1.1 2.2.6 3 1.5"/></>,
  dumbbell: <><path d="M6 8v8M3 10v4M9 6v12M15 6v12M18 8v8M21 10v4"/><path d="M9 12h6"/></>,
  chart: <><path d="M4 19V5M4 19h17"/><path d="m7 15 4-5 3 3 5-7"/><path d="M17 6h2v2"/></>,
  bot: <><rect x="4" y="7" width="16" height="13" rx="4"/><path d="M12 3v4M9 3h6"/><circle cx="9" cy="13" r="1.3"/><circle cx="15" cy="13" r="1.3"/><path d="M9 17c1.8 1.3 4.2 1.3 6 0"/></>,
  drop: <path d="M12 2.5S5.5 10 5.5 14.7a6.5 6.5 0 0 0 13 0C18.5 10 12 2.5 12 2.5Z"/>,
  heart: <path d="M20.8 8.7c0 5.5-8.8 10.5-8.8 10.5S3.2 14.2 3.2 8.7A4.7 4.7 0 0 1 12 6.2a4.7 4.7 0 0 1 8.8 2.5Z"/>,
  user: <><circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/></>,
  settings: <><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1-1.8 1.8-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.5V20h-2.6v-.1a1.7 1.7 0 0 0-1-1.5 1.7 1.7 0 0 0-1.9.3l-.1.1-1.8-1.8.1-.1a1.7 1.7 0 0 0 .3-1.9 1.7 1.7 0 0 0-1.5-1H6v-2.6h.1a1.7 1.7 0 0 0 1.5-1 1.7 1.7 0 0 0-.3-1.9l-.1-.1L9 6.7l.1.1a1.7 1.7 0 0 0 1.9.3 1.7 1.7 0 0 0 1-1.5V5h2.6v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.9-.3l.1-.1 1.8 1.8-.1.1a1.7 1.7 0 0 0-.3 1.9 1.7 1.7 0 0 0 1.5 1h.1v2.6h-.1a1.7 1.7 0 0 0-1.1 1.4Z"/></>,
  logout: <><path d="M10 17l5-5-5-5M15 12H3"/><path d="M13 4h6v16h-6"/></>,
  search: <><circle cx="10.8" cy="10.8" r="6.8"/><path d="m16 16 5 5"/></>,
  bell: <><path d="M18 9a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9"/><path d="M10 21h4"/></>,
  sun: <><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></>,
  moon: <path d="M20.5 15.2A8.5 8.5 0 0 1 8.8 3.5 8.5 8.5 0 1 0 20.5 15.2Z"/>,
  flame: <path d="M13.5 2.5c.7 3.3-1.3 4.5-2.7 6.2-1.1-1.5-.9-3-.3-4.2C7.3 7 5 9.8 5 13.2A7 7 0 0 0 19 13c0-4-2.8-7.4-5.5-10.5Z"/>,
  shoe: <><path d="M4 16.5c2.6 1.5 5.2 2.2 8.1 2.2H20c.6 0 1-.4 1-1 0-1.1-.8-2-1.9-2.2l-5.7-1.1-3.3-5.2-2.5 1.2 1.4 4.3c-1.9.4-3.3.9-5 1.8Z"/><path d="m11 9 2.4-1.5M13 11l2.5-1.5"/></>,
  sparkle: <><path d="m12 2 1.3 5.2L18 9l-4.7 1.8L12 16l-1.3-5.2L6 9l4.7-1.8L12 2Z"/><path d="m19 15 .7 2.3L22 18l-2.3.7L19 21l-.7-2.3L16 18l2.3-.7L19 15Z"/></>,
  plus: <><path d="M12 5v14M5 12h14"/></>,
  arrow: <><path d="M5 12h14M13 6l6 6-6 6"/></>,
  check: <path d="m5 12 4 4L19 6"/>,
  eye: <><path d="M2.5 12s3.5-5 9.5-5 9.5 5 9.5 5-3.5 5-9.5 5-9.5-5-9.5-5Z"/><circle cx="12" cy="12" r="2.5"/></>,
  menu: <><path d="M4 7h16M4 12h16M4 17h16"/></>,
  alert: <><path d="M12 9v4M12 16.5h.01"/><path d="M10.3 3.9 1.8 18a2 2 0 0 0 1.7 3h17a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0Z"/></>,
}

export default function Icon({ name, size = 20, strokeWidth = 1.8, className = '' }) {
  return (
    <svg className={className} width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={strokeWidth} strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      {paths[name] || paths.sparkle}
    </svg>
  )
}
