
import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import api from "../api/axiosConfig";

export default function StudentDashboard() {
  const { user } = useAuth();

  const [student, setStudent] = useState(null);
  const [marks, setMarks] = useState([]);
  const [courses, setCourses] = useState([]);
  const [total, setTotal] = useState(0);
  const [average, setAverage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!user.studentId) {
      setLoading(false);
      return;
    }

    const fetchDashboard = async () => {
      try {
        const id = user.studentId;

        const [studentRes, marksRes, coursesRes,
          totalRes, averageRes] = await Promise.all([
          api.get(`/students/${id}`),
          api.get(`/marks/student/${id}`),
          api.get("/courses"),
          api.get(`/marks/total/${id}`),
          api.get(`/marks/average/${id}`),
        ]);

        setStudent(studentRes.data);
        setMarks(marksRes.data);
        setCourses(coursesRes.data);
        setTotal(totalRes.data);
        setAverage(averageRes.data);
      } catch {
        setError("Unable to load student dashboard.");
      } finally {
        setLoading(false);
      }
    };

    fetchDashboard();
  }, [user.studentId]);

  const getCourseName = (courseId) => {
    const course = courses.find(
      (c) => c.courseId === courseId
    );

    return course?.courseName || `Course ${courseId}`;
  };

  return (
    <div className="page-container">
      <h1>Student Dashboard</h1>
      <p>Welcome, {user.name}</p>

      {!user.studentId ? (
        <div className="info-message">
          Your account has not been linked to a student
          record yet. Please contact the administrator.
          After linking, log out and log in again.
        </div>
      ) : loading ? (
        <p>Loading dashboard...</p>
      ) : error ? (
        <div className="error-message">{error}</div>
      ) : (
        <>
          <div className="profile-card">
            <h2>My Profile</h2>
            <p>Student ID: {student?.studentId}</p>
            <p>Name: {student?.studentName}</p>
            <p>Department: {student?.department}</p>
            <p>Email: {student?.email}</p>
          </div>

          <div className="dashboard-grid">
            <div className="stat-card">
              <h3>Total Marks</h3>
              <h1>{total}</h1>
            </div>

            <div className="stat-card">
              <h3>Average Marks</h3>
              <h1>{Number(average).toFixed(2)}%</h1>
            </div>

            <div className="stat-card">
              <h3>Assessed Courses</h3>
              <h1>{marks.length}</h1>
            </div>
          </div>

          <h2>My Marks</h2>

          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Course ID</th>
                  <th>Course Name</th>
                  <th>Marks</th>
                  <th>Result</th>
                </tr>
              </thead>

              <tbody>
                {marks.length === 0 ? (
                  <tr>
                    <td colSpan="4">No marks available</td>
                  </tr>
                ) : (
                  marks.map((mark) => (
                    <tr key={mark.marksId}>
                      <td>{mark.courseId}</td>
                      <td>{getCourseName(mark.courseId)}</td>
                      <td>{mark.marks}/100</td>
                      <td>
                        {mark.marks >= 40 ? "Pass" : "Fail"}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}
