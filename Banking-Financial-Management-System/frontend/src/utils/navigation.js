import {
  LayoutDashboard,
  Wallet,
  ArrowDownToLine,
  ArrowUpFromLine,
  ArrowLeftRight,
  Users,
  History,
  Bell,
  UserCircle,
  Landmark,
  ChartNoAxesCombined
} from 'lucide-react'

export const customerNavigation = [
  { label: 'Dashboard', path: 'dashboard', icon: LayoutDashboard },
  { label: 'My Accounts', path: 'accounts', icon: Wallet },
  { label: 'Deposit', path: 'deposit', icon: ArrowDownToLine },
  { label: 'Withdraw', path: 'withdraw', icon: ArrowUpFromLine },
  { label: 'Fund Transfer', path: 'transfer', icon: ArrowLeftRight },
  { label: 'Beneficiaries', path: 'beneficiaries', icon: Users },
  { label: 'Transactions', path: 'transactions', icon: History },
  { label: 'Notifications', path: 'notifications', icon: Bell },
  { label: 'My Profile', path: 'profile', icon: UserCircle }
]

export const adminNavigation = [
  { label: 'Dashboard', path: 'dashboard', icon: LayoutDashboard },
  { label: 'Customers', path: 'customers', icon: Users },
  { label: 'Accounts', path: 'accounts', icon: Landmark },
  { label: 'Transactions', path: 'transactions', icon: History },
  { label: 'Fund Transfers', path: 'transfers', icon: ArrowLeftRight },
  { label: 'Reports', path: 'reports', icon: ChartNoAxesCombined },
  { label: 'Notifications', path: 'notifications', icon: Bell }
]
