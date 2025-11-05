import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import toast from "react-hot-toast";

import IngredientField from "@/components/molecules/ingredient-field";
import { InputLabelGroup } from "@/components/molecules/input-label-group";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from "@/components/ui/sheet";
import { Textarea } from "@/components/ui/textarea";
import { CreateProduct as CreateProductSchema, type CreateProductType } from "@/models/product";
import { menuService } from "@/services/product";

interface Props {
  children?: React.ReactNode;
  isOpen: boolean;
  closeSheet: () => void;
  onCreated?: () => void;
}

export default function CreateProduct({ children, isOpen, closeSheet, onCreated }: Props) {
  const {
    control,
    formState: { errors },
    handleSubmit,
    watch,
    register,
  } = useForm<CreateProductType>({
    resolver: zodResolver(CreateProductSchema),
  });

  const formValues = watch();
  const onSubmit = async () => {
    const res = await menuService.createProduct(formValues);
    if (!res) return;
    toast.success("¡Creado nuevo producto!");
    closeSheet();
    onCreated?.();
  };

  return (
    <Sheet open={isOpen} onOpenChange={(open) => !open && closeSheet()}>
      {children && <SheetTrigger asChild>{children}</SheetTrigger>}
      <SheetContent className="p-4 w-[400px] sm:w-[600px] flex flex-col bg-dark">
        <SheetHeader className="border-b-2 border-primary">
          <div className="flex items-center justify-between">
            <SheetTitle className="flex items-center gap-2"></SheetTitle>
          </div>
          <SheetDescription>Agrega un nuevo producto</SheetDescription>
        </SheetHeader>
        <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col justify-between h-full items-center">
          <div className="flex flex-col gap-4 w-full items-center">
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
              <Input {...register("price", { valueAsNumber: true })} error={errors.price} type="number" />
            </InputLabelGroup>
            <IngredientField control={control} name="ingredients" />
            <InputLabelGroup>
              <Label htmlFor="description">Descripción</Label>
              <Textarea {...register("description")} />
            </InputLabelGroup>
          </div>
          <Button type="submit" className="w-full">
            Agregar Producto
          </Button>
        </form>
      </SheetContent>
    </Sheet>
  );
}
