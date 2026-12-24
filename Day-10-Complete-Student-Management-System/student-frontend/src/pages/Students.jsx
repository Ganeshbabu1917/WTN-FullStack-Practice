
import CrudPage from "../components/CrudPage";

const fields = [
  {
    name: "studentId",
    label: "Student ID",
    type: "number",
    min: 1,
  },
  {
    name: "studentName",
    label: "Student Name",
    type: "text",
  },
  {
    name: "department",
    label: "Department",
    type: "text",
  },
  {
    name: "email",
    label: "Email",
    type: "email",
  },
];

export default function Students() {
  return (
    <CrudPage
      title="Student Management"
      endpoint="/students"
      idKey="studentId"
      fields={fields}
    />
  );
}
