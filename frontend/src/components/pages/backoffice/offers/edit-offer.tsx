import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect } from "react";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";

import { InputLabelGroup } from "@/components/molecules/input-label-group";
// import OfferBenefitsField from "@/components/molecules/offer-benefits-field";
// import OfferConditionsField from "@/components/molecules/offer-conditions-field";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { UpdateOffer, UpdateOfferType } from "@/models/offer";
import { offerService } from "@/services/offer";

interface OfferEditable {
  id: number;
  name: string;
  description: string;
  conditions?: any[];
  benefits?: any[];
}

interface Props {
  children?: React.ReactNode;
  isOpen: boolean;
  closeSheet: () => void;
  onEdited: () => void;
  offer: OfferEditable | undefined;
}

export default function EditOffer({ children, isOpen, closeSheet, onEdited, offer }: Props) {
  const {
    formState: { errors },
    handleSubmit,
    reset,
    register,
  } = useForm<UpdateOfferType>({
    resolver: zodResolver(UpdateOffer),
    defaultValues: { description: "" },
  });

  useEffect(() => {
    if (offer) {
      reset({
        description: offer.description ?? "",
      });
    }
  }, [offer, reset]);

  const onSubmit = async (data: UpdateOfferType) => {
    if (!offer) return;
    const res = await offerService.editOffer(offer.id, data);
    if (!res) {
      toast.error("Error al editar la oferta");
      return;
    }
    toast.success("Oferta actualizada correctamente");
    closeSheet();
    onEdited();
  };

  return (
    <Sheet open={isOpen} onOpenChange={(open) => !open && closeSheet()}>
      {children && <SheetTrigger asChild>{children}</SheetTrigger>}
      <SheetContent className="p-4 w-[400px] sm:w-[600px] flex flex-col bg-dark">
        <SheetHeader className="border-b-2 border-primary">
          <div className="flex items-center justify-between">
            <SheetTitle className="flex items-center gap-2">Editar Oferta</SheetTitle>
          </div>
          <SheetDescription>Modifica la información de la oferta</SheetDescription>
        </SheetHeader>
        <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col justify-between h-full items-center">
          <div className="flex flex-col gap-4 w-full items-center">
            {/* <InputLabelGroup>
              <Label>Nombre</Label>
              <Input {...register("name")} error={errors.name} />
            </InputLabelGroup> */}
            <InputLabelGroup>
              <Label>Descripción</Label>
              <Input {...register("description")} error={errors.description as any} />
            </InputLabelGroup>
            {/* <OfferConditionsField control={control} />
            <OfferBenefitsField control={control} /> */}
          </div>
          <Button type="submit" className="w-full">
            Guardar cambios
          </Button>
        </form>
      </SheetContent>
    </Sheet>
  );
}
