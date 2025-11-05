import * as React from "react"
import * as SwitchPrimitive from "@radix-ui/react-switch"

import { cn } from "@/lib/utils"

function Switch({
  className,
  ...props
}: React.ComponentProps<typeof SwitchPrimitive.Root>) {
  return (
    <SwitchPrimitive.Root
      data-slot="switch"
      className={cn(
        // stronger contrast: clear checked vs unchecked bg, darker borders and visible focus ring
        "peer inline-flex h-6 w-11 items-center rounded-full border-2 transition-colors shadow-sm outline-none disabled:cursor-not-allowed disabled:opacity-50",
        "data-[state=unchecked]:bg-dark dark:data-[state=unchecked]:bg-surface-dark",
        "data-[state=unchecked]:border-border-dark dark:data-[state=unchecked]:border-border-dark",
        "data-[state=checked]:bg-primary data-[state=checked]:border-primary",
        "focus-visible:ring-primary focus-visible:ring-[3px] focus-visible:ring-opacity-60",
        className
      )}
      {...props}
    >
      <SwitchPrimitive.Thumb
        data-slot="switch-thumb"
        className={cn(
          // thumb contrasts with track; changes color on checked state for accessibility
          "pointer-events-none block h-5 w-5 rounded-full ring-0 transition-transform transform",
          "bg-primary dark:bg-foreground",
          "data-[state=checked]:bg-dark dark:data-[state=checked]:bg-primary-foreground",
          "data-[state=checked]:translate-x-5 data-[state=unchecked]:translate-x-0"
        )}
      />
    </SwitchPrimitive.Root>
  )
}

export { Switch }
