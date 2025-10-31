export interface Combo {
    id: number,
    available: boolean,
    description: string,
    name: string,
    price: number
}

export type GetComboResponseType = Combo[]

export type EditCombo = {
    price: number;
}
