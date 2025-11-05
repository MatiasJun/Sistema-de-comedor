import { GetComboResponseType } from "@/models/combo";
import { comboService } from "@/services/combo";
import { useEffect, useState, useTransition, useCallback } from "react";

export const useGetCombo = () => {
    const [combos, setCombo] = useState<GetComboResponseType>([]);
    const [isLoading, startTransition] = useTransition();

    const fetchCombos = useCallback(async () => {
        startTransition(async () => {
            const response = await comboService.getCombos();
            if (!response) return;
            setCombo(response);
        });
    }, []);

    useEffect(() => {
        fetchCombos();
    }, [fetchCombos]);

    return { combos, setCombo, isLoading, refetch: fetchCombos };
};
