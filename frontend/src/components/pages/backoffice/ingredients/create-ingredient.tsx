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

import {
    CreateIngredientSchema,
    type CreateIngredientType,
} from "@/models/ingredient";

import { ingredientService } from "@/services/ingredient";
import { useUiStore } from "@/store/uiStore";

interface Props {
    children?: React.ReactNode;
    isOpen: boolean;
    closeSheet: () => void;
    onCreated?: () => void;
}

export default function CreateIngredient({
                                             children,
                                             isOpen,
                                             closeSheet,
                                             onCreated
                                         }: Props) {

    const { startLoading, stopLoading } = useUiStore();

    const {
        formState: { errors },
        handleSubmit,
        register,
        reset,
    } = useForm<CreateIngredientType>({
        resolver: zodResolver(CreateIngredientSchema),
    });

    const onSubmit = async (data: CreateIngredientType) => {
        startLoading();

        const created = await ingredientService.createIngredient(data);
        if (!created) {
            toast.error("Error al crear ingrediente");
            stopLoading();
            return;
        }

        toast.success("¡Ingrediente creado correctamente!");
        reset();
        closeSheet();
        onCreated?.();
        stopLoading();
    };

    return (
        <Sheet open={isOpen} onOpenChange={(open) => !open && closeSheet()}>
            {children && <SheetTrigger asChild>{children}</SheetTrigger>}

            <SheetContent className="p-0 w-[400px] sm:w-[600px] flex flex-col bg-dark">
                <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col h-full">

                    {/* HEADER */}
                    <SheetHeader className="p-4 border-b-2 border-primary">
                        <SheetTitle>Nuevo Ingrediente</SheetTitle>
                        <SheetDescription>Agrega un nuevo ingrediente al sistema</SheetDescription>
                    </SheetHeader>

                    {/* Contenido */}
                    <div className="flex-1 overflow-y-auto px-4 py-3 space-y-4">

                        <InputLabelGroup>
                            <Label htmlFor="name">Nombre</Label>
                            <Input {...register("name")} error={errors.name} />
                        </InputLabelGroup>

                        <InputLabelGroup>
                            <Label htmlFor="stock">Stock inicial</Label>
                            <Input
                                type="number"
                                {...register("stock", { valueAsNumber: true })}
                                error={errors.stock}
                            />
                        </InputLabelGroup>

                    </div>

                    {/* Botón */}
                    <div className="p-4 border-t border-gray-700">
                        <Button type="submit" className="w-full">Agregar Ingrediente</Button>
                    </div>

                </form>
            </SheetContent>
        </Sheet>
    );
}
