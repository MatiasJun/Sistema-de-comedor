import { Control, Controller, useFieldArray } from "react-hook-form";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Trash2, Plus } from "lucide-react";
import { useGetProducts } from "@/hooks/use-get-product";
import { useGetCombo } from "@/hooks/use-get-combo";

const WEEKDAYS = [
  "MONDAY",
  "TUESDAY",
  "WEDNESDAY",
  "THURSDAY",
  "FRIDAY",
  "SATURDAY",
  "SUNDAY",
];

interface Props {
  control: Control<any>;
  name?: string; // defaults to "conditions"
  label?: string;
}

export default function OfferConditionsField({ control, name = "conditions", label = "Condiciones" }: Props) {
  const { fields, append, remove } = useFieldArray({ control, name });
  const [newType, setNewType] = useState<string>("WEEKDAY");
  const { products } = useGetProducts();
  const { combos } = useGetCombo();

  const addByType = () => {
    switch (newType) {
      case "WEEKDAY":
        append({ type: "WEEKDAY", weekdays: [] } as any);
        break;
      case "HAS_PRODUCT_CATEGORY_ITEM":
        append({ type: "HAS_PRODUCT_CATEGORY_ITEM", productCategory: "", minQuantity: 1 } as any);
        break;
      case "HAS_PRODUCT_ITEM":
        append({ type: "HAS_PRODUCT_ITEM", productId: products[0]?.id ?? 0, minQuantity: 1 } as any);
        break;
      case "HAS_COMBO_ITEM":
        append({ type: "HAS_COMBO_ITEM", comboId: combos[0]?.id ?? 0, minQuantity: 1 } as any);
        break;
      case "MINIMUM_TOTAL_AMOUNT":
        append({ type: "MINIMUM_TOTAL_AMOUNT", minAmount: 0 } as any);
        break;
      case "IS_AFTER_TIME":
        append({ type: "IS_AFTER_TIME", time: "00:00" } as any);
        break;
      case "USER_HAS_EMAIL_DOMAIN":
        append({ type: "USER_HAS_EMAIL_DOMAIN", emailDomain: "" } as any);
        break;
      default:
        break;
    }
  };

  return (
    <div className="w-full">
      <label className="block text-sm font-medium text-gray-700 mb-2">{label}</label>

      <div className="space-y-3">
        {fields.map((field, idx) => {
          const type = (field as any).type as string;
          return (
            <div key={field.id} className="rounded-lg border border-border-dark p-3 space-y-2">
              <div className="flex items-center justify-between">
                <div className="text-sm font-medium">{type.replace(/_/g, " ")}</div>
                <Button variant="ghost" onClick={() => remove(idx)} className="p-2">
                  <Trash2 className="h-4 w-4 text-red-500" />
                </Button>
              </div>

              {/* WEEKDAY */}
              {type === "WEEKDAY" && (
                <Controller
                  control={control}
                  name={`${name}.${idx}.weekdays` as any}
                  defaultValue={[]}
                  render={({ field: f }) => (
                    <div className="flex flex-wrap gap-2">
                      {WEEKDAYS.map((day) => {
                        const checked = Array.isArray(f.value) && f.value.includes(day);
                        return (
                          <label key={day} className="flex items-center gap-2 text-sm">
                            <input
                              type="checkbox"
                              className="h-4 w-4"
                              checked={!!checked}
                              onChange={(e) => {
                                const list = new Set<string>(Array.isArray(f.value) ? f.value : []);
                                if (e.target.checked) list.add(day); else list.delete(day);
                                f.onChange(Array.from(list));
                              }}
                            />
                            {day}
                          </label>
                        );
                      })}
                    </div>
                  )}
                />
              )}

              {/* HAS_PRODUCT_CATEGORY_ITEM */}
              {type === "HAS_PRODUCT_CATEGORY_ITEM" && (
                <div className="flex items-center gap-2">
                  <Controller
                    control={control}
                    name={`${name}.${idx}.productCategory` as any}
                    defaultValue=""
                    render={({ field: f }) => (
                      <Input placeholder="Categoría" value={f.value} onChange={f.onChange} error={undefined} />
                    )}
                  />
                  <Controller
                    control={control}
                    name={`${name}.${idx}.minQuantity` as any}
                    defaultValue={1}
                    render={({ field: f }) => (
                      <Input type="number" className="w-24" value={f.value} onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                    )}
                  />
                </div>
              )}

              {/* HAS_PRODUCT_ITEM */}
              {type === "HAS_PRODUCT_ITEM" && (
                <div className="flex items-center gap-2">
                  <Controller
                    control={control}
                    name={`${name}.${idx}.productId` as any}
                    defaultValue={products[0]?.id ?? 0}
                    render={({ field: f }) => (
                      <select
                        value={f.value}
                        onChange={(e) => f.onChange(Number(e.target.value))}
                        className="px-3 py-2 border-2 rounded-lg bg-surface-light dark:bg-surface-dark border-border-light dark:border-border-dark placeholder:text-placeholder-light dark:placeholder:text-placeholder-dark focus:ring-primary focus:border-primary focus-visible:border-primary outline-0"
                      >
                        {products.map((p) => (
                          <option key={p.id} value={p.id}>{p.name}</option>
                        ))}
                      </select>
                    )}
                  />
                  <Controller
                    control={control}
                    name={`${name}.${idx}.minQuantity` as any}
                    defaultValue={1}
                    render={({ field: f }) => (
                      <Input type="number" className="w-24" value={f.value} onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                    )}
                  />
                </div>
              )}

              {/* HAS_COMBO_ITEM */}
              {type === "HAS_COMBO_ITEM" && (
                <div className="flex items-center gap-2">
                  <Controller
                    control={control}
                    name={`${name}.${idx}.comboId` as any}
                    defaultValue={combos[0]?.id ?? 0}
                    render={({ field: f }) => (
                      <select
                        value={f.value}
                        onChange={(e) => f.onChange(Number(e.target.value))}
                        className="px-3 py-2 border-2 rounded-lg bg-surface-light dark:bg-surface-dark border-border-light dark:border-border-dark placeholder:text-placeholder-light dark:placeholder:text-placeholder-dark focus:ring-primary focus:border-primary focus-visible:border-primary outline-0"
                      >
                        {combos.map((c) => (
                          <option key={c.id} value={c.id}>{c.name}</option>
                        ))}
                      </select>
                    )}
                  />
                  <Controller
                    control={control}
                    name={`${name}.${idx}.minQuantity` as any}
                    defaultValue={1}
                    render={({ field: f }) => (
                      <Input type="number" className="w-24" value={f.value} onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                    )}
                  />
                </div>
              )}

              {/* MINIMUM_TOTAL_AMOUNT */}
              {type === "MINIMUM_TOTAL_AMOUNT" && (
                <Controller
                  control={control}
                  name={`${name}.${idx}.minAmount` as any}
                  defaultValue={0}
                  render={({ field: f }) => (
                    <Input type="number" className="w-40" value={f.value} onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                  )}
                />
              )}
                {/* IS_AFTER_TIME */}
                {type === "IS_AFTER_TIME" && (
                <Controller
                    control={control}
                    name={`${name}.${idx}.time` as any}
                    defaultValue="00:00"
                    render={({ field: f }) => (
                        <Input
                            type="time"
                            className="w-40"
                            value={f.value}
                            onChange={f.onChange}
                            error={undefined}
                        />
                    )}
                />
                )}
                {/* USER_HAS_EMAIL_DOMAIN */}
                {type === "USER_HAS_EMAIL_DOMAIN" && (
                    <Controller
                        control={control}
                        name={`${name}.${idx}.emailDomain` as any}
                        defaultValue=""
                        render={({ field: f }) => (
                            <Input
                                placeholder="ej: gmail.com"
                                value={f.value}
                                onChange={f.onChange}
                                error={undefined}
                            />
                        )}
                    />
                )}

            </div>
          );
        })}

        <div className="flex items-center gap-2">
          <select
            value={newType}
            onChange={(e) => setNewType(e.target.value)}
            className="w-45 px-3 py-2 border-2 rounded-lg bg-surface-light dark:bg-surface-dark border-border-light dark:border-border-dark placeholder:text-placeholder-light dark:placeholder:text-placeholder-dark focus:ring-primary focus:border-primary focus-visible:border-primary outline-0"
          >
            <option value="WEEKDAY">Día de la semana</option>
            <option value="HAS_PRODUCT_CATEGORY_ITEM">Tiene item de categoría</option>
            <option value="HAS_PRODUCT_ITEM">Tiene item de producto</option>
            <option value="HAS_COMBO_ITEM">Tiene item de combo</option>
            <option value="MINIMUM_TOTAL_AMOUNT">Monto mínimo total</option>
            <option value="IS_AFTER_TIME">Es después de una hora</option>
            <option value="USER_HAS_EMAIL_DOMAIN">Usuario con dominio de email</option>
          </select>
          <Button className="w-45 px-4 py-3 rounded-lg" type="button" onClick={addByType}>
            <Plus className="mr-2 h-4 w-4" /> Agregar condición
          </Button>
        </div>
      </div>
    </div>
  );
}
