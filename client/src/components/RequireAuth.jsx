import { useLocation, Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const RequireAuth = ({ allowedRoles }) => {
    const { user, loading } = useAuth();
    const location = useLocation();

    if (loading) {
        return <div>Loading...</div>; // Or a spinner
    }

    const hasRole = user && user.roles && allowedRoles.some(role => user.roles.includes(role));
    // The backend returns roles like "ROLE_ADMIN", so we should check against that.
    // Or if our allowedRoles props are "ADMIN", we need to adjust.
    // Let's assume allowedRoles are passed as ["ROLE_ADMIN"] etc.

    return (
        hasRole
            ? <Outlet />
            : user
                ? <Navigate to="/unauthorized" state={{ from: location }} replace />
                : <Navigate to="/login" state={{ from: location }} replace />
    );
}

export default RequireAuth;
