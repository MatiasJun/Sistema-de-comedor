import { useCallback, useEffect, useState } from "react";

import { menuService } from "@/services/product";

export function useGetProducts() {
  const [products, setProducts] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchProducts = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await menuService.getMenuProducts();
      setProducts(data ?? []);
    } catch (err: unknown) {
      if (err instanceof Error) setError(err.message);
      else setError("Error desconocido");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchProducts();
  }, [fetchProducts]);


  return { products, setProducts, loading, error, refetch: fetchProducts };
}
