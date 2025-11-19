export interface Offer {
    id: number;
    name: string;
    description: string;
    available: boolean;
    conditions: string;
    benefits: string;
}

export type GetOffersResponse = Offer[];
