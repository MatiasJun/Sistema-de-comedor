import * as z from "zod";
import { requiredString } from "./common";

// Domain types used when reading offers
export type WeekdayCondition = {
    type: "WEEKDAY";
    weekdays: string[];
}

export type HasProductCategoryItemCondition = {
    type: "HAS_PRODUCT_CATEGORY_ITEM",
    productCategory: string;
    minQuantity: number;
}

export type ProductCategoryPercentageDiscBenefit = {
    type: "PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT";
    productCategory: string;
    percentage: number; // keep as number for consistency
}

export type MinimunTotalAmountCondition = {
    type: "MINIMUM_TOTAL_AMOUNT",
    minAmount: number;
}

export type FixedAmountBenefit = {
    type: "FIXED_AMOUNT";
    amount: number;
}

export type HasProductItemCondition = {
    type: "HAS_PRODUCT_ITEM",
    productId: number;
    minQuantity: number;
}

export type FreeProductBenefit = {
    type: "FREE_PRODUCT";
    productId: number;
    quantity: number;
}

export type HasComboItemCondition = {
    type: "HAS_COMBO_ITEM";
    comboId: number;
    minQuantity: number;
}

export type HasEmailDomainCondition = {
    type: "USER_HAS_EMAIL_DOMAIN";
    emailDomain: string;
}

export type FullOrderPercentageDiscBenefit = {
    type: "FULL_ORDER_PERCENTAGE_DISCOUNT";
    percentage: number;
}

export type AfterTimeCondition = {
    type: "IS_AFTER_TIME";
    time: string;
}

export type ProductCategoryRatioBenefit = {
    productCategory: string;
    take: number;
    pay: number;
}

export type Conditions = HasComboItemCondition | HasProductItemCondition | MinimunTotalAmountCondition | HasProductCategoryItemCondition
        | WeekdayCondition | HasEmailDomainCondition | AfterTimeCondition;

export type Benefits = ProductCategoryPercentageDiscBenefit | FixedAmountBenefit | FreeProductBenefit
        | FullOrderPercentageDiscBenefit | ProductCategoryRatioBenefit;

export type OfferPayload = {
    name: string,
    description: string;
    conditions: Conditions[]
    benefits: Benefits[]
}

export type Offer = {
    id: number;
    name: string;
    description: string;
    available: boolean;
    payload: OfferPayload;
}

export type GetOffers = Offer[];

// Zod schemas for creating an offer (aligns with backend OfferCreateDTO)
const zWeekdayCondition = z.object({
  type: z.literal("WEEKDAY"),
  weekdays: z.array(z.string()).min(1, "Seleccione al menos un día"),
});

const zHasProductCategoryItemCondition = z.object({
  type: z.literal("HAS_PRODUCT_CATEGORY_ITEM"),
  productCategory: requiredString("La categoría es obligatoria"),
  minQuantity: z.number().int().min(1, "La cantidad debe ser al menos 1"),
});

const zHasProductItemCondition = z.object({
  type: z.literal("HAS_PRODUCT_ITEM"),
  productId: z.number(),
  minQuantity: z.number().int().min(1, "La cantidad debe ser al menos 1"),
});

const zHasComboItemCondition = z.object({
  type: z.literal("HAS_COMBO_ITEM"),
  comboId: z.number(),
  minQuantity: z.number().int().min(1, "La cantidad debe ser al menos 1"),
});

const zMinimumTotalAmountCondition = z.object({
  type: z.literal("MINIMUM_TOTAL_AMOUNT"),
  minAmount: z.number().min(0, "El monto mínimo no puede ser negativo"),
});

const zAfterTimeCondition = z.object({
    type: z.literal("IS_AFTER_TIME"),
    time: z.string().regex(/^\d{2}:\d{2}$/, "Formato esperado HH:mm"),
});

const zHasEmailDomainCondition = z.object({
    type: z.literal("USER_HAS_EMAIL_DOMAIN"),
    emailDomain: requiredString("El dominio es obligatorio"),
});


const zCondition = z.discriminatedUnion("type", [
  zWeekdayCondition,
  zHasProductCategoryItemCondition,
  zHasProductItemCondition,
  zHasComboItemCondition,
  zMinimumTotalAmountCondition,
  zAfterTimeCondition,
  zHasEmailDomainCondition,
]);

const zFixedAmountBenefit = z.object({
  type: z.literal("FIXED_AMOUNT"),
  amount: z.number().min(0, "El monto no puede ser negativo"),
});

const zProductCategoryPercentageDiscountBenefit = z.object({
  type: z.literal("PRODUCT_CATEGORY_PERCENTAGE_DISCOUNT"),
  productCategory: requiredString("La categoría es obligatoria"),
  percentage: z.number().min(0, "El porcentaje no puede ser negativo").max(100, "El porcentaje no puede superar 100"),
});

const zFreeProductBenefit = z.object({
  type: z.literal("FREE_PRODUCT"),
  productId: z.number(),
  quantity: z.number().int().min(1, "La cantidad debe ser al menos 1"),
});

const zFullOrderPercentageDiscountBenefit = z.object({
    type: z.literal("FULL_ORDER_PERCENTAGE_DISCOUNT"),
    percentage: z.number().min(0).max(100),
});

const zProductCategoryRatioBenefit = z.object({
    type: z.literal("PRODUCT_CATEGORY_RATIO"),
    productCategory: requiredString("La categoría es obligatoria"),
    take: z.number().int().min(1),
    pay: z.number().int().min(1),
});


const zBenefit = z.discriminatedUnion("type", [
  zFixedAmountBenefit,
  zProductCategoryPercentageDiscountBenefit,
  zFreeProductBenefit,
  zFullOrderPercentageDiscountBenefit,
  zProductCategoryRatioBenefit,
]);

export const CreateOffer = z.object({
  name: requiredString("El nombre es obligatorio"),
  description: requiredString("La descripción es obligatoria"),
  conditions: z.array(zCondition).optional(),
  benefits: z.array(zBenefit).optional(),
});

export type CreateOfferType = z.infer<typeof CreateOffer>;

export interface OfferMenu {
    id: number;
    name: string;
    description: string;
    available: boolean;
    conditions: string;
    benefits: string;
}

export type GetOffersResponse = OfferMenu[];

export const UpdateOffer = z.object({
    description:  requiredString("La descripción es obligatoria")
})

export type UpdateOfferType = z.infer<typeof UpdateOffer>