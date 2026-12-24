import type { ReactNode } from 'react'

interface AuthLayoutProps {
  headingId: string
  title: string
  subtitle: string
  sideContent?: ReactNode
  children: ReactNode
}

export function AuthLayout({
  headingId,
  title,
  subtitle,
  sideContent,
  children,
}: AuthLayoutProps) {
  return (
    <main className="min-h-screen grid lg:grid-cols-[1.05fr_1fr] bg-canvas">
      <section
        aria-label="FlashGate overview"
        className="fg-grid-bg hidden lg:flex flex-col justify-between bg-inverse text-inverse-text px-12 py-10 xl:px-16 xl:py-12 border-r border-secondary/30"
      >
        <div className="fg-enter flex items-center gap-3">
          <img
            src="/flashgate-icon.png"
            alt="FlashGate"
            width={32}
            height={32}
            className="h-8 w-8 rounded-[6px]"
          />
          <span className="text-lg font-bold tracking-[-0.02em]">FlashGate</span>
        </div>

        <div className="fg-enter-delayed max-w-md space-y-8">{sideContent}</div>

        <p className="fg-enter-delayed text-xs text-border-strong">
          Real-time event ticketing &middot; Fair queue &middot; Atomic seat holds
        </p>
      </section>

      <section className="flex flex-col items-center justify-center px-4 py-8 sm:px-6 lg:px-12">
        <div className="fg-enter w-full max-w-[400px]">
          <div className="mb-6 flex items-center gap-2.5 lg:hidden">
            <img
              src="/flashgate-icon.png"
              alt="FlashGate"
              width={32}
              height={32}
              className="h-8 w-8 rounded-[6px]"
            />
            <span className="text-lg font-bold tracking-[-0.02em] text-primary">
              FlashGate
            </span>
          </div>

          <div className="rounded-md border border-border-default bg-surface p-6 sm:p-8 transition-colors hover:border-border-strong">
            <header className="mb-6">
              <h1
                id={headingId}
                className="text-2xl font-bold tracking-[-0.02em] text-primary"
              >
                {title}
              </h1>
              <p className="mt-1.5 text-sm text-secondary leading-relaxed">
                {subtitle}
              </p>
            </header>

            {children}
          </div>
        </div>
      </section>
    </main>
  )
}
