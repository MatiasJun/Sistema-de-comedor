import { ComponentProps } from "react";

export const Input: React.FC<ComponentProps<"input">> = ({className, ...props}) => {
  return (
    <input className={`w-full px-4 py-3 border-2 rounded-lg bg-surface-light dark:bg-surface-dark border-border-light dark:border-border-dark placeholder:text-placeholder-light dark:placeholder:text-placeholder-dark focus:ring-primary focus:border-primary focus-visible:border-primary outline-0 ${className}`} {...props}/>
  )
}
