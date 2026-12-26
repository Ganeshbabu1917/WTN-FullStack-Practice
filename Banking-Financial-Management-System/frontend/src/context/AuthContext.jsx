import {
  createContext,
  useContext,
  useState
} from 'react'

import api from '../api/api'

const AuthContext = createContext(null)

function getStoredUser() {
  try {
    if (!sessionStorage.getItem('banking_token')) {
      return null
    }

    return JSON.parse(
      sessionStorage.getItem('banking_user') || 'null'
    )
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(getStoredUser)

  async function login(email, password) {
    const { data } = await api.post('/auth/login', {
      email,
      password
    })

    const profile = {
      userId: data.userId,
      fullName: data.fullName,
      email: data.email,
      role: data.role
    }

    sessionStorage.setItem('banking_token', data.token)

    sessionStorage.setItem(
      'banking_user',
      JSON.stringify(profile)
    )

    setUser(profile)

    return profile
  }

  async function register(values) {
    const { data } = await api.post(
      '/auth/register',
      values
    )

    return data
  }

  function logout() {
    sessionStorage.removeItem('banking_token')
    sessionStorage.removeItem('banking_user')
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{
      user,
      login,
      register,
      logout,
      isAuthenticated: Boolean(user)
    }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
