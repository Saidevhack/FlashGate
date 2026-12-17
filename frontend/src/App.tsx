import { useEffect, useState } from 'react'
import { ROUTES, renderRoute } from './config/routes'

export function App() {
  const [path, setPath] = useState(() => {
    const current = window.location.pathname
    if (current === '/') {
      window.history.replaceState(null, '', ROUTES.LOGIN)
      return ROUTES.LOGIN
    }
    return current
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
