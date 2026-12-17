import { useEffect, useState } from 'react'
import { ROUTES, renderRoute } from './config/routes'

const VALID_PATHS = new Set<string>(Object.values(ROUTES))

export function App() {
  const [path, setPath] = useState(() => {
    const current = window.location.pathname
    if (VALID_PATHS.has(current)) {
      return current
    }
    window.history.replaceState(null, '', ROUTES.LOGIN)
    return ROUTES.LOGIN
  })

  useEffect(() => {
    const onPopState = () => setPath(window.location.pathname)
    window.addEventListener('popstate', onPopState)
    return () => window.removeEventListener('popstate', onPopState)
  }, [])

  const navigate = (nextPath: string) => {
    if (nextPath !== path) {
      window.history.pushState(null, '', nextPath)
      setPath(nextPath)
    }
  }

  return <>{renderRoute(path, navigate)}</>
}

export default App
