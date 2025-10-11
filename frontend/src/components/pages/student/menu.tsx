import { useEffect, useState, useTransition } from "react";
import toast from "react-hot-toast";

import productImg from "@/assets/images/generic_food.webp";
import { GetProductsResponseType } from "@/models/product";
import { menuService } from "@/services/product";

export default function Menu() {
  const [products, setProducts] = useState<GetProductsResponseType>([]);
  const [, startTransition] = useTransition();

  useEffect(() => {
    startTransition(async () => {
      const response = await menuService.getMenuProducts();
      if (!response) {
        toast.error("No hay productos para mostrar!");
        return;
      }
      setProducts(response);
    });
  }, []);

  return (
    <section className="w-full p-4 lg:p-8">
      <h2 className="text-4xl font-extrabold text-background-dark dark:text-background-light mb-8">Menú</h2>
      <div className="mb-8 border-b border-primary/20">
        <div className="flex gap-6">
          <a className="border-b-2 border-primary pb-2 text-sm font-bold text-primary" href="#">
            Productos
          </a>
          <a
            className="border-b-2 border-transparent pb-2 text-sm font-medium text-background-dark/60 hover:text-primary dark:text-background-light/60 dark:hover:text-primary"
            href="#"
          >
            Combos
          </a>
        </div>
      </div>
      <div>
        {products?.map((product) => (
          <div className="flex w-48 flex-none flex-col gap-2" key={product.id}>
            <div className="aspect-square w-full overflow-hidden rounded-lg">
              <img alt={product.description} className="h-full w-full object-cover" src={productImg} />
            </div>
            <div>
              <p className="font-semibold text-background-dark dark:text-background-light">{product.name}</p>
              <p className="font-semibold text-background-dark dark:text-background-light">${product.price}</p>
              <p className="text-sm text-background-dark/70 dark:text-background-light/70">{product.description}</p>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
