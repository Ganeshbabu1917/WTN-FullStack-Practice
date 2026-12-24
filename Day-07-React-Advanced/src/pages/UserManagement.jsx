
import { useEffect, useState } from "react";
import api from "../api/axiosConfig";

export default function UserManagement() {
  const [users, setUsers] = useState([]);
  const [students, setStudents] = useState([]);
  const [selectedIds, setSelectedIds] = useState({});
  const [search, setSearch] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(true);
  const [linkingId, setLinkingId] = useState(null);

  const fetchData = async () => {
    setLoading(true);

    try {
      const [usersRes, studentsRes] = await Promise.all([
        api.get("/auth/admin/users"),
        api.get("/students"),
      ]);

      setUsers(usersRes.data);
      setStudents(studentsRes.data);
    } catch {
      setError("Unable to load users and students.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleLink = async (userId) => {
    setError("");
    setSuccess("");

    const studentId = Number(selectedIds[userId]);

    if (!Number.isInteger(studentId) || studentId <= 0) {
      setError("Please select a student record.");
      return;
    }

    setLinkingId(userId);

    try {
      await api.put(
        `/auth/admin/users/${userId}/link-student`,
        { studentId }
      );

      setSuccess(
        "Student account linked successfully. " +
        "The student must log in again."
      );

      await fetchData();
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to link student account."
      );
    } finally {
      setLinkingId(null);
    }
  };

  const filteredUsers = users.filter((user) =>
    `${user.name} ${user.email} ${user.role}`
      .toLowerCase()
      .includes(search.toLowerCase())
  );

  return (
    <div className="page-container">
      <h1>User Management</h1>

      <div className="info-message">
        Link registered student accounts to existing
        student records. Both email addresses must match.
      </div>

      {error && (
        <div className="error-message">{error}</div>
      )}

      {success && (
        <div className="success-message">{success}</div>
      )}

      <div className="table-header">
        <h2>Registered Users ({users.length})</h2>

        <input
          className="search-input"
          placeholder="Search users..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>User ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Role</th>
              <th>Student ID</th>
              <th>Account Linking</th>
            </tr>
          </thead>

          <tbody>
            {loading ? (
              <tr>
                <td colSpan="6">Loading users...</td>
              </tr>
            ) : filteredUsers.length === 0 ? (
              <tr>
                <td colSpan="6">No users found</td>
              </tr>
            ) : (
              filteredUsers.map((user) => {
                const matchingStudents = students.filter(
                  (student) =>
                    student.email?.trim().toLowerCase() ===
                      user.email?.trim().toLowerCase() &&
                    !users.some(
                      (other) =>
                        other.studentId === student.studentId
                    )
                );

                return (
                  <tr key={user.id}>
                    <td>{user.id}</td>
                    <td>{user.name}</td>
                    <td>{user.email}</td>

                    <td>
                      <span className="role-badge">
                        {user.role}
                      </span>
                    </td>

                    <td>
                      {user.studentId ?? "Not linked"}
                    </td>

                    <td>
                      {user.role === "ADMIN" ? (
                        "Not applicable"
                      ) : user.studentId ? (
                        <span className="linked-status">
                          Linked
                        </span>
                      ) : matchingStudents.length === 0 ? (
                        "No matching student record"
                      ) : (
                        <div className="button-group">
                          <select
                            value={selectedIds[user.id] || ""}
                            onChange={(e) =>
                              setSelectedIds((previous) => ({
                                ...previous,
                                [user.id]: e.target.value,
                              }))
                            }
                          >
                            <option value="">
                              Select Student
                            </option>

                            {matchingStudents.map((student) => (
                              <option
                                key={student.studentId}
                                value={student.studentId}
                              >
                                {student.studentId} -{" "}
                                {student.studentName}
                              </option>
                            ))}
                          </select>

                          <button
                            disabled={linkingId !== null}
                            onClick={() => handleLink(user.id)}
                          >
                            {linkingId === user.id
                              ? "Linking..."
                              : "Link"}
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
