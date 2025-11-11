import { Edit, Ellipsis, ImageUp, Trash2 } from "lucide-react";
import { useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import {
    Table, TableBody, TableCaption, TableCell,
    TableHead, TableHeader, TableRow,
} from "@/components/ui/table";
import { Switch } from "@/components/ui/switch";
import { useGetProducts } from "@/hooks/use-get-product";
import { useSheet } from "@/hooks/use-sheet";
import { Product } from "@/models/product";
import { menuService } from "@/services/product";
import CreateProduct from "./create-product";
import EditProduct from "./edit-product";
import genericFood from "@/assets/images/generic_food.webp";

export default function Products() {
    const { products, refetch, setProducts } = useGetProducts();
    const [selectedProduct, setSelectedProduct] = useState<Product>();
    const [isLoading, setIsLoading] = useState(false);
    const [openDropdown, setOpenDropdown] = useState<number | null>(null);
    const [openImageMenu, setOpenImageMenu] = useState<number | null>(null);
    const { openSheet, closeSheet, isSheetOpen } = useSheet();
    const { openSheet: openCreateSheet, closeSheet: closeCreateSheet, isSheetOpen: isCreateSheetOpen } = useSheet();

    const fileInputRef = useRef<HTMLInputElement | null>(null);
    const [uploadingId, setUploadingId] = useState<number | null>(null);

    const handleToggleProduct = async (id: number, status: boolean) => {
        setIsLoading(true);
        await menuService.toggleProduct(id, status ? "HABILITADO" : "DESHABILITADO");
        setProducts(prev =>
            prev.map(p => (p.id === id ? { ...p, available: !p.available } : p))
        );
        setIsLoading(false);
    };

    const handleImageChange = async (e: React.ChangeEvent<HTMLInputElement>, productId: number) => {
        const file = e.target.files?.[0];
        if (!file) return;

        const formData = new FormData();
        formData.append("file", file);

        setUploadingId(productId);
        try {
            await menuService.updateImage(productId, formData);
            const newImageUrl = `${menuService.getImage(productId)}?t=${Date.now()}`;
            setProducts(prev =>
                prev.map(p => (p.id === productId ? { ...p, imageUrl: newImageUrl } : p))
            );
        } catch (error) {
            console.error("Error al subir la imagen:", error);
        } finally {
            setUploadingId(null);
            setOpenImageMenu(null);
        }
    };

    const handleDeleteImage = async (productId: number) => {
        try {
            await menuService.deleteImage(productId);
            setProducts(prev =>
                prev.map(p => (p.id === productId ? { ...p, imageUrl: undefined } : p))
            );
        } catch (error) {
            console.error("Error al eliminar la imagen:", error);
        } finally {
            setOpenImageMenu(null);
        }
    };

    return (
        <>
            <Button onClick={openCreateSheet} className="mb-4 ms-auto">
                Agrega un producto nuevo
            </Button>

            <Table>
                <TableCaption>Listado del stock de Productos</TableCaption>
                <TableHeader>
                    <TableRow>
                        <TableHead>Imagen</TableHead>
                        <TableHead>Nombre</TableHead>
                        <TableHead>Categoria</TableHead>
                        <TableHead>Descripción</TableHead>
                        <TableHead>Precio</TableHead>
                        <TableHead>Stock</TableHead>
                        <TableHead>Disponible</TableHead>
                        <TableHead>Acciones</TableHead>
                    </TableRow>
                </TableHeader>

                <TableBody>
                    {products?.map((product, idx) => {
                        const imageUrl =
                            (product as any).imageUrl ||
                            `${menuService.getImage(product.id)}?t=${Date.now()}`;

                        return (
                            <TableRow key={idx}>
                                <TableCell className="relative">
                                    <div
                                        className="relative w-12 h-12 cursor-pointer"
                                        onClick={() =>
                                            setOpenImageMenu(openImageMenu === idx ? null : idx)
                                        }
                                    >
                                        <img
                                            src={imageUrl || genericFood}
                                            alt={product.name}
                                            onError={(e) => {
                                                (e.target as HTMLImageElement).src = genericFood;
                                            }}
                                            className={`h-12 w-12 rounded-md object-cover border ${
                                                uploadingId === product.id ? "opacity-50" : ""
                                            }`}
                                        />
                                        {uploadingId === product.id && (
                                            <div className="absolute inset-0 flex items-center justify-center bg-white/60 text-xs text-gray-600 rounded-md">
                                                Subiendo...
                                            </div>
                                        )}
                                    </div>

                                    {/* menú imagen */}
                                    {openImageMenu === idx && (
                                        <div className="absolute left-0 mt-1 bg-white border rounded-md shadow-md z-20 w-40">
                                            <button
                                                className="flex items-center gap-2 px-3 py-2 text-sm hover:bg-gray-100 w-full"
                                                onClick={() => {
                                                    fileInputRef.current?.click();
                                                    fileInputRef.current!.dataset.id = product.id.toString();
                                                }}
                                            >
                                                <ImageUp className="w-4 h-4" /> Subir nueva
                                            </button>
                                            <button
                                                className="flex items-center gap-2 px-3 py-2 text-sm text-red-600 hover:bg-gray-100 w-full"
                                                onClick={() => handleDeleteImage(product.id)}
                                            >
                                                <Trash2 className="w-4 h-4" /> Eliminar
                                            </button>
                                        </div>
                                    )}

                                    {/* input oculto */}
                                    <input
                                        type="file"
                                        ref={fileInputRef}
                                        accept="image/*"
                                        className="hidden"
                                        onChange={(e) =>
                                            handleImageChange(
                                                e,
                                                Number(fileInputRef.current?.dataset.id)
                                            )
                                        }
                                    />
                                </TableCell>

                                <TableCell className="font-medium">{product.name}</TableCell>
                                <TableCell className="font-medium">{product.category}</TableCell>
                                <TableCell className="font-medium">
                                    {product.description.slice(0, 10)}...
                                </TableCell>
                                <TableCell className="font-medium">{product.price}</TableCell>
                                <TableCell>{product.stock}</TableCell>
                                <TableCell className="font-medium">
                                    <Switch
                                        checked={product.available}
                                        onCheckedChange={() =>
                                            handleToggleProduct(product.id, !product.available)
                                        }
                                        disabled={isLoading}
                                    />
                                </TableCell>

                                <TableCell className="text-right relative">
                                    <Button
                                        variant="ghost"
                                        size="sm"
                                        onClick={() =>
                                            setOpenDropdown(openDropdown === idx ? null : idx)
                                        }
                                        className="p-2 cursor-pointer"
                                    >
                                        <Ellipsis className="h-4 w-4" />
                                    </Button>

                                    {openDropdown === idx && (
                                        <div className="absolute right-0 top-8 z-10 bg-white border border-gray-200 rounded-md shadow-lg min-w-[120px]">
                                            <div className="py-1">
                                                <button
                                                    onClick={() => {
                                                        setSelectedProduct(product);
                                                        openSheet();
                                                        setOpenDropdown(null);
                                                    }}
                                                    className="flex items-center gap-2 w-full px-3 py-2 text-sm text-gray-700 hover:bg-gray-100 cursor-pointer"
                                                >
                                                    <Edit className="h-4 w-4" />
                                                    Editar
                                                </button>
                                            </div>
                                        </div>
                                    )}
                                </TableCell>
                            </TableRow>
                        );
                    })}
                </TableBody>
            </Table>

            <EditProduct
                isOpen={isSheetOpen}
                closeSheet={closeSheet}
                product={selectedProduct}
                onEditProduct={refetch}
            />
            <CreateProduct
                isOpen={isCreateSheetOpen}
                closeSheet={closeCreateSheet}
                onCreated={refetch}
            />
        </>
    );
}
