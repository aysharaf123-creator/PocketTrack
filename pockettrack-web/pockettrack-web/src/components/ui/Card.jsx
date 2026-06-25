import { T } from '../../utils/constants'

export function Card({ children, style={} }) {
  return (
    <div style={{
      background:T.surface, border:`1px solid ${T.border}`,
      borderRadius:16, padding:24, ...style,
    }}>{children}</div>
  )
}