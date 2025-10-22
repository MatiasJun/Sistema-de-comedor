import { Ellipsis } from "lucide-react";

import Tabs from "@/components/atoms/tabs";
import { Table, TableBody, TableCaption, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { useGetIngredients } from "@/hooks/use-get-ingretient";
import { useTabs } from "@/hooks/use-tabs";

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
  const { ingredients } = useGetIngredients();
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
                  <TableCell className="text-right">
                    <Ellipsis className="cursor-pointer"/>
                  </TableCell>
                </TableRow>
              ))}
          </TableBody>
        </Table>
      </section>
    </section>
  );
}
