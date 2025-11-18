import { Edit, Ellipsis } from "lucide-react";
import { useState } from "react";

import { Button } from "@/components/ui/button";
import { Table, TableBody, TableCaption, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";

import { useGetIngredients } from "@/hooks/use-get-ingredient.ts";
import { useSheet } from "@/hooks/use-sheet";

import EditIngredientStock from "./edit-ingredient-stock";
import CreateIngredient from "./create-ingredient";
import { Ingredient } from "@/models/ingredient";

export default function Ingredients() {
    const { ingredients, refetch } = useGetIngredients();
    const [selectedIngredient, setSelectedIngredient] = useState<Ingredient>();

    const [openDropdown, setOpenDropdown] = useState<number | null>(null);

    const { openSheet, closeSheet, isSheetOpen } = useSheet();

    const {
        openSheet: openCreateSheet,
        closeSheet: closeCreateSheet,
        isSheetOpen: isCreateSheetOpen
    } = useSheet();

    return (
        <>
            <Button onClick={openCreateSheet} className="mb-4 ms-auto">
                Agregar ingrediente nuevo
            </Button>

            <Table>
                <TableCaption>Listado del stock de ingredientes</TableCaption>
                <TableHeader>
                    <TableRow>
                        <TableHead>Nombre</TableHead>
                        <TableHead>Stock</TableHead>
                        <TableHead className="text-right pr-10">Acciones</TableHead>
                    </TableRow>
                </TableHeader>

                <TableBody>
                    {ingredients?.map((ingredient, idx) => (
                        <TableRow key={idx}>
                            <TableCell className="font-medium">{ingredient.name}</TableCell>
                            <TableCell>{ingredient.stock}</TableCell>

                            <TableCell className="text-right pr-10 relative">
                                <Button
                                    variant="ghost"
                                    size="sm"
                                    onClick={() => setOpenDropdown(openDropdown === idx ? null : idx)}
                                    className="p-2 cursor-pointer ml-auto"
                                >
                                    <Ellipsis className="h-4 w-4" />
                                </Button>

                                {openDropdown === idx && (
                                    <div className=" absolute right-0 top-8 z-10 bg-white border border-gray-200 rounded-md shadow-lg min-w-[120px]">
                                        <div className="py-1">
                                            <button
                                                onClick={() => {
                                                    setSelectedIngredient(ingredient);
                                                    openSheet();
                                                    setOpenDropdown(null);
                                                }}
                                                className="flex items-center gap-2 w-full px-3 py-2 text-sm text-gray-700 hover:bg-gray-100 cursor-pointer"
                                            >
                                                <Edit className="h-4 w-4" />
                                                Editar stock
                                            </button>
                                        </div>
                                    </div>
                                )}
                            </TableCell>
                        </TableRow>
                    ))}
                </TableBody>
            </Table>

            <EditIngredientStock
                isOpen={isSheetOpen}
                closeSheet={closeSheet}
                ingredient={selectedIngredient}
                onEdited={refetch}
            />

            <CreateIngredient
                isOpen={isCreateSheetOpen}
                closeSheet={closeCreateSheet}
                onCreated={refetch}
            />
        </>
    );
}
