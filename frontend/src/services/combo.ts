import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { EditCombo, GetComboResponseType } from "@/models/combo";

export const comboService = {
    getCombos: () =>
        apiRequest<GetComboResponseType>(api.get("/combos")),

    editCombo: (id: number, newCombo: EditCombo) =>
        apiRequest<null>(api.patch(`/combos/${id}`, newCombo)),

    toggleCombo: (id: number, enabled: boolean) =>
        apiRequest<null>(api.patch(`/combos/${id}/enabled?enabled=${enabled}`)),
};
