import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";

import { InputLabelGroup } from "@/components/molecules/input-label-group";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
    Sheet,
    SheetContent,
    SheetDescription,
    SheetHeader,
    SheetTitle,
    SheetTrigger,
} from "@/components/ui/sheet";
import { Textarea } from "@/components/ui/textarea";
import { CreateOffer as CreateOfferSchema, CreateOfferType } from "@/models/offer";
import { useCreateOffer } from "@/hooks/use-create-offer";
import {useUiStore} from "@/store/uiStore.ts";
import OfferConditionsField from "@/components/molecules/offer-conditions-field";
import OfferBenefitsField from "@/components/molecules/offer-benefits-field";

interface Props {
    children?: React.ReactNode;
    isOpen: boolean;
    closeSheet: () => void;
    onCreated: () => void;
}

export default function CreateOffer({
                                        children,
                                        isOpen,
                                        closeSheet,
                                        onCreated,
                                    }: Props) {
    const { startLoading, stopLoading } = useUiStore();
    const { createOffer, isLoading } = useCreateOffer();

    const {
        formState: { errors },
        handleSubmit,
        register,
        reset,
        control,
    } = useForm<CreateOfferType>({
        resolver: zodResolver(CreateOfferSchema),
        defaultValues: { name: "", description: "", conditions: [], benefits: [] },
    });

    const onSubmit = async (data: CreateOfferType) => {
        startLoading();
        const created = await createOffer(data);
        if (!created) {
            toast.error("Error al crear la oferta");
            stopLoading();
            return;
        }

        toast.success("¡Oferta creada correctamente!");
        reset();
        closeSheet();
        onCreated();
        stopLoading();
    };

    return (
        <Sheet open={isOpen} onOpenChange={(open) => !open && closeSheet()}>
            {children && <SheetTrigger asChild>{children}</SheetTrigger>}
            <SheetContent className="p-0 w-[400px] sm:w-[600px] flex flex-col bg-dark">
                <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col h-full">
                    {/* HEADER */}
                    <SheetHeader className="p-4 border-b-2 border-primary">
                        <SheetTitle>Nueva Oferta</SheetTitle>
                        <SheetDescription>Agrega una nueva oferta</SheetDescription>
                    </SheetHeader>

                    {/* Contenido Scrolleable */}
                    <div className="flex-1 overflow-y-auto px-4 py-3 space-y-4">
                        <InputLabelGroup>
                            <Label htmlFor="name">Nombre</Label>
                            <Input {...register("name")} error={errors.name} />
                        </InputLabelGroup>

                        <InputLabelGroup>
                            <Label htmlFor="description">Descripción</Label>
                            <Textarea {...register("description")} />
                        </InputLabelGroup>

                        <OfferConditionsField control={control} />
                        <OfferBenefitsField control={control} />
                    </div>

                    {/* Footer */}
                    <div className="p-4 border-t border-gray-700">
                        <Button type="submit" className="w-full" disabled={isLoading}>
                            Crear Oferta
                        </Button>
                    </div>
                </form>
            </SheetContent>
        </Sheet>
    );
}
