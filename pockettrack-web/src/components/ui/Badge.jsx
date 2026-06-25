export function Badge({ label, color }) {
  return (
    <span style={{
      display:'inline-block', padding:'2px 10px', borderRadius:99,
      fontSize:11, fontWeight:600, letterSpacing:0.3,
      background: color+'20', color,
    }}>{label}</span>
  )
}