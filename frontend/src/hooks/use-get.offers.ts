import { useCallback, useEffect, useState } from "react";
import { offerService } from "@/services/offer";
import { GetOffers } from "@/models/offer";

export function useGetOffers() {
  const [offers, setOffers] = useState<GetOffers>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchOffers = useCallback(async () => {
    setLoading(true);
    setError(null);
      const offer = await offerService.getOffers();
      if (!offer) return
      setOffers(offer);
      setLoading(false);
  }, []);

  useEffect(() => {
    fetchOffers();
  }, [fetchOffers]);

  return { offers, setOffers, loading, error, refetch: fetchOffers };
}
