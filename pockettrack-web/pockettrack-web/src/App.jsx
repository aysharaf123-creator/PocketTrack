import { Routes, Route, Navigate, Outlet } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import { Sidebar } from './components/Sidebar'
import { MobileNav } from './components/MobileNav'
import { LoginPage } from './pages/LoginPage'
import { RegisterPage } from './pages/RegisterPage'
import { DashboardPage } from './pages/DashboardPage'
import { TransactionsPage } from './pages/TransactionsPage'
import { ProfilePage } from './pages/ProfilePage'

function PrivateLayout() {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace/>
  return (
    <div style={{ display:'flex', minHeight:'100vh' }}>
      {/* Desktop sidebar — hidden via CSS on mobile */}
      <div className="sidebar-wrapper">
        <Sidebar/>
      </div>

      {/* Page content */}
      <main className="main-content">
        <Outlet/>
      </main>

      {/* Mobile bottom nav — shown via CSS on mobile */}
      <div className="mobile-nav-wrapper">
        <MobileNav/>
      </div>

      <style>{`
        .sidebar-wrapper { display:block; }
        .main-content    { margin-left:224px; flex:1; padding:32px 28px; min-height:100vh; box-sizing:border-box; }
        .mobile-nav-wrapper { display:none; }
        @media(max-width:768px){
          .sidebar-wrapper    { display:none; }
          .main-content       { margin-left:0; padding:20px 16px 88px; }
          .mobile-nav-wrapper { display:block; }
        }
      `}</style>
    </div>
  )
}

function PublicRoute() {
  const { user } = useAuth()
  if (user) return <Navigate to="/" replace/>
  return <Outlet/>
}

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route element={<PublicRoute/>}>
          <Route path="/login"    element={<LoginPage/>}/>
          <Route path="/register" element={<RegisterPage/>}/>
        </Route>
        <Route element={<PrivateLayout/>}>
          <Route path="/"         element={<DashboardPage/>}/>
          <Route path="/expenses" element={<TransactionsPage type="expense"/>}/>
          <Route path="/income"   element={<TransactionsPage type="income"/>}/>
          <Route path="/profile"  element={<ProfilePage/>}/>
        </Route>
        <Route path="*" element={<Navigate to="/" replace/>}/>
      </Routes>
    </AuthProvider>
  )
}