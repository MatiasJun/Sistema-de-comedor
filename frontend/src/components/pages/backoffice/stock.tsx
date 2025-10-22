import { Ellipsis, Edit, Trash2 } from "lucide-react";
import { useState } from "react";

import Tabs from "@/components/atoms/tabs";
import { Table, TableBody, TableCaption, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Button } from "@/components/ui/button";
import { useGetIngredients } from "@/hooks/use-get-ingretient";
import { useTabs } from "@/hooks/use-tabs";
import { ingredientService } from "@/services/ingredient";

const TABS = [
  {
    label: "Ingredientes",
  },
  {
    label: "Productos",
  },
  {
    label: "Combos",
  },
  {
    label: "Ofertas",
  },
];

export default function Stock() {
  const tabState = useTabs();
  const { ingredients, setIngredients } = useGetIngredients();
  const [openDropdown, setOpenDropdown] = useState<number | null>(null);

  const handleEdit = (ingredientId: number) => {
    setOpenDropdown(null);
  };

  const handleDelete = async (ingredientId: number) => {
    console.log("Delete ingredient:", ingredientId);
    const response = await ingredientService.deleteIngredient(ingredientId);
    if (!response){ return}

    // Refresh the page after successful deletion
    window.location.reload();
    setOpenDropdown(null);
  };

  return (
    <section className="flex-1 p-8">
      <header className="mb-8">
        <h2 className="text-4xl font-bold text-slate-900 dark:text-white">Stock Manager</h2>
      </header>
      <Tabs tabs={TABS} {...tabState} />

      <section className="p-8 mt-8">
        <Table>
          <TableCaption>Listado del stock de ingredientes</TableCaption>
          <TableHeader>
            <TableRow>
              <TableHead>Nombre</TableHead>
              <TableHead>Stock</TableHead>
              <TableHead>Acciones</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
              {ingredients.map((ingredient, idx) => (
                <TableRow key={idx}>
                  <TableCell className="font-medium">{ingredient.name}</TableCell>
                  <TableCell>{ingredient.stock}</TableCell>
                  <TableCell className="text-right relative">
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={() => setOpenDropdown(openDropdown === idx ? null : idx)}
                      className="p-2"
                    >
                      <Ellipsis className="cursor-pointer h-4 w-4"/>
                    </Button>
                    
                    {openDropdown === idx && (
                      <div className="absolute right-0 top-8 z-10 bg-white border border-gray-200 rounded-md shadow-lg min-w-[120px]">
                        <div className="py-1">
                          <button
                            onClick={() => handleEdit(ingredient.id || idx)}
                            className="flex items-center gap-2 w-full px-3 py-2 text-sm text-gray-700 hover:bg-gray-100"
                          >
                            <Edit className="h-4 w-4" />
                            Editar
                          </button>
                          <button
                            onClick={() => handleDelete(ingredient.id || idx)}
                            className="flex items-center gap-2 w-full px-3 py-2 text-sm text-red-600 hover:bg-red-50"
                          >
                            <Trash2 className="h-4 w-4" />
                            Eliminar
                          </button>
                        </div>
                      </div>
                    )}
                  </TableCell>
                </TableRow>
              ))}
          </TableBody>
        </Table>
      </section>
    </section>
  );
}
