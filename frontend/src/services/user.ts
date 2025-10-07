import { apiRequest } from "@/lib/utils";
import { api } from "./api";
import {
  StudentRegisterType,
} from "@/models/auth";


export const userService = {
  studentRegister: (user: StudentRegisterType) =>
    apiRequest<null>(
      api.post("/users", user),
    ),


};