import { Minus, Plus } from "lucide-react";
import { Controller } from "react-hook-form";
import type { Control, FieldValues, Path } from "react-hook-form";

interface Props<T extends FieldValues> {
  name: Path<T>;
  control: Control<T>;
}

type operationType = "add" | "substract";

function Counter<T extends FieldValues>({
  name,
  control,
  ...fieldValues
}: Props<T>) {

  const handleCount = (type: operationType, value = 0) => {
    return type === "add" ? value + 1 : Math.max(0, value - 1);
  };

  return (
    <Controller
      name={name}
      control={control}
      {...fieldValues}
      render={({ field }) => (
        <div className="grid grid-cols-3 gap-5">
          <button
            type="button"
            className="border-primary border-2 rounded-full p-1 active:opacity-50"
            onClick={() =>
              field.onChange(handleCount("substract", field.value))
            }
          >
            <Minus className="size-4 text-surface-dark" />
          </button>
          <p className="text-app-black text-center">{field.value || 0}</p>
          <button
            type="button"
            className="border-primary border-2 rounded-full p-1 active:opacity-50"
            onClick={() => field.onChange(handleCount("add", field.value))}
          >
            <Plus className="size-4 text-surface-dark" />
          </button>
        </div>
      )}
    />
  );
}

export default Counter;