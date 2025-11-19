import { Controller, Control, useFieldArray, useWatch } from "react-hook-form";
import { useGetProducts } from "@/hooks/use-get-product";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Trash2, Plus } from "lucide-react";

interface Props {
  control: Control<any>;
  name: string;
  label?: string;
}

export default function ProductField({ control, name, label = "Productos" }: Props) {
  const { products } = useGetProducts();
  const { fields, append, remove } = useFieldArray({ control, name });
  // watch current values so we can disable already-selected products
  const watched = useWatch({ control, name }) as Array<{ productId?: number; quantity?: number } | undefined> | undefined;
  const selectedIds: number[] = Array.isArray(watched)
    ? watched.map((w) => Number(w?.productId)).filter(Boolean)
    : [];
  const availableProducts = products.filter((p) => !selectedIds.includes(p.id));

  return (
    <div className="w-full">
      <label className="block text-sm font-medium text-gray-700 mb-2">{label}</label>

      <div className="space-y-3">
        {fields.map((field, idx) => (
          <div key={field.id} className="flex items-center gap-2">
            <Controller
              control={control}
              name={`${name}.${idx}.productId` as any}
              defaultValue={(watched && watched[idx]?.productId) ?? products[0]?.id ?? 0}
              render={({ field: f }) => (
                <select
                  value={f.value}
                  onChange={(e) => f.onChange(Number(e.target.value))}
                  // use same colors, borders and focus styles as Input for consistency
                  className="w-50 px-3 py-2 border-2 rounded-lg bg-surface-light dark:bg-surface-dark border-border-light dark:border-border-dark placeholder:text-placeholder-light dark:placeholder:text-placeholder-dark focus:ring-primary focus:border-primary focus-visible:border-primary outline-0"
                >
                  {products.map((p) => {
                    // disable option if it's already selected in another row
                    const isTaken = selectedIds.includes(p.id);
                    const isCurrent = p.id === Number(f.value ?? (watched && watched[idx]?.productId));
                    return (
                      <option key={p.id} value={p.id} disabled={isTaken && !isCurrent}>
                        {p.name}
                      </option>
                    );
                  })}
                </select>
              )}
            />

            <Controller
              control={control}
              name={`${name}.${idx}.quantity` as any}
              defaultValue={(watched && watched[idx]?.quantity) ?? 1}
              render={({ field: f }) => (
                <Input
                  type="number"
                  value={f.value}
                  onChange={(e) => f.onChange(Number(e.target.value))}
                  className="w-20"
                  error={undefined}
                />
              )}
            />

            <Button variant="ghost" onClick={() => remove(idx)} className="p-2">
              <Trash2 className="h-4 w-4 text-red-500" />
            </Button>
          </div>
        ))}

        <Button
          type = "button"
          disabled={availableProducts.length === 0}
          className="px-4 py-3 rounded-lg"
          onClick={() => {
            if (availableProducts.length === 0) return;
            append({ productId: availableProducts[0].id, quantity: 1 } as any);
          }}
        >
          <Plus className="mr-2 h-4 w-4" /> Agregar producto
        </Button>
      </div>
    </div>
  );
}
