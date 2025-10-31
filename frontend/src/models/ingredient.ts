export type Ingredient = {
    name: string;
    id: number;
    stock: number;
}

export type GetIngredientsResponse = Ingredient[];

export type EditIngredientStock = {
    stock:  number
}