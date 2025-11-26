import { Control, Controller, useFieldArray } from "react-hook-form";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Trash2, Plus } from "lucide-react";
import { useGetProducts } from "@/hooks/use-get-product";

interface Props {
  control: Control<any>;
  name?: string; // defaults to "benefits"
  label?: string;
}

export default function OfferBenefitsField({ control, name = "benefits", label = "Beneficios" }: Props) {
  const { fields, append, remove } = useFieldArray({ control, name });
  const [newType, setNewType] = useState<string>("FIXED_AMOUNT");
  const { products } = useGetProducts();

  const addByType = () => {
    switch (newType) {
      case "FIXED_AMOUNT":
        append({ type: "FIXED_AMOUNT", amount: 0 } as any);
        break;
      case "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT":
        append({ type: "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT", productCategory: "", percentage: 0 } as any);
        break;
      case "FREE_PRODUCT":
        append({ type: "FREE_PRODUCT", productId: products[0]?.id ?? 0, quantity: 1 } as any);
        break;
      case "FULL_ORDER_PERCENTAGE_DISCOUNT":
        append({ type: "FULL_ORDER_PERCENTAGE_DISCOUNT", percentage: 0 } as any);
        break;
      case "PRODUCT_CATEGORY_RATIO":
        append({ type: "PRODUCT_CATEGORY_RATIO", productCategory: "", take: 2, pay: 1 } as any);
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

              {/* FIXED_AMOUNT */}
              {type === "FIXED_AMOUNT" && (
                <Controller
                  control={control}
                  name={`${name}.${idx}.amount` as any}
                  defaultValue={0}
                  render={({ field: f }) => (
                    <Input type="number" className="w-40" value={f.value} onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                  )}
                />
              )}

              {/* PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT */}
              {type === "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT" && (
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
                    name={`${name}.${idx}.percentage` as any}
                    defaultValue={0}
                    render={({ field: f }) => (
                      <Input type="number" className="w-24" value={f.value} onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                    )}
                  />
                </div>
              )}
                {/* FULL_ORDER_PERCENTAGE_DISCOUNT*/}
                {type === "FULL_ORDER_PERCENTAGE_DISCOUNT" && (
                    <Controller
                        control={control}
                        name={`${name}.${idx}.percentage`}
                        defaultValue={0}
                        render={({ field: f }) => (
                            <Input type="number" className="w-24" value={f.value}
                                   onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                        )}
                    />
                )}

                {/* PRODUCT_CATEGORY_RATIO*/}
                {type === "PRODUCT_CATEGORY_RATIO" && (
                    <div className="flex gap-2">
                        <Controller
                            control={control}
                            name={`${name}.${idx}.productCategory`}
                            defaultValue=""
                            render={({ field: f }) => (
                                <Input placeholder="Categoría" value={f.value} onChange={f.onChange} error={undefined}/>
                            )}
                        />
                        <Controller
                            control={control}
                            name={`${name}.${idx}.take`}
                            defaultValue={2}
                            render={({ field: f }) => (
                                <Input type="number" className="w-20" value={f.value}
                                       onChange={(e) => f.onChange(Number(e.target.value))} error={undefined}/>
                            )}
                        />
                        <Controller
                            control={control}
                            name={`${name}.${idx}.pay`}
                            defaultValue={1}
                            render={({ field: f }) => (
                                <Input type="number" className="w-20" value={f.value}
                                       onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                            )}
                        />
                    </div>
                )}


                {/* FREE_PRODUCT */}
              {type === "FREE_PRODUCT" && (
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
                    name={`${name}.${idx}.quantity` as any}
                    defaultValue={1}
                    render={({ field: f }) => (
                      <Input type="number" className="w-24" value={f.value} onChange={(e) => f.onChange(Number(e.target.value))} error={undefined} />
                    )}
                  />
                </div>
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
            <option value="FIXED_AMOUNT">Monto fijo</option>
            <option value="PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT">Descuento % por categoría</option>
            <option value="FREE_PRODUCT">Producto gratis</option>
            <option value="FULL_ORDER_PERCENTAGE_DISCOUNT">Descuento % al pedido completo</option>
            <option value="PRODUCT_CATEGORY_RATIO">Promo X tomar Y pagar</option>
          </select>
          <Button className="w-45 px-4 py-3 rounded-lg" type="button" onClick={addByType}>
            <Plus className="mr-2 h-4 w-4" /> Agregar beneficio
          </Button>
        </div>
      </div>
    </div>
  );
}
