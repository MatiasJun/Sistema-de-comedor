import { PropsWithChildren } from "react"


export const InputLabelGroup: React.FC<PropsWithChildren> = ({ children }) => {
  return (
    <div className="flex flex-col gap-2 w-full"> 
        {children}
    </div>
  )
};
