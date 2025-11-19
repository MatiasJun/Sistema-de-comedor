import { useEffect } from "react";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";

import Counter from "@/components/atoms/counter";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { type EditIngredientStock as EditIngredientStockType, Ingredient } from "@/models/ingredient";
import { ingredientService } from "@/services/ingredient";
import {useUiStore} from "@/store/uiStore.ts";

interface Props {
  children?: React.ReactNode;
  isOpen: boolean;
  closeSheet: () => void;
  onEdited?: () => void;
  ingredient: Ingredient | undefined;
}

export default function EditIngredientStock({ children, isOpen, closeSheet, onEdited, ingredient }: Props) {
  const { control, handleSubmit, watch, reset } = useForm<EditIngredientStockType>()
  const { startLoading, stopLoading } = useUiStore();


    useEffect(() => {
    reset({ stock: ingredient?.stock });
  }, [ingredient, reset]);

  const { stock } = watch();
  const onSubmit = async () => {
    startLoading();
    const res = await ingredientService.editIngredientStock(ingredient!.id, stock);
    if (!res) {
        stopLoading();
        return;
    }
    toast.success("Actualizado stock de ingredientes!");
    onEdited?.();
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
            <div className="flex flex-col w-max gap-3">

              <Label htmlFor="stock" aria-label="stock">
                Cantidad de {ingredient?.name}
              </Label>
              <Counter control={control} name="stock" />
            </div>
            <Button type="submit" className="w-full"> Actualizar </Button>
          </form>
      </SheetContent>
    </Sheet>
  );
}
