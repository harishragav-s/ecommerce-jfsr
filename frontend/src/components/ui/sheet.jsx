import * as React from "react"

import { cn } from "@/lib/utils"
import { ModalRoot, ModalTrigger, ModalClose, ModalContent } from "./modal"

const Sheet = ModalRoot

const SheetTrigger = ModalTrigger

const SheetClose = ModalClose

const sides = {
  top: "inset-x-0 top-0 border-b animate-slide-in-from-top",
  bottom: "inset-x-0 bottom-0 border-t animate-slide-in-from-bottom",
  left: "inset-y-0 left-0 h-full w-3/4 border-r animate-slide-in-from-left sm:max-w-sm",
  right: "inset-y-0 right-0 h-full w-3/4 border-l animate-slide-in-from-right sm:max-w-sm",
}

const SheetContent = React.forwardRef(({ side = "right", className, children, ...props }, ref) => (
  <ModalContent
    ref={ref}
    className={cn("fixed z-50 gap-4 bg-background p-6 shadow-lg", sides[side] || sides.right, className)}
    {...props}>
    {children}
  </ModalContent>
))
SheetContent.displayName = "SheetContent"

const SheetHeader = ({ className, ...props }) => (
  <div className={cn("flex flex-col space-y-2 text-center sm:text-left", className)} {...props} />
)
SheetHeader.displayName = "SheetHeader"

const SheetFooter = ({ className, ...props }) => (
  <div className={cn("flex flex-col-reverse sm:flex-row sm:justify-end sm:space-x-2", className)} {...props} />
)
SheetFooter.displayName = "SheetFooter"

const SheetTitle = React.forwardRef(({ className, ...props }, ref) => (
  <h2 ref={ref} className={cn("text-lg font-semibold text-foreground", className)} {...props} />
))
SheetTitle.displayName = "SheetTitle"

const SheetDescription = React.forwardRef(({ className, ...props }, ref) => (
  <p ref={ref} className={cn("text-sm text-muted-foreground", className)} {...props} />
))
SheetDescription.displayName = "SheetDescription"

export {
  Sheet,
  SheetTrigger,
  SheetClose,
  SheetContent,
  SheetHeader,
  SheetFooter,
  SheetTitle,
  SheetDescription,
}
