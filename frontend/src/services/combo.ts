import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { CreateComboType, EditCombo, GetComboResponseType } from "@/models/combo";

export const comboService = {
    getCombos: () =>
        apiRequest<GetComboResponseType>(api.get("/combos")),

    editCombo: (id: number, newCombo: EditCombo) =>
        apiRequest<null>(api.patch(`/combos/${id}`, newCombo)),

    createCombo: (newCombo: CreateComboType) =>
        apiRequest<null>(api.post("/combos", newCombo)),

    toggleCombo: (id: number, enabled: boolean) =>
        apiRequest<null>(api.patch(`/combos/${id}/enabled?enabled=${enabled}`)),
};
