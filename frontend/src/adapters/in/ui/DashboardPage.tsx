import { useAuthStore } from '../../out/store/useAuthStore'

interface DashboardPageProps {
  onNavigate: (path: string) => void
}

export function DashboardPage({ onNavigate }: DashboardPageProps) {
  const user = useAuthStore((s) => s.user)
  const logout = useAuthStore((s) => s.logout)

  const handleLogout = () => {
    logout()
    onNavigate('/auth/login')
  }

  return (
    <div className="min-h-screen bg-canvas">
      <header className="h-[56px] bg-inverse text-inverse-text border-b border-secondary/30 px-4 sm:px-6 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <img src="/flashgate-icon.png" alt="FlashGate" className="h-7 w-7" />
          <span className="text-base font-bold tracking-[-0.02em]">FlashGate</span>
        </div>

        <div className="flex items-center gap-4 text-sm">
          <span className="text-border-strong hidden sm:inline">{user?.name}</span>
          <button
            type="button"
            onClick={handleLogout}
            className="rounded-[6px] border border-secondary/50 px-3 py-1.5 text-xs font-medium text-inverse-text cursor-pointer"
          >
            Log out
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-[1200px] px-4 sm:px-6 py-8">
        <div className="rounded-md border border-border-default bg-surface p-6">
          <h1 className="text-2xl font-bold tracking-[-0.02em] text-primary">
            Welcome, {user?.name ?? 'User'}
          </h1>
          <p className="mt-1 text-sm text-secondary">{user?.email}</p>
        </div>
      </main>
    </div>
  )
}

