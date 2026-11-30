export type Customer = {
  id: string;
  name: string;
  address: string;
  email: string;
  phone: string;
};
export type Category = { id: string; name: string; description: string };
export type ProductState =
  | "AVAILABLE"
  | "OUT_OF_STOCK"
  | "PRODUCTION"
  | "DISCONTINUED";
export type Product = {
  id: string;
  name: string;
  categoryId: string;
  price: number;
  stock: number;
  state: ProductState;
};
export type Status =
  | "CREATED"
  | "ACTIVATED"
  | "ABANDONED"
  | "PREPARING"
  | "SHIPPED"
  | "DELIVERED";
export type Line = {
  id: string;
  productId: string;
  productName: string;
  quantity: number;
  unitPrice: number;
  discount: number;
};
export type Order = {
  id: string;
  customerId: string;
  customerName: string;
  createdAt: string;
  deliveryDate: string;
  deliveryAddress: string;
  status: Status;
  lines: Line[];
  total: number;
};
export type Window = {
  start: number;
  end: number;
  count: number;
  total: number;
};
export const statuses: Record<Status, string> = {
  CREATED: "Créée",
  ACTIVATED: "Activée",
  ABANDONED: "Abandonnée",
  PREPARING: "En préparation",
  SHIPPED: "Expédiée",
  DELIVERED: "Livrée",
};
export const states: Record<ProductState, string> = {
  AVAILABLE: "Disponible",
  OUT_OF_STOCK: "Rupture",
  PRODUCTION: "Production",
  DISCONTINUED: "Abandon",
};
export const transitions: Record<Status, Status[]> = {
  CREATED: ["ACTIVATED", "ABANDONED"],
  ACTIVATED: ["PREPARING", "ABANDONED"],
  PREPARING: ["SHIPPED", "ABANDONED"],
  SHIPPED: ["DELIVERED"],
  DELIVERED: [],
  ABANDONED: [],
};
export const money = (v: number) =>
  new Intl.NumberFormat("fr-MA", {
    style: "currency",
    currency: "MAD",
    maximumFractionDigits: 2,
  }).format(v);
