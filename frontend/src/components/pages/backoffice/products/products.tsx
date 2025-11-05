import { Edit, Ellipsis } from "lucide-react";
import { useState } from "react";

import { Button } from "@/components/ui/button";
import { Table, TableBody, TableCaption, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { useGetProducts } from "@/hooks/use-get-product";
import { useSheet } from "@/hooks/use-sheet";
import { Product } from "@/models/product";
import { menuService } from "@/services/product";

import CreateProduct from "./create-product";
import EditProduct from "./edit-product";
import { Switch } from "@/components/ui/switch";

export default function Products() {
  const { products, refetch, setProducts } = useGetProducts();
  const [selectedProduct, setSelectedProduct] = useState<Product>();
  const [isLoading, setIsLoading] = useState(false);
  const [openDropdown, setOpenDropdown] = useState<number | null>(null);
  const { openSheet, closeSheet, isSheetOpen } = useSheet();
  const { openSheet: openCreateSheet, closeSheet: closeCreateSheet, isSheetOpen: isCreateSheetOpen } = useSheet();
  const handleToggleProduct = async (id: number, status: boolean) => {
    setIsLoading(true)
    await menuService.toggleProduct(id, status ? "HABILITADO" : "DESHABILITADO");
    setProducts((prev) => prev.map((combo) => (combo.id == id ? { ...combo, available: !combo.available } : combo)));
    setIsLoading(false)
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
          {products?.map((product, idx) => (
            <TableRow key={idx}>
              <TableCell className="font-medium">{product.name}</TableCell>
              <TableCell className="font-medium">{product.category}</TableCell>
              <TableCell className="font-medium">{product.description.slice(0, 10)}...</TableCell>
              <TableCell className="font-medium">{product.price}</TableCell>
              <TableCell>{product.stock}</TableCell>
              <TableCell className="font-medium">
                <Switch
                  checked={product.available}
                  onCheckedChange={() => handleToggleProduct(product.id, !product.available)}
                  disabled={isLoading}
                />
              </TableCell>
              <TableCell className="text-right relative">
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => setOpenDropdown(openDropdown === idx ? null : idx)}
                  className="p-2 cursor-pointer"
                >
                  <Ellipsis className="h-4 w-4" />
                </Button>

                {openDropdown === idx && (
                  <div className=" absolute right-0 top-8 z-10 bg-white border border-gray-200 rounded-md shadow-lg min-w-[120px]">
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
                      {/* <button
                        onClick={() => handleDelete(ingredient.id || idx)}
                        className="flex items-center gap-2 w-full px-3 py-2 text-sm text-red-600 hover:bg-red-50 cursor-pointer"
                      >
                        <Trash2 className="h-4 w-4" />
                        Eliminar
                      </button> */}
                    </div>
                  </div>
                )}
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
      <EditProduct isOpen={isSheetOpen} closeSheet={closeSheet} product={selectedProduct} onEditProduct={refetch}/>
      <CreateProduct isOpen={isCreateSheetOpen} closeSheet={closeCreateSheet} onCreated={refetch} />
    </>
  );
}
