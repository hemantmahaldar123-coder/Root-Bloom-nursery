export type CategorySlug =
  | 'indoor'
  | 'flowering'
  | 'low-light'
  | 'succulents'
  | 'medicinal';

export type PageView = 'home' | 'shop' | 'care' | 'about';

export type LightRequirement = 'Low Light' | 'Bright Indirect' | 'Direct Sun';
export type DifficultyLevel = 'Easy' | 'Moderate';
export type PotSize = '4" Ceramic' | '6" Terracotta' | '8" Self-Watering';

export interface PlantReview {
  id: string;
  author: string;
  city: string;
  rating: number;
  date: string;
  comment: string;
}

export interface Plant {
  id: string;
  name: string;
  botanicalName: string;
  category: CategorySlug;
  categoryLabel: string;
  price: number;
  image: string;
  fallbackTone: string;
  rating: number | null;
  reviewCount: number;
  featured: boolean;
  beginnerFriendly: boolean;
  airPurifying: boolean;
  petFriendly: boolean;
  light: LightRequirement;
  watering: string;
  humidity: string;
  heightCm: string;
  difficulty: DifficultyLevel;
  spaces: Array<'Living Room' | 'Bedroom' | 'Office Desk' | 'Sunny Balcony'>;
  description: string;
  careTips: string[];
  potIncluded: string;
  stockCount: number;
  reviews: PlantReview[];
}

export interface CategoryItem {
  slug: CategorySlug;
  name: string;
  shortDesc: string;
  image: string;
  plantCount: number;
}

export interface CartItem {
  plantId: string;
  potSize: PotSize;
  quantity: number;
  unitPrice: number;
}

export interface UserProfile {
  customerId?: number;
  name: string;
  email: string;
  phone: string;
  city: string;
  address: string;
  pincode?: string;
}

export interface OrderRecord {
  id: string;
  date: string;
  items: Array<{
    plantId: string;
    name: string;
    image: string;
    potSize: PotSize;
    quantity: number;
    unitPrice: number;
  }>;
  subtotal: number;
  deliveryFee: number;
  total: number;
  paymentMethod: 'Cash on Delivery' | 'UPI' | 'Card';
  customerName: string;
  phone: string;
  address: string;
  city: string;
  pinCode: string;
  status: 'Confirmed' | 'Preparing' | 'Dispatched';
}
