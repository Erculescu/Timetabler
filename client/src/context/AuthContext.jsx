import { createContext, useState, useEffect, useContext } from 'react';
import api from '../api/axios';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        // Check if user is logged in (e.g. check localStorage or call /me)
        const storedUser = localStorage.getItem('user');
        if (storedUser) {
            const userData = JSON.parse(storedUser);
            setUser(userData);
            api.defaults.headers.common['Authorization'] = userData.authHeader;
        }
        setLoading(false);
    }, []);

    const login = async (username, password) => {
        try {
            const authHeader = 'Basic ' + btoa(username + ':' + password);
            // Set header for the verification request
            api.defaults.headers.common['Authorization'] = authHeader;

            const response = await api.get('/auth/me');
            console.log('Login response:', response.data);
            if (response.status === 200) {
                const userData = { ...response.data, authHeader };
                setUser(userData);
                localStorage.setItem('user', JSON.stringify(userData));
                return userData;
            }
        } catch (error) {
            console.error("Login failed", error);
            delete api.defaults.headers.common['Authorization'];
            return null;
        }
        return null;
    };

    const logout = () => {
        setUser(null);
        localStorage.removeItem('user');
        delete api.defaults.headers.common['Authorization'];
    };

    return (
        <AuthContext.Provider value={{ user, login, logout, loading }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => useContext(AuthContext);
