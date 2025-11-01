import {email, z} from "zod";

export const ResetPasswordRequest = z.object({
    email,
});

export type ResetPasswordRequestType = z.infer<typeof ResetPasswordRequest>;
