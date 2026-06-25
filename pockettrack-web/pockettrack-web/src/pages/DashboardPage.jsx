import { useDashboard } from '../hooks/useDashboard'
import { StatCard } from '../components/ui/StatCard'
import { Card } from '../components/ui/Card'
import { Spinner } from '../components/ui/Spinner'
import { CAT_COLORS, T } from '../utils/constants'
import { formatCurrency } from '../utils/formatters'
import {
  AreaChart, Area, PieChart, Pie, Cell,
  XAxis, YAxis, Tooltip, ResponsiveContainer, Legend
} from 'recharts'

export function DashboardPage() {
  const { data, loading } = useDashboard()

  if (loading) return <div style={{ display:'flex', justifyContent:'center', paddingTop:80 }}><Spinner size={36}/></div>
  if (!data)   return <p style={{ color:T.muted, textAlign:'center', paddingTop:60 }}>Unable to load dashboard.</p>

  const trendData = (data.monthlyTrends || []).map(t => ({
    month:    t.month?.slice(5) || t.month,
    Income:   Number(t.totalIncome)   || 0,
    Expenses: Number(t.totalExpense)  || 0,
  }))

  const expCat = Object.entries(data.expenseByCategory || {}).map(([name, val], i) => ({ name, value: Number(val), color: CAT_COLORS[i % CAT_COLORS.length] }))
  const incCat = Object.entries(data.incomeByCategory  || {}).map(([name, val], i) => ({ name, value: Number(val), color: CAT_COLORS[i % CAT_COLORS.length] }))

  return (
    <div>
      <div style={{ marginBottom:24 }}>
        <h2 style={{ margin:0, fontSize:22, fontWeight:800, color:T.ink, letterSpacing:-0.3 }}>Overview</h2>
        <p style={{ margin:'4px 0 0', fontSize:13, color:T.muted }}>Your financial snapshot</p>
      </div>

      {/* Stat Cards */}
      <div style={{ display:'flex', gap:14, flexWrap:'wrap', marginBottom:20 }}>
        <StatCard label="Total Income"   value={data.totalIncome}  color={T.income}  icon="📈"/>
        <StatCard label="Total Expenses" value={data.totalExpense} color={T.expense} icon="📉"/>
        <StatCard label="Net Balance"    value={data.balance}
          color={Number(data.balance) >= 0 ? T.accent : T.expense} icon="💼"/>
      </div>

      {/* Trend Chart */}
      {trendData.length > 0 && (
        <Card style={{ marginBottom:20 }}>
          <h3 style={{ margin:'0 0 20px', fontSize:15, fontWeight:700 }}>6-Month Trend</h3>
          <ResponsiveContainer width="100%" height={220}>
            <AreaChart data={trendData} margin={{ top:5, right:5, bottom:5, left:-10 }}>
              <defs>
                <linearGradient id="gIn" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%"  stopColor={T.income}  stopOpacity={0.3}/>
                  <stop offset="95%" stopColor={T.income}  stopOpacity={0}/>
                </linearGradient>
                <linearGradient id="gEx" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%"  stopColor={T.expense} stopOpacity={0.3}/>
                  <stop offset="95%" stopColor={T.expense} stopOpacity={0}/>
                </linearGradient>
              </defs>
              <XAxis dataKey="month" tick={{ fontSize:11, fill:T.muted }} axisLine={false} tickLine={false}/>
              <YAxis tick={{ fontSize:11, fill:T.muted }} axisLine={false} tickLine={false}
                tickFormatter={v => v >= 1000 ? `₹${(v/1000).toFixed(0)}k` : `₹${v}`}/>
              <Tooltip formatter={val => formatCurrency(val)} contentStyle={{ borderRadius:10, border:`1px solid ${T.border}`, fontSize:12 }}/>
              <Legend/>
              <Area type="monotone" dataKey="Income"   stroke={T.income}  strokeWidth={2.5} fill="url(#gIn)"/>
              <Area type="monotone" dataKey="Expenses" stroke={T.expense} strokeWidth={2.5} fill="url(#gEx)"/>
            </AreaChart>
          </ResponsiveContainer>
        </Card>
      )}

      {/* Pie Charts */}
      <div style={{ display:'flex', gap:14, flexWrap:'wrap' }}>
        {[
          { title:'Expenses by Category', d:expCat },
          { title:'Income by Category',   d:incCat },
        ].map(({ title, d }) => d.length > 0 && (
          <Card key={title} style={{ flex:1, minWidth:260 }}>
            <h3 style={{ margin:'0 0 16px', fontSize:15, fontWeight:700 }}>{title}</h3>
            <ResponsiveContainer width="100%" height={200}>
              <PieChart>
                <Pie data={d} cx="50%" cy="50%" innerRadius={50} outerRadius={82} paddingAngle={3} dataKey="value">
                  {d.map((e, i) => <Cell key={i} fill={e.color}/>)}
                </Pie>
                <Tooltip formatter={val => formatCurrency(val)} contentStyle={{ borderRadius:10, border:`1px solid ${T.border}`, fontSize:12 }}/>
                <Legend iconType="circle" iconSize={8} wrapperStyle={{ fontSize:12 }}/>
              </PieChart>
            </ResponsiveContainer>
          </Card>
        ))}
      </div>
    </div>
  )
}