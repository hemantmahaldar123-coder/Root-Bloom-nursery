import { CategorySlug, Plant, UserProfile } from '../types/nursery';

export interface ApiCategory {
  categoryId: number;
  categoryName: string;
  description: string;
}

export interface ApiPlant {
  plantId: number;
  categoryId: number;
  categoryName: string;
  name: string;
  description: string;
  price: number;
  stockQuantity: number;
  imagePath: string;
  wateringRequirements: string;
  sunlightRequirements: string;
  soilRequirements: string;
  careInstructions: string;
  active: boolean;
  averageRating: number;
  reviewCount: number;
}

export interface ApiOrder {
  orderId: number;
  customerId: number;
  customerName: string;
  customerEmail: string;
  orderDate: string;
  totalAmount: number;
  deliveryAddress: string;
  city: string;
  pincode: string;
  contactNumber: string;
  paymentMethod: string;
  paymentStatus: string;
  orderStatus: string;
  orderNotes: string;
  items: Array<{
    plantId: number;
    plantName: string;
    quantity: number;
    unitPrice: number;
    subtotal: number;
  }>;
}

export interface ApiDashboardStats {
  totalPlants: number;
  totalCustomers: number;
  totalOrders: number;
  pendingOrders: number;
  completedOrders: number;
  cancelledOrders: number;
  totalRevenue: number;
  lowStockPlants: number;
}

function mapCategorySlug(categoryName: string): CategorySlug {
  const n = categoryName.toLowerCase();
  if (n.includes('flower') || n.includes('outdoor')) return 'flowering';
  if (n.includes('low-light')) return 'low-light';
  if (n.includes('succulent')) return 'succulents';
  if (n.includes('medicinal') || n.includes('fruit')) return 'medicinal';
  return 'indoor';
}

function mapLight(sunlight: string): Plant['light'] {
  const s = (sunlight || '').toLowerCase();
  if (s.includes('full') || s.includes('direct')) return 'Direct Sun';
  if (s.includes('low') || s.includes('shade')) return 'Low Light';
  return 'Bright Indirect';
}

export function mapApiPlant(p: ApiPlant): Plant {
  const slug = mapCategorySlug(p.categoryName);
  const featuredNames = ['Snake Plant', 'Peace Lily', 'Jade Plant', 'Money Plant'];
  return {
    id: String(p.plantId),
    name: p.name,
    botanicalName: p.categoryName,
    category: slug,
    categoryLabel: p.categoryName,
    price: Number(p.price),
    image: p.imagePath || '/assets/nursery/cat-indoor.jpg',
    fallbackTone: 'from-[#E8EEDB] to-[#C9D9B6]',
    rating: p.reviewCount > 0 ? p.averageRating : null,
    reviewCount: p.reviewCount,
    featured: featuredNames.includes(p.name),
    beginnerFriendly: p.stockQuantity > 0,
    airPurifying: p.categoryName.toLowerCase().includes('purifying') || p.name === 'Snake Plant',
    petFriendly: p.name === 'Areca Palm' || p.name === 'Spider Plant',
    light: mapLight(p.sunlightRequirements),
    watering: p.wateringRequirements || 'Weekly when top soil is dry',
    humidity: 'Moderate (40–60%)',
    heightCm: '25–45 cm',
    difficulty: 'Easy',
    spaces: ['Living Room', 'Office Desk'],
    description: p.description || '',
    careTips: [
      p.wateringRequirements ? `Watering: ${p.wateringRequirements}` : 'Water moderately.',
      p.sunlightRequirements ? `Sunlight: ${p.sunlightRequirements}` : 'Bright indirect light.',
      p.soilRequirements ? `Soil: ${p.soilRequirements}` : 'Well-draining potting mix.',
      p.careInstructions || 'Keep leaves clean and check soil moisture regularly.',
    ],
    potIncluded: 'Nursery Pot Included',
    stockCount: p.stockQuantity,
    reviews: [],
  };
}

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  });
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.error || `Request failed (${res.status})`);
  }
  return data as T;
}

export const nurseryApi = {
  health: () => request<{ status: string; databaseConnected: boolean }>('/api/health'),
  getCategories: () => request<ApiCategory[]>('/api/categories'),
  getPlants: (includeInactive = false) =>
    request<ApiPlant[]>(`/api/plants${includeInactive ? '?includeInactive=true' : ''}`),
  createPlant: (payload: Record<string, unknown>) =>
    request<ApiPlant>('/api/plants', { method: 'POST', body: JSON.stringify(payload) }),
  updatePlant: (plantId: number, payload: Record<string, unknown>) =>
    request<ApiPlant>(`/api/plants/${plantId}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deletePlant: (plantId: number) =>
    request<{ deleted: boolean; softDeactivated: boolean }>(`/api/plants/${plantId}`, {
      method: 'DELETE',
    }),
  loginCustomer: (email: string, password: string) =>
    request<UserProfile & { customerId: number; pincode: string }>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),
  registerCustomer: (payload: Record<string, string>) =>
    request<UserProfile & { customerId: number; pincode: string }>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  loginAdmin: (email: string, password: string) =>
    request<{ adminId: number; name: string; email: string }>('/api/auth/admin-login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),
  getCustomerOrders: (customerId: number) =>
    request<ApiOrder[]>(`/api/orders?customerId=${customerId}`),
  placeOrder: (payload: Record<string, unknown>) =>
    request<ApiOrder>('/api/orders', { method: 'POST', body: JSON.stringify(payload) }),
  getDashboardStats: () => request<ApiDashboardStats>('/api/admin/dashboard'),
  getAdminOrders: (status = 'All') =>
    request<ApiOrder[]>(`/api/admin/orders?status=${encodeURIComponent(status)}`),
  updateOrderStatus: (orderId: number, status: string, updatedBy: string) =>
    request<{ updated: boolean }>(`/api/admin/orders/${orderId}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status, updatedBy }),
    }),
};
