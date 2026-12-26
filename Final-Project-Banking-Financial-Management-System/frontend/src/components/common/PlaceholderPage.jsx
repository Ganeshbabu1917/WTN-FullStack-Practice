import { Construction } from 'lucide-react'

export default function PlaceholderPage({ title }) {
  return (
    <section>
      <div className="page-heading">
        <h1>{title}</h1>
        <p>Banking and Financial Management System</p>
      </div>

      <div className="panel placeholder-panel">
        <Construction size={42} />
        <h2>{title}</h2>
        <p>This module will be connected in the next development steps.</p>
      </div>
    </section>
  )
}
