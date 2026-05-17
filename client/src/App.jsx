import { Routes, Route, Navigate } from 'react-router-dom';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import ProfessorDashboard from './pages/ProfessorDashboard';
import SecretaryDashboard from './pages/SecretaryDashboard';
import AdminDashboard from './pages/AdminDashboard';
import Unauthorized from './pages/Unauthorized';
import RequireAuth from './components/RequireAuth';

function App() {
    return (
        <Routes>
            <Route path="/" element={<Layout />}>
                {/* Public Routes */}
                <Route index element={<Navigate to="/login" replace />} />
                <Route path="login" element={<LoginPage />} />
                <Route path="unauthorized" element={<Unauthorized />} />

                {/* Protected Routes */}
                <Route element={<RequireAuth allowedRoles={['ROLE_PROFESSOR']} />}>
                    <Route path="professor" element={<ProfessorDashboard />} />
                </Route>

                <Route element={<RequireAuth allowedRoles={['ROLE_SECRETARY']} />}>
                    <Route path="secretary" element={<SecretaryDashboard />} />
                </Route>

                <Route element={<RequireAuth allowedRoles={['ROLE_ADMIN']} />}>
                    <Route path="admin" element={<AdminDashboard />} />
                </Route>
            </Route>
        </Routes>
    );
}

export default App;
