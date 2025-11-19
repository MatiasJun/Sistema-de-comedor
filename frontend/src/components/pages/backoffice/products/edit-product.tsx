import React, { useEffect } from "react";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";
import { InputLabelGroup } from "@/components/molecules/input-label-group";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { EditProduct as EditProductType, Product } from "@/models/product";
import { menuService } from "@/services/product";
import {useUiStore} from "@/store/uiStore.ts";

interface Props {
  children?: React.ReactNode;
  isOpen: boolean;
  closeSheet: () => void;
  onEditProduct: () => void;
  product: Product | undefined;
}

export default function EditProduct({ children, isOpen, closeSheet, onEditProduct, product }: Props) {
  const {
    formState: { errors },
    handleSubmit,
    watch,
    reset,
    register,
  } = useForm<EditProductType>();

  const { startLoading, stopLoading } = useUiStore();


    useEffect(() => {
    reset(product);
  }, [product, reset]);

  const formValues = watch();
  const onSubmit = async () => {
    startLoading();
    const res = await menuService.editProduct(product!.id, formValues);
    if (!res) {
        stopLoading();
        return;
    }
    toast.success("Actualizado precio de productos!");
    onEditProduct();
    stopLoading();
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
            <InputLabelGroup>
                <Label>Precio</Label>
                <Input {...register("price", { valueAsNumber: true })} error={errors.price} type="number" />
            </InputLabelGroup>
            </div>
          <Button type="submit" className="w-full">
            Actualizar
          </Button>
        </form>
      </SheetContent>
    </Sheet>
  );
}
