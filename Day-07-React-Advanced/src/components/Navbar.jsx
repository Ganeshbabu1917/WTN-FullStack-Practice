
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  if (!user) return null;

  return (
    <nav className="navbar">
      <div className="nav-brand">
        Student Management System
      </div>

      <div className="nav-links">
        {user.role === "ADMIN" ? (
          <>
            <Link to="/admin">Dashboard</Link>
            <Link to="/admin/students">Students</Link>
            <Link to="/admin/courses">Courses</Link>
            <Link to="/admin/marks">Marks</Link>
            <Link to="/admin/users">Users</Link>
          </>
        ) : (
          <Link to="/student">My Dashboard</Link>
        )}
      </div>

      <div className="nav-user">
        <span>{user.name} ({user.role})</span>

        <button onClick={handleLogout}>
          Logout
        </button>
      </div>
    </nav>
  );
}
