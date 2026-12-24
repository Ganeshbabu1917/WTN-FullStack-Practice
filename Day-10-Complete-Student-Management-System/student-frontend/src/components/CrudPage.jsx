
import { useEffect, useState } from "react";
import api from "../api/axiosConfig";

export default function CrudPage({
  title,
  endpoint,
  idKey,
  fields,
  generatedId = false,
}) {
  const initialForm = Object.fromEntries(
    fields.map((field) => [field.name, ""])
  );

  const [records, setRecords] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const getError = (err) =>
    err.response?.data?.message ||
    err.response?.data?.detail ||
    "Operation failed. Please try again.";

  const fetchRecords = async () => {
    setLoading(true);

    try {
      const response = await api.get(endpoint);
      setRecords(response.data);
    } catch (err) {
      setError(getError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRecords();
  }, [endpoint]);

  const handleChange = (e) => {
    const { name, value } = e.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const resetForm = () => {
    setForm(initialForm);
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    setSaving(true);

    const payload = {};

    fields.forEach((field) => {
      payload[field.name] =
        field.type === "number"
          ? Number(form[field.name])
          : String(form[field.name]).trim();
    });

    try {
      if (editingId !== null) {
        await api.put(
          `${endpoint}/${editingId}`,
          payload
        );

        setSuccess("Record updated successfully.");
      } else {
        await api.post(endpoint, payload);
        setSuccess("Record added successfully.");
      }

      resetForm();
      await fetchRecords();
    } catch (err) {
      setError(getError(err));
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (record) => {
    setEditingId(record[idKey]);

    setForm(
      Object.fromEntries(
        fields.map((field) => [
          field.name,
          record[field.name] ?? "",
        ])
      )
    );

    setError("");
    setSuccess("");

    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this record?")) {
      return;
    }

    setError("");
    setSuccess("");

    try {
      await api.delete(`${endpoint}/${id}`);

      if (editingId === id) {
        resetForm();
      }

      setSuccess("Record deleted successfully.");
      await fetchRecords();
    } catch (err) {
      setError(getError(err));
    }
  };

  const filteredRecords = records.filter((record) =>
    Object.values(record).some((value) =>
      String(value ?? "")
        .toLowerCase()
        .includes(search.toLowerCase())
    )
  );

  return (
    <div className="page-container">
      <h1>{title}</h1>

      {error && (
        <div className="error-message">{error}</div>
      )}

      {success && (
        <div className="success-message">{success}</div>
      )}

      <div className="form-card">
        <h2>
          {editingId !== null
            ? "Update Record"
            : "Add New Record"}
        </h2>

        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            {fields.map((field) => (
              <div className="form-group" key={field.name}>
                <label htmlFor={field.name}>
                  {field.label}
                </label>

                <input
                  id={field.name}
                  name={field.name}
                  type={field.type || "text"}
                  value={form[field.name]}
                  onChange={handleChange}
                  placeholder={`Enter ${field.label}`}
                  min={field.min}
                  max={field.max}
                  step={
                    field.type === "number"
                      ? 1
                      : undefined
                  }
                  disabled={
                    editingId !== null &&
                    field.name === idKey
                  }
                  required
                />
              </div>
            ))}
          </div>

          <div className="button-group">
            <button type="submit" disabled={saving}>
              {saving
                ? "Saving..."
                : editingId !== null
                ? "Update"
                : "Add Record"}
            </button>

            {editingId !== null && (
              <button
                type="button"
                className="secondary-button"
                onClick={resetForm}
              >
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="table-header">
        <h2>All Records ({records.length})</h2>

        <input
          className="search-input"
          placeholder="Search records..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      <div className="table-container">
        <table>
          <thead>
            <tr>
              {generatedId && <th>ID</th>}

              {fields.map((field) => (
                <th key={field.name}>
                  {field.label}
                </th>
              ))}

              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {loading ? (
              <tr>
                <td
                  colSpan={
                    fields.length + (generatedId ? 2 : 1)
                  }
                >
                  Loading records...
                </td>
              </tr>
            ) : filteredRecords.length === 0 ? (
              <tr>
                <td
                  colSpan={
                    fields.length + (generatedId ? 2 : 1)
                  }
                >
                  No records found
                </td>
              </tr>
            ) : (
              filteredRecords.map((record) => (
                <tr key={record[idKey]}>
                  {generatedId && (
                    <td>{record[idKey]}</td>
                  )}

                  {fields.map((field) => (
                    <td key={field.name}>
                      {record[field.name]}
                    </td>
                  ))}

                  <td>
                    <div className="button-group">
                      <button
                        className="edit-button"
                        onClick={() => handleEdit(record)}
                      >
                        Edit
                      </button>

                      <button
                        className="delete-button"
                        onClick={() =>
                          handleDelete(record[idKey])
                        }
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
