import { Navigate } from 'react-router-dom';import { getSession } from '../services/api';
export default function ProtectedRoute({children,roles}){const session=getSession();if(!session?.token)return <Navigate to="/login" replace/>;if(roles&&!roles.includes(session.user?.role))return <Navigate to="/" replace/>;return children}
