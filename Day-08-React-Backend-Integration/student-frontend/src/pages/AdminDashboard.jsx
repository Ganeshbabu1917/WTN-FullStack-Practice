
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import api from "../api/axiosConfig";

export default function AdminDashboard() {
  const { user } = useAuth();

  const [stats, setStats] = useState({
    students: 0,
    courses: 0,
    marks: 0,
    users: 0,
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const [students, courses, marks, users] =
          await Promise.all([
            api.get("/students"),
            api.get("/courses"),
            api.get("/marks"),
            api.get("/auth/admin/users"),
          ]);

        setStats({
          students: students.data.length,
          courses: courses.data.length,
          marks: marks.data.length,
          users: users.data.length,
        });
      } catch {
        setError("Unable to load dashboard statistics.");
      } finally {
        setLoading(false);
      }
    };

    fetchStats();
  }, []);

  return (
    <div className="page-container">
      <h1>Admin Dashboard</h1>
      <p>Welcome, {user.name}</p>

      {error && (
        <div className="error-message">{error}</div>
      )}

      <div className="dashboard-grid">
        <Link to="/admin/students" className="stat-card">
          <h3>Total Students</h3>
          <h1>{loading || error ? "--" : stats.students}</h1>
          <p>Manage student records</p>
        </Link>

        <Link to="/admin/courses" className="stat-card">
          <h3>Total Courses</h3>
          <h1>{loading || error ? "--" : stats.courses}</h1>
          <p>Manage available courses</p>
        </Link>

        <Link to="/admin/marks" className="stat-card">
          <h3>Marks Records</h3>
          <h1>{loading || error ? "--" : stats.marks}</h1>
          <p>Manage student marks</p>
        </Link>

        <Link to="/admin/users" className="stat-card">
          <h3>Registered Users</h3>
          <h1>{loading || error ? "--" : stats.users}</h1>
          <p>Manage and link student accounts</p>
        </Link>
      </div>
    </div>
  );
}
