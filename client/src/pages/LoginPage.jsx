import { useRef, useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate, useLocation } from 'react-router-dom';

const LoginPage = () => {
    const { login } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();
    const from = location.state?.from?.pathname || "/";

    const userRef = useRef();
    const errRef = useRef();

    const [user, setUser] = useState('');
    const [pwd, setPwd] = useState('');
    const [errMsg, setErrMsg] = useState('');

    useEffect(() => {
        userRef.current.focus();
    }, [])

    useEffect(() => {
        setErrMsg('');
    }, [user, pwd])

    const handleSubmit = async (e) => {
        e.preventDefault();

        const userData = await login(user, pwd);
        if (userData) {
            setUser('');
            setPwd('');

            let destination = from;
            // If the user came from root or login directly, or if "from" is just "/"
            if (destination === '/' || destination === '/login') {
                const roles = userData.roles || [];
                if (roles.includes('ROLE_ADMIN')) {
                    destination = '/admin';
                } else if (roles.includes('ROLE_SECRETARY')) {
                    destination = '/secretary';
                } else if (roles.includes('ROLE_PROFESSOR')) {
                    destination = '/professor';
                }
            }

            navigate(destination, { replace: true });
        } else {
            setErrMsg('Autentificare Eșuată');
        }
    }

    return (
        <div className="min-h-screen bg-gray-100 font-sans flex flex-col">
            <header className="bg-secondary text-primary p-6 text-center text-3xl font-bold shadow-md w-full">
                Platforma Digitală de Planificare a Utilizării Sălilor de Curs: Autentificare
            </header>
            <div className="flex-grow flex justify-center items-center">
                <div className="bg-white p-10 rounded-xl shadow-lg w-full max-w-md border border-gray-200">
                    <h1 className="text-3xl font-bold mb-8 text-center text-secondary">Intră în Cont</h1>

                    <p ref={errRef} className={errMsg ? "bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded relative mb-4" : "hidden"} aria-live="assertive">{errMsg}</p>

                    <form onSubmit={handleSubmit} className="flex flex-col gap-4">
                        <div>
                            <label htmlFor="username" className="block text-gray-700 text-sm font-bold mb-2">Nume Utilizator:</label>
                            <input
                                type="text"
                                id="username"
                                ref={userRef}
                                autoComplete="off"
                                onChange={(e) => setUser(e.target.value)}
                                value={user}
                                required
                                className="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline"
                            />
                        </div>

                        <div>
                            <label htmlFor="password" className="block text-gray-700 text-sm font-bold mb-2">Parolă:</label>
                            <input
                                type="password"
                                id="password"
                                onChange={(e) => setPwd(e.target.value)}
                                value={pwd}
                                required
                                className="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline"
                            />
                        </div>

                        <button className="btn btn-primary w-full">Intră în Cont</button>
                    </form>
                </div>
            </div>
        </div>
    )
}

export default LoginPage
