import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { GetComboResponseType } from "@/models/combo";

export const comboService = {
  getCombos: () => apiRequest<GetComboResponseType>(api.get("/combos")),
};
