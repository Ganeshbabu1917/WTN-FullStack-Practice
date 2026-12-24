
import CrudPage from "../components/CrudPage";

const fields = [
  {
    name: "studentId",
    label: "Student ID",
    type: "number",
    min: 1,
  },
  {
    name: "courseId",
    label: "Course ID",
    type: "number",
    min: 1,
  },
  {
    name: "marks",
    label: "Marks",
    type: "number",
    min: 0,
    max: 100,
  },
];

export default function Marks() {
  return (
    <CrudPage
      title="Marks Management"
      endpoint="/marks"
      idKey="marksId"
      fields={fields}
      generatedId={true}
    />
  );
}
