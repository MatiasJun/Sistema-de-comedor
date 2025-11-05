import { useEffect, useState, useTransition } from "react";
import { GetProductsResponseType } from "@/models/product";
import { menuService } from "@/services/product";

export const useGetProducts = () => {
  const [products, setProducts] = useState<GetProductsResponseType>([]);
  const [isLoading, startTransition] = useTransition();
  useEffect(() => {
    startTransition(async () => {
      const response = await menuService.getMenuProducts();
      if (!response) return;
      if (response.length == 0) {
        return;
      }
      setProducts(response);
    });
  }, []);

  return { products, setProducts, isLoading, startTransition };
};
