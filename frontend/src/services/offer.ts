import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import { CreateOfferType } from "@/models/offer";
import { GetOffers } from "@/models/offer";
import {GetOffersResponse} from "@/models/offer.ts";

export const offerService = {
    getOffers: () =>
        apiRequest<GetOffers>(api.get("/offers")),

    createOffer: (payload: CreateOfferType) =>
        apiRequest<unknown>(api.post("/offers", payload)),

    toggleOffer: (id: number, enabled: boolean) =>
        apiRequest<null>(api.patch(`/offers/${id}/enabled?enabled=${enabled}`)),

    getActiveOffers: () =>
        apiRequest<GetOffersResponse>(api.get("/offers")),

};
