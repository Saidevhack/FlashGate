import { useAuthStore } from '../../out/store/useAuthStore'

interface AppHeaderProps {
  onNavigate: (path: string) => void
}

/**
 * Shared top navigation bar for authenticated FlashGate pages.
 */
export function AppHeader({ onNavigate }: AppHeaderProps) {
  const user = useAuthStore((s) => s.user)
  const logout = useAuthStore((s) => s.logout)

  const handleLogout = () => {
    logout()
    onNavigate('/auth/login')
  }

  return (
    <header className="h-[56px] bg-inverse text-inverse-text border-b border-secondary/30 px-4 sm:px-6 flex items-center justify-between">
      <button
        type="button"
        onClick={() => onNavigate('/dashboard')}
        className="flex items-center gap-2.5 rounded-sm cursor-pointer focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus"
      >
        <img src="/flashgate-icon.png" alt="FlashGate" className="h-7 w-7" />
        <span className="text-base font-bold tracking-[-0.02em]">FlashGate</span>
      </button>

      <div className="flex items-center gap-3 sm:gap-4 text-sm">
        {user?.name && (
          <span className="text-border-strong hidden sm:inline truncate max-w-[180px]">
            {user.name}
          </span>
        )}
        <button
          type="button"
          onClick={handleLogout}
          className="rounded-[6px] border border-secondary/50 hover:border-border-strong px-3 py-1.5 text-xs font-medium text-inverse-text transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus"
        >
          Log out
        </button>
      </div>
    </header>
  )
}

