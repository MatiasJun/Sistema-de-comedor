import React, { useEffect } from "react";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";
import Counter from "@/components/atoms/counter";
import { InputLabelGroup } from "@/components/molecules/input-label-group";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { EditProduct as EditProductType, Product } from "@/models/product";
import { menuService } from "@/services/product";

interface Props {
  children?: React.ReactNode;
  isOpen: boolean;
  closeSheet: () => void;
  product: Product | undefined;
}

export default function EditProduct({ children, isOpen, closeSheet, product }: Props) {
  const {
    control,
    formState: { errors },
    handleSubmit,
    watch,
    reset,
    register,
  } = useForm<EditProductType>();

  useEffect(() => {
    reset(product);
  }, [product, reset]);

  const formValues = watch();
  const onSubmit = async () => {
    const res = await menuService.editProduct(product!.id, formValues);
    if (!res) return;
    toast.success("Actualizado stock de productos!");
    closeSheet();
  };
  return (
    <Sheet open={isOpen} onOpenChange={(open) => !open && closeSheet()}>
      {children && <SheetTrigger asChild>{children}</SheetTrigger>}
      <SheetContent className="p-4 w-[400px] sm:w-[600px] flex flex-col bg-dark">
        <SheetHeader className="border-b-2 border-primary">
          <div className="flex items-center justify-between">
            <SheetTitle className="flex items-center gap-2"></SheetTitle>
          </div>
          <SheetDescription>Modifica el stock</SheetDescription>
        </SheetHeader>
        <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col justify-between h-full items-center">
            <div className="flex flex-col gap-4 w-full items-center">

            <div className="flex flex-col w-max gap-3 items-center">
                <Label htmlFor="stock" aria-label="stock">
                Cantidad de {product?.name}
                </Label>
                <Counter control={control} name="stock" />
            </div>
            <InputLabelGroup>
                <Label>Precio</Label>
                <Input {...register("price", { valueAsNumber: true })} error={errors.price} type="number" />
            </InputLabelGroup>
            </div>
          <Button type="submit" className="w-full">
            {" "}
            Actualizar{" "}
          </Button>
        </form>
      </SheetContent>
    </Sheet>
  );
}
