import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";
import { useState } from "react";

import IngredientField from "@/components/molecules/ingredient-field";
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
import {
    CreateProduct as CreateProductSchema,
    type CreateProductType,
} from "@/models/product";
import { menuService } from "@/services/product";
import {useUiStore} from "@/store/uiStore.ts";

interface Props {
    children?: React.ReactNode;
    isOpen: boolean;
    closeSheet: () => void;
    onCreated?: () => void;
}

export default function CreateProduct({
                                          children,
                                          isOpen,
                                          closeSheet,
                                          onCreated,
                                      }: Props) {
    const [imageFile, setImageFile] = useState<File | null>(null);
    const [preview, setPreview] = useState<string | null>(null);
    const { startLoading, stopLoading } = useUiStore();

    const {
        control,
        formState: { errors },
        handleSubmit,
        register,
        reset,
    } = useForm<CreateProductType>({
        resolver: zodResolver(CreateProductSchema),
    });

    const handleImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        if (!file) {
            setImageFile(null);
            setPreview(null);
            return;
        }
        setImageFile(file);
        setPreview(URL.createObjectURL(file));
    };

    const onSubmit = async (data: CreateProductType) => {
        startLoading();
        const created = await menuService.createProduct(data);
        if (!created) {
            toast.error("Error al crear el producto");
            stopLoading();
            return;
        }

        const productId = (created as any)?.id;
        if (imageFile && productId) {
            const formData = new FormData();
            formData.append("file", imageFile);
            await menuService.updateImage(productId, formData);
        }

        toast.success("¡Producto creado correctamente!");
        reset();
        closeSheet();
        onCreated?.();
        stopLoading();
    };

    return (
        <Sheet open={isOpen} onOpenChange={(open) => !open && closeSheet()}>
            {children && <SheetTrigger asChild>{children}</SheetTrigger>}
            <SheetContent className="p-0 w-[400px] sm:w-[600px] flex flex-col bg-dark">
                <form
                    onSubmit={handleSubmit(onSubmit)}
                    className="flex flex-col h-full"
                >
                    {/* HEADER */}
                    <SheetHeader className="p-4 border-b-2 border-primary">
                        <SheetTitle>Nuevo Producto</SheetTitle>
                        <SheetDescription>Agrega un nuevo producto</SheetDescription>
                    </SheetHeader>

                    {/* Contenido Scrolleable */}
                    <div className="flex-1 overflow-y-auto px-4 py-3 space-y-4">
                        <InputLabelGroup>
                            <Label htmlFor="name">Nombre</Label>
                            <Input {...register("name")} error={errors.name} />
                        </InputLabelGroup>

                        <InputLabelGroup>
                            <Label htmlFor="category">Categoría</Label>
                            <Input {...register("category")} error={errors.category} />
                        </InputLabelGroup>

                        <InputLabelGroup>
                            <Label htmlFor="price">Precio</Label>
                            <Input
                                {...register("price", { valueAsNumber: true })}
                                error={errors.price}
                                type="number"
                            />
                        </InputLabelGroup>

                        <IngredientField control={control} name="ingredients" />

                        <InputLabelGroup>
                            <Label htmlFor="description">Descripción</Label>
                            <Textarea {...register("description")} />
                        </InputLabelGroup>

                        <InputLabelGroup>
                            <Label htmlFor="image">Imagen (opcional)</Label>
                            <Input type="file" accept="image/*" onChange={handleImageChange} error={undefined} className={"cursor-pointer"}/>
                            {preview && (
                                <div className="flex justify-center mt-3">
                                    <img
                                        src={preview}
                                        alt="Preview"
                                        className="w-40 h-40 object-cover rounded-xl border border-gray-600 shadow-md"
                                    />
                                </div>
                            )}
                        </InputLabelGroup>
                    </div>

                    {/* Botón Agregar Producto */}
                    <div className="p-4 border-t border-gray-700">
                        <Button type="submit" className="w-full">
                            Agregar Producto
                        </Button>
                    </div>
                </form>
            </SheetContent>
        </Sheet>
    );
}
