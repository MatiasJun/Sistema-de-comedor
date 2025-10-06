import { FieldError as FieldErrorType } from "react-hook-form";

interface Props  {
  error: FieldErrorType | undefined
}

export const FieldError: React.FC<Props> = ({error}) => {
  return (
    <span className="text-red-500">{error?.message ||""}</span>
  )
}
