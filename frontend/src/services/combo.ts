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

    getImage: (id: number) => {
        return `${api.defaults.baseURL}/combos/${id}/image`;
    },

    updateImage: (id: number, formData: FormData) =>
        apiRequest<void>(
            api.put(`/combos/${id}/image`, formData, {
                headers: { "Content-Type": "multipart/form-data" },
            })
        ),

    deleteImage: (id: number) =>
        apiRequest<void>(api.delete(`/combos/${id}/image`)),
};
