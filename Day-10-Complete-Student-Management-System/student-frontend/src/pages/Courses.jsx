
import CrudPage from "../components/CrudPage";

const fields = [
  {
    name: "courseId",
    label: "Course ID",
    type: "number",
    min: 1,
  },
  {
    name: "courseName",
    label: "Course Name",
    type: "text",
  },
  {
    name: "description",
    label: "Description",
    type: "text",
  },
  {
    name: "credits",
    label: "Credits",
    type: "number",
    min: 1,
  },
];

export default function Courses() {
  return (
    <CrudPage
      title="Course Management"
      endpoint="/courses"
      idKey="courseId"
      fields={fields}
    />
  );
}
