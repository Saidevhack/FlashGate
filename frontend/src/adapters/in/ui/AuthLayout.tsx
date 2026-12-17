import type { ReactNode } from 'react'

interface AuthLayoutProps {
  title: string
  subtitle: string
  sideContent?: ReactNode
  children: ReactNode
}

export function AuthLayout({ title, subtitle, sideContent, children }: AuthLayoutProps) {
  return (
    <main className="min-h-screen grid lg:grid-cols-2 bg-canvas">
      <section className="hidden lg:flex flex-col justify-between bg-inverse text-inverse-text p-12">
        <div className="flex items-center gap-3">
          <img src="/flashgate-icon.png" alt="FlashGate" className="h-8 w-8" />
          <span className="text-lg font-bold tracking-[-0.02em]">FlashGate</span>
        </div>

        <div className="max-w-md space-y-6">
          {sideContent}
        </div>

        <div />
      </section>

      <section className="flex items-center justify-center px-4 py-12">
        <div className="w-full max-w-sm rounded-md border border-border-default bg-surface p-7">
          <div className="flex flex-col items-center mb-6 lg:items-start">
            <img src="/flashgate-icon.png" alt="FlashGate" className="h-10 w-10 mb-2 lg:hidden" />
            <h1 className="text-2xl font-bold tracking-[-0.02em] text-primary">
              {title}
            </h1>
            <p className="mt-1 text-sm text-secondary">{subtitle}</p>
          </div>

          {children}
        </div>
      </section>
    </main>
  )
}
