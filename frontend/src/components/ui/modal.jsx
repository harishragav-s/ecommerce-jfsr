import * as React from "react"
import { createPortal } from "react-dom"
import { X } from "@/components/icons"

import { cn } from "@/lib/utils"

// Shared open/close logic for Dialog and Sheet (replaces @radix-ui/react-dialog).
const ModalContext = React.createContext({ open: false, setOpen: () => {} })

export function ModalRoot({ open: controlled, defaultOpen = false, onOpenChange, children }) {
  const [uncontrolled, setUncontrolled] = React.useState(defaultOpen)
  const open = controlled !== undefined ? controlled : uncontrolled
  const setOpen = React.useCallback((value) => {
    if (controlled === undefined) setUncontrolled(value)
    onOpenChange?.(value)
  }, [controlled, onOpenChange])
  return <ModalContext.Provider value={{ open, setOpen }}>{children}</ModalContext.Provider>
}

function useModal() {
  return React.useContext(ModalContext)
}

export function ModalTrigger({ children, onClick, ...props }) {
  const { setOpen } = useModal()
  return (
    <button type="button" onClick={(e) => { onClick?.(e); setOpen(true) }} {...props}>
      {children}
    </button>
  )
}

export function ModalClose({ children, onClick, ...props }) {
  const { setOpen } = useModal()
  return (
    <button type="button" onClick={(e) => { onClick?.(e); setOpen(false) }} {...props}>
      {children}
    </button>
  )
}

export const ModalContent = React.forwardRef(({ className, overlayClassName, closeClassName, children, ...props }, ref) => {
  const { open, setOpen } = useModal()
  const innerRef = React.useRef(null)
  React.useImperativeHandle(ref, () => innerRef.current)

  React.useEffect(() => {
    if (!open) return
    const previouslyFocused = document.activeElement
    const onKey = (e) => e.key === "Escape" && setOpen(false)
    const overflow = document.body.style.overflow
    document.body.style.overflow = "hidden"
    document.addEventListener("keydown", onKey)
    innerRef.current?.focus()
    return () => {
      document.removeEventListener("keydown", onKey)
      document.body.style.overflow = overflow
      previouslyFocused?.focus?.()
    }
  }, [open, setOpen])

  if (!open) return null

  return createPortal(
    <>
      <div
        className={cn("fixed inset-0 z-50 bg-black/80 animate-fade-in", overlayClassName)}
        onClick={() => setOpen(false)} />
      <div ref={innerRef} role="dialog" aria-modal="true" tabIndex={-1} className={cn("outline-none", className)} {...props}>
        {children}
        <button
          type="button"
          onClick={() => setOpen(false)}
          className={cn(
            "absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2",
            closeClassName
          )}>
          <X className="h-4 w-4" />
          <span className="sr-only">Close</span>
        </button>
      </div>
    </>,
    document.body
  )
})
ModalContent.displayName = "ModalContent"
