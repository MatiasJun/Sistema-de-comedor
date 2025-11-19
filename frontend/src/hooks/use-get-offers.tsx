import { useCallback, useEffect, useState } from "react";
import { offerService } from "@/services/offer";
import {OfferMenu} from "@/models/offer.ts";

export function useGetOffers() {
    const [offers, setOffers] = useState<OfferMenu[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const fetchOffers = useCallback(async () => {
        setLoading(true);
        setError(null);

        try {
            const data = await offerService.getActiveOffers();
            setOffers(data ?? []);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Error desconocido");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        fetchOffers();
    }, [fetchOffers]);

    return { offers, loading, error, refetch: fetchOffers };
}
