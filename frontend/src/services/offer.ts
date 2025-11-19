import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import {GetOffersResponse} from "@/models/offer.ts";

export const offerService = {
    getActiveOffers: () =>
        apiRequest<GetOffersResponse>(api.get("/offers")),

};
