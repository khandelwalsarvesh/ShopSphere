import { config } from "../config";
import { apiRequest } from "./api";

export function fetchProducts() {
  return apiRequest("product", config.productsPath);
}

export function fetchProduct(id) {
  return apiRequest("product", `${config.productsPath}/${id}`);
}
