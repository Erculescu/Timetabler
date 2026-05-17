import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Navbar = () => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    }

    if (!user) {
        return null;
    }

    return (
        <nav className="bg-white shadow mb-8">
            <div className="container mx-auto px-6 py-3 flex justify-between items-center">
                <Link to="/" className="text-xl font-bold text-gray-800">Timetabler</Link>
                <div className="flex items-center space-x-4">
                    {user.roles.includes('ROLE_ADMIN') && (
                        <Link to="/admin" className="text-gray-800 hover:text-blue-600">Admin</Link>
                    )}
                    {user.roles.includes('ROLE_PROFESSOR') && (
                        <Link to="/professor" className="text-gray-800 hover:text-blue-600">Profesor</Link>
                    )}
                    {user.roles.includes('ROLE_SECRETARY') && (
                        <Link to="/secretary" className="text-gray-800 hover:text-blue-600">Secretariat</Link>
                    )}

                    <button onClick={handleLogout} className="text-gray-800 hover:text-red-600 font-medium">
                        Deconectare
                    </button>
                    <span className="text-sm text-gray-500">({user.username})</span>
                </div>
            </div>
        </nav>
    );
}

export default Navbar;
