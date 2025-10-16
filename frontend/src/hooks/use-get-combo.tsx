import { GetComboResponseType } from "@/models/combo";
import { comboService } from "@/services/combo";
import { useEffect, useState, useTransition } from "react";

export const useGetCombo = () => {
  const [combos, setCombo] = useState<GetComboResponseType>([]);
  const [isLoading, startTransition] = useTransition();
  useEffect(() => {
    startTransition(async () => {
      const response = await comboService.getCombos();
      if (!response) return;
      setCombo(response);
    });
  }, []);

  return { combos, setCombo, isLoading, startTransition };
};
