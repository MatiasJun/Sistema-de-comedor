import { useEffect } from "react";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";
import { InputLabelGroup } from "@/components/molecules/input-label-group";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { comboService } from "@/services/combo";
import { Combo, EditCombo as EditComboType } from "@/models/combo";
import {useUiStore} from "@/store/uiStore.ts";

interface Props {
  children?: React.ReactNode;
  isOpen: boolean;
  closeSheet: () => void;
  onEdited: () => void;
  combo: Combo | undefined;
}

export default function EditCombo({ children, isOpen, closeSheet,onEdited, combo }: Props) {
  const {
    formState: { errors },
    handleSubmit,
    watch,
    reset,
    register,
  } = useForm<EditComboType>();

  const { startLoading, stopLoading } = useUiStore();


    useEffect(() => {
    reset(combo);
  }, [combo, reset]);
  const formValues = watch();
  const onSubmit = async () => {
    startLoading();
    const res = await comboService.editCombo(combo!.id, formValues);
    if (!res) {
        stopLoading();
        return;
    }
    toast.success("Actualizado precio de combos!");
    closeSheet();
    onEdited();
    stopLoading();
  };
  
  return (
    <Sheet open={isOpen} onOpenChange={(open) => !open && closeSheet()}>
      {children && <SheetTrigger asChild>{children}</SheetTrigger>}
      <SheetContent className="p-4 w-[400px] sm:w-[600px] flex flex-col bg-dark">
        <SheetHeader className="border-b-2 border-primary">
          <div className="flex items-center justify-between">
            <SheetTitle className="flex items-center gap-2"></SheetTitle>
          </div>
          <SheetDescription>Modifica el precio</SheetDescription>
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
