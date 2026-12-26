import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import App from './App.jsx'
import './styles/global.css'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>
)
import './styles/profile.css'
import './styles/accounts.css'
import './styles/money.css'
import './styles/customer-management.css'
import './styles/admin.css'
