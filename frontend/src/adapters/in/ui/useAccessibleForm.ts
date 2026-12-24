import { useEffect, useRef } from 'react'

type ValidatableElement = HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement

function isValidatable(el: EventTarget | null): el is ValidatableElement {
  return (
    el instanceof HTMLInputElement ||
    el instanceof HTMLSelectElement ||
    el instanceof HTMLTextAreaElement
  )
}

function spokenText(node: Node): string {
  const copy = node.cloneNode(true)
  if (copy instanceof Element || copy instanceof DocumentFragment) {
    copy.querySelectorAll('[aria-hidden="true"]').forEach((n) => n.remove())
    copy.querySelectorAll('[role="img"][aria-label]').forEach((n) => {
      n.replaceWith(`${n.getAttribute('aria-label')}: `)
    })
  }
  return (copy.textContent || '').replace(/\s+/g, ' ').trim()
}

function linkError(el: ValidatableElement, shown: boolean) {
  const errorId = el.dataset.error
  if (!errorId) return
  const ids = (el.getAttribute('aria-describedby') || '')
    .split(/\s+/)
    .filter((id) => id && id !== errorId)
  if (shown) ids.push(errorId)
  if (ids.length > 0) el.setAttribute('aria-describedby', ids.join(' '))
  else el.removeAttribute('aria-describedby')
}

export function useAccessibleForm<T extends HTMLFormElement = HTMLFormElement>() {
  const formRef = useRef<T>(null)
  const announcerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const form = formRef.current
    if (!form) return

    const supportsUserInvalid =
      typeof CSS !== 'undefined' && typeof CSS.supports === 'function'
        ? CSS.supports('selector(:user-invalid)')
        : false

    const dirtyState = new WeakMap<
      ValidatableElement,
      { hasInteracted: boolean; hasBlurred: boolean }
    >()
    const flagged = new WeakSet<ValidatableElement>()
    const announced = new WeakSet<ValidatableElement>()
    let announceTimer: number | undefined
    let announcedField: ValidatableElement | undefined

    const announceError = (el: ValidatableElement) => {
      const errorId = el.dataset.error
      if (!errorId || !announcerRef.current) return
      const errorEl = document.getElementById(errorId)
      if (!errorEl) return
      const labelEl = el.labels?.[0]
      const label = labelEl ? `${spokenText(labelEl)}: ` : ''
      window.clearTimeout(announceTimer)
      announcerRef.current.textContent = ''
      announcedField = el
      announceTimer = window.setTimeout(() => {
        if (announcerRef.current) {
          announcerRef.current.textContent = label + spokenText(errorEl)
        }
      }, 500)
    }

    const syncAria = (el: ValidatableElement, announce = false) => {
      const invalid = supportsUserInvalid
        ? el.matches(':user-invalid')
        : el.classList.contains('user-invalid-fallback')

      if (invalid) {
        if (announce && !announced.has(el)) {
          announceError(el)
          announced.add(el)
        }
        el.setAttribute('aria-invalid', 'true')
        linkError(el, true)
        flagged.add(el)
      } else if (flagged.has(el) || el.getAttribute('aria-invalid') !== 'true') {
        el.setAttribute('aria-invalid', 'false')
        linkError(el, false)
        flagged.delete(el)
        announced.delete(el)
        if (announcedField === el && announcerRef.current) {
          window.clearTimeout(announceTimer)
          announcerRef.current.textContent = ''
        }
      }
    }

    const updateFallbackState = (el: ValidatableElement, announce = false) => {
      const isValid = el.validity.valid
      el.classList.toggle('user-invalid-fallback', !isValid)
      el.classList.toggle('user-valid-fallback', isValid)
      syncAria(el, announce)
    }

    form.querySelectorAll('input, select, textarea').forEach((node) => {
      if (isValidatable(node)) syncAria(node)
    })

    const onBlur = (e: FocusEvent) => {
      if (!isValidatable(e.target)) return
      if (!supportsUserInvalid) {
        const state = dirtyState.get(e.target) || { hasInteracted: false, hasBlurred: false }
        state.hasBlurred = true
        dirtyState.set(e.target, state)
        if (state.hasInteracted) updateFallbackState(e.target, true)
        return
      }
      syncAria(e.target, true)
    }

    const onInput = (e: Event) => {
      if (!isValidatable(e.target)) return
      if (!supportsUserInvalid) {
        const state = dirtyState.get(e.target) || { hasInteracted: false, hasBlurred: false }
        state.hasInteracted = true
        dirtyState.set(e.target, state)
        if (state.hasBlurred) updateFallbackState(e.target)
        return
      }
      if (e.target.hasAttribute('aria-invalid')) syncAria(e.target)
    }

    const onChange = (e: Event) => {
      if (!isValidatable(e.target)) return
      if (!supportsUserInvalid) {
        const state = dirtyState.get(e.target) || { hasInteracted: false, hasBlurred: false }
        state.hasInteracted = true
        dirtyState.set(e.target, state)
        if (state.hasBlurred) updateFallbackState(e.target, true)
        return
      }
      syncAria(e.target, true)
    }

    const onInvalid = (e: Event) => {
      if (!isValidatable(e.target)) return
      announced.add(e.target)
      if (!supportsUserInvalid) {
        dirtyState.set(e.target, { hasInteracted: true, hasBlurred: true })
        updateFallbackState(e.target)
        return
      }
      syncAria(e.target)
    }

    form.addEventListener('blur', onBlur, true)
    form.addEventListener('input', onInput)
    form.addEventListener('change', onChange, true)
    form.addEventListener('invalid', onInvalid, true)

    return () => {
      window.clearTimeout(announceTimer)
      form.removeEventListener('blur', onBlur, true)
      form.removeEventListener('input', onInput)
      form.removeEventListener('change', onChange, true)
      form.removeEventListener('invalid', onInvalid, true)
    }
  }, [])

  return { formRef, announcerRef }
}
