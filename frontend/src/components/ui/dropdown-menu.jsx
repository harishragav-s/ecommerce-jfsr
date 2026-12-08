import * as React from "react"
import { Check, ChevronRight, Circle } from "@/components/icons"

import { cn } from "@/lib/utils"

// Simple dropdown menu (replaces @radix-ui/react-dropdown-menu).
const MenuContext = React.createContext({ open: false, setOpen: () => {} })

function DropdownMenu({ open: controlled, defaultOpen = false, onOpenChange, children }) {
  const [uncontrolled, setUncontrolled] = React.useState(defaultOpen)
  const open = controlled !== undefined ? controlled : uncontrolled
  const rootRef = React.useRef(null)
  const setOpen = React.useCallback((value) => {
    if (controlled === undefined) setUncontrolled(value)
    onOpenChange?.(value)
  }, [controlled, onOpenChange])

  React.useEffect(() => {
    if (!open) return
    const onDown = (e) => rootRef.current && !rootRef.current.contains(e.target) && setOpen(false)
    const onKey = (e) => e.key === "Escape" && setOpen(false)
    document.addEventListener("mousedown", onDown)
    document.addEventListener("keydown", onKey)
    return () => {
      document.removeEventListener("mousedown", onDown)
      document.removeEventListener("keydown", onKey)
    }
  }, [open, setOpen])

  return (
    <MenuContext.Provider value={{ open, setOpen }}>
      <div ref={rootRef} className="relative inline-block">{children}</div>
    </MenuContext.Provider>
  )
}

function DropdownMenuTrigger({ asChild, children, ...props }) {
  const { open, setOpen } = React.useContext(MenuContext)
  const toggle = () => setOpen(!open)
  if (asChild && React.isValidElement(children)) {
    return React.cloneElement(children, {
      "aria-haspopup": "menu",
      "aria-expanded": open,
      onClick: (e) => { children.props.onClick?.(e); toggle() },
    })
  }
  return (
    <button type="button" aria-haspopup="menu" aria-expanded={open} onClick={toggle} {...props}>
      {children}
    </button>
  )
}

const DropdownMenuContent = React.forwardRef(({ className, align = "center", sideOffset = 4, style, ...props }, ref) => {
  const { open } = React.useContext(MenuContext)
  if (!open) return null
  const alignClass = align === "end" ? "right-0" : align === "start" ? "left-0" : "left-1/2 -translate-x-1/2"
  return (
    <div
      ref={ref}
      role="menu"
      style={{ marginTop: sideOffset, ...style }}
      className={cn(
        "absolute top-full z-50 min-w-[8rem] overflow-hidden rounded-md border bg-popover p-1 text-popover-foreground shadow-md animate-pop-in",
        alignClass,
        className
      )}
      {...props} />
  )
})
DropdownMenuContent.displayName = "DropdownMenuContent"

const itemClass =
  "relative flex w-full cursor-default select-none items-center rounded-sm text-sm outline-none transition-colors hover:bg-accent hover:text-accent-foreground focus:bg-accent focus:text-accent-foreground disabled:pointer-events-none disabled:opacity-50"

const DropdownMenuItem = React.forwardRef(({ className, inset, onClick, onSelect, ...props }, ref) => {
  const { setOpen } = React.useContext(MenuContext)
  return (
    <button
      ref={ref}
      type="button"
      role="menuitem"
      className={cn(itemClass, "px-2 py-1.5 text-left", inset && "pl-8", className)}
      onClick={(e) => { onSelect?.(e); onClick?.(e); setOpen(false) }}
      {...props} />
  )
})
DropdownMenuItem.displayName = "DropdownMenuItem"

const DropdownMenuCheckboxItem = React.forwardRef(({ className, children, checked, onCheckedChange, ...props }, ref) => (
  <button
    ref={ref}
    type="button"
    role="menuitemcheckbox"
    aria-checked={!!checked}
    className={cn(itemClass, "py-1.5 pl-8 pr-2 text-left", className)}
    onClick={() => onCheckedChange?.(!checked)}
    {...props}>
    <span className="absolute left-2 flex h-3.5 w-3.5 items-center justify-center">
      {checked && <Check className="h-4 w-4" />}
    </span>
    {children}
  </button>
))
DropdownMenuCheckboxItem.displayName = "DropdownMenuCheckboxItem"

const DropdownMenuRadioItem = React.forwardRef(({ className, children, checked, ...props }, ref) => (
  <button
    ref={ref}
    type="button"
    role="menuitemradio"
    aria-checked={!!checked}
    className={cn(itemClass, "py-1.5 pl-8 pr-2 text-left", className)}
    {...props}>
    <span className="absolute left-2 flex h-3.5 w-3.5 items-center justify-center">
      {checked && <Circle className="h-2 w-2 fill-current" />}
    </span>
    {children}
  </button>
))
DropdownMenuRadioItem.displayName = "DropdownMenuRadioItem"

const DropdownMenuLabel = React.forwardRef(({ className, inset, ...props }, ref) => (
  <div ref={ref} className={cn("px-2 py-1.5 text-sm font-semibold", inset && "pl-8", className)} {...props} />
))
DropdownMenuLabel.displayName = "DropdownMenuLabel"

const DropdownMenuSeparator = React.forwardRef(({ className, ...props }, ref) => (
  <div ref={ref} role="separator" className={cn("-mx-1 my-1 h-px bg-muted", className)} {...props} />
))
DropdownMenuSeparator.displayName = "DropdownMenuSeparator"

const DropdownMenuShortcut = ({ className, ...props }) => (
  <span className={cn("ml-auto text-xs tracking-widest opacity-60", className)} {...props} />
)
DropdownMenuShortcut.displayName = "DropdownMenuShortcut"

const DropdownMenuGroup = ({ children }) => <div role="group">{children}</div>

const DropdownMenuSubTrigger = ({ className, inset, children, ...props }) => (
  <div className={cn(itemClass, "px-2 py-1.5", inset && "pl-8", className)} {...props}>
    {children}
    <ChevronRight className="ml-auto h-4 w-4" />
  </div>
)

export {
  DropdownMenu,
  DropdownMenuTrigger,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuCheckboxItem,
  DropdownMenuRadioItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuShortcut,
  DropdownMenuGroup,
  DropdownMenuSubTrigger,
}
