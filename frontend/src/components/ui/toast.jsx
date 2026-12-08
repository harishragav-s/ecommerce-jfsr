import * as React from "react"
import { X } from "@/components/icons"

import { cn } from "@/lib/utils"

// Simple toasts (replaces @radix-ui/react-toast). Toasts close themselves after `duration` ms.
const ToastProvider = ({ children }) => <>{children}</>

const ToastViewport = React.forwardRef(({ className, children, ...props }, ref) => (
  <ol
    ref={ref}
    className={cn(
      "pointer-events-none fixed top-0 z-[100] flex max-h-screen w-full flex-col-reverse p-4 sm:bottom-0 sm:right-0 sm:top-auto sm:flex-col md:max-w-[420px]",
      className
    )}
    {...props}>
    {children}
  </ol>
))
ToastViewport.displayName = "ToastViewport"

const toastVariants = {
  default: "border bg-background text-foreground",
  destructive: "destructive group border-destructive bg-destructive text-destructive-foreground",
}

const ToastContext = React.createContext({ close: () => {} })

const Toast = React.forwardRef(({ className, variant = "default", open = true, onOpenChange, duration = 5000, children, ...props }, ref) => {
  const close = React.useCallback(() => onOpenChange?.(false), [onOpenChange])
  React.useEffect(() => {
    if (!open || duration === Infinity) return
    const t = setTimeout(close, duration)
    return () => clearTimeout(t)
  }, [open, duration, close])
  if (!open) return null
  return (
    <ToastContext.Provider value={{ close }}>
      <li
        ref={ref}
        role="status"
        className={cn(
          "group pointer-events-auto relative flex w-full items-center justify-between space-x-4 overflow-hidden rounded-md border p-6 pr-8 shadow-lg transition-all animate-toast-in",
          toastVariants[variant] || toastVariants.default,
          className
        )}
        {...props}>
        {children}
      </li>
    </ToastContext.Provider>
  )
})
Toast.displayName = "Toast"

const ToastAction = React.forwardRef(({ className, onClick, altText, ...props }, ref) => {
  const { close } = React.useContext(ToastContext)
  return (
    <button
      ref={ref}
      type="button"
      onClick={(e) => { onClick?.(e); close() }}
      className={cn(
        "inline-flex h-8 shrink-0 items-center justify-center rounded-md border bg-transparent px-3 text-sm font-medium ring-offset-background transition-colors hover:bg-secondary focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 group-[.destructive]:border-muted/40 group-[.destructive]:hover:border-destructive/30 group-[.destructive]:hover:bg-destructive group-[.destructive]:hover:text-destructive-foreground group-[.destructive]:focus:ring-destructive",
        className
      )}
      {...props} />
  )
})
ToastAction.displayName = "ToastAction"

const ToastClose = React.forwardRef(({ className, ...props }, ref) => {
  const { close } = React.useContext(ToastContext)
  return (
    <button
      ref={ref}
      type="button"
      onClick={close}
      className={cn(
        "absolute right-2 top-2 rounded-md p-1 text-foreground/50 opacity-0 transition-opacity hover:text-foreground focus:opacity-100 focus:outline-none focus:ring-2 group-hover:opacity-100 group-[.destructive]:text-red-300 group-[.destructive]:hover:text-red-50 group-[.destructive]:focus:ring-red-400 group-[.destructive]:focus:ring-offset-red-600",
        className
      )}
      {...props}>
      <X className="h-4 w-4" />
      <span className="sr-only">Close</span>
    </button>
  )
})
ToastClose.displayName = "ToastClose"

const ToastTitle = React.forwardRef(({ className, ...props }, ref) => (
  <div ref={ref} className={cn("text-sm font-semibold", className)} {...props} />
))
ToastTitle.displayName = "ToastTitle"

const ToastDescription = React.forwardRef(({ className, ...props }, ref) => (
  <div ref={ref} className={cn("text-sm opacity-90", className)} {...props} />
))
ToastDescription.displayName = "ToastDescription"

export { ToastProvider, ToastViewport, Toast, ToastTitle, ToastDescription, ToastClose, ToastAction }
