import { useState } from "react";
import toast from "react-hot-toast";
import { CreateOfferType } from "@/models/offer";
import { offerService } from "@/services/offer";

export function useCreateOffer() {
  const [isLoading, setLoading] = useState(false);

  const createOffer = async (payload: CreateOfferType) => {
    try {
      setLoading(true);
      const res = await offerService.createOffer(payload);
      if (!res) {
        toast.error("No se pudo crear la oferta");
        return null;
      }
      toast.success("¡Oferta creada correctamente!");
      return res;
    } catch {
      toast.error("Error al crear la oferta");
      return null;
    } finally {
      setLoading(false);
    }
  };

  return { createOffer, isLoading };
}
