import React, { useEffect, useState } from 'react';
import { INITIAL_PLANTS, POT_SIZE_UPCHARGE } from './data/nurseryData';
import {
  CartItem,
  CategorySlug,
  OrderRecord,
  PageView,
  Plant,
  PlantReview,
  PotSize,
  UserProfile,
} from './types/nursery';
import { Header } from './components/Header';
import { HomeView } from './components/HomeView';
import { QuickFilterKey, ShopView, SortOption } from './components/ShopView';
import { AboutView, PlantCareView } from './components/CareAndAboutViews';
import { PlantDetailModal } from './components/PlantDetailModal';
import { CartDrawer } from './components/CartDrawer';
import { PlantFinderModal } from './components/PlantFinderModal';
import { ProfileModal } from './components/ProfileModal';
import { AdminDashboardModal } from './components/AdminDashboardModal';
import { BrandLogoMark } from './components/BotanicalIcons';
import { mapApiPlant, nurseryApi } from './services/api';

const STORAGE_KEYS = {
  cart: 'rb_nursery_cart_v1',
  wishlist: 'rb_nursery_wishlist_v1',
  profile: 'rb_nursery_profile_v1',
  orders: 'rb_nursery_orders_v1',
  reviews: 'rb_nursery_reviews_v1',
};

function loadJSON<T>(key: string, fallback: T): T {
  try {
    const raw = window.localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

export default function App() {
  const [activeView, setActiveView] = useState<PageView>('home');
  const [selectedCategory, setSelectedCategory] = useState<CategorySlug | 'all'>('all');
  const [quickFilter, setQuickFilter] = useState<QuickFilterKey>('all');
  const [searchQuery, setSearchQuery] = useState('');
  const [sortBy, setSortBy] = useState<SortOption>('featured');

  const [cart, setCart] = useState<CartItem[]>(() => loadJSON(STORAGE_KEYS.cart, []));
  const [wishlist, setWishlist] = useState<string[]>(() =>
    loadJSON(STORAGE_KEYS.wishlist, [])
  );
  const [profile, setProfile] = useState<UserProfile | null>(() =>
    loadJSON(STORAGE_KEYS.profile, null)
  );
  const [orders, setOrders] = useState<OrderRecord[]>(() =>
    loadJSON(STORAGE_KEYS.orders, [])
  );
  const [extraReviews, setExtraReviews] = useState<Record<string, PlantReview[]>>(() =>
    loadJSON(STORAGE_KEYS.reviews, {})
  );

  const [activePlantId, setActivePlantId] = useState<string | null>(null);
  const [cartOpen, setCartOpen] = useState(false);
  const [finderOpen, setFinderOpen] = useState(false);
  const [profileOpen, setProfileOpen] = useState(false);
  const [adminOpen, setAdminOpen] = useState(false);
  const [dbPlants, setDbPlants] = useState<Plant[] | null>(null);
  const [dbConnected, setDbConnected] = useState<boolean>(false);

  const refreshPlantsFromDb = async () => {
    try {
      const apiPlants = await nurseryApi.getPlants(false);
      setDbPlants(apiPlants.map(mapApiPlant));
      setDbConnected(true);
    } catch {
      setDbConnected(false);
    }
  };

  useEffect(() => {
    refreshPlantsFromDb();
  }, []);

  // Use live MySQL plants when Java API is running, otherwise fallback to INITIAL_PLANTS
  const basePlants = dbPlants ?? INITIAL_PLANTS;
  const plants: Plant[] = basePlants.map((base) => {
    const added = extraReviews[base.id] ?? [];
    if (added.length === 0) return base;
    const baseTotalScore = (base.rating ?? 0) * base.reviewCount;
    const addedScore = added.reduce((sum, r) => sum + r.rating, 0);
    const totalCount = base.reviewCount + added.length;
    return {
      ...base,
      rating: Number(((baseTotalScore + addedScore) / totalCount).toFixed(1)),
      reviewCount: totalCount,
      reviews: [...added, ...base.reviews],
    };
  });

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.cart, JSON.stringify(cart));
    } catch {
      /* ignore storage errors */
    }
  }, [cart]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.wishlist, JSON.stringify(wishlist));
    } catch {
      /* ignore storage errors */
    }
  }, [wishlist]);

  useEffect(() => {
    try {
      if (profile) {
        window.localStorage.setItem(STORAGE_KEYS.profile, JSON.stringify(profile));
      } else {
        window.localStorage.removeItem(STORAGE_KEYS.profile);
      }
    } catch {
      /* ignore storage errors */
    }
  }, [profile]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.orders, JSON.stringify(orders));
    } catch {
      /* ignore storage errors */
    }
  }, [orders]);

  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEYS.reviews, JSON.stringify(extraReviews));
    } catch {
      /* ignore storage errors */
    }
  }, [extraReviews]);

  const scrollTop = () => window.scrollTo({ top: 0, behavior: 'smooth' });

  const handleNavigate = (view: PageView) => {
    setActiveView(view);
    scrollTop();
  };

  const handleSelectCategory = (slug: CategorySlug | 'all') => {
    setSelectedCategory(slug);
    setQuickFilter('all');
    setActiveView('shop');
    scrollTop();
  };

  const handleQuickFilter = (filter: QuickFilterKey) => {
    setSelectedCategory('all');
    setQuickFilter(filter);
    setActiveView('shop');
    scrollTop();
  };

  const handleResetFilters = () => {
    setSelectedCategory('all');
    setQuickFilter('all');
    setSearchQuery('');
    setSortBy('featured');
  };

  const handleAddToCart = (plant: Plant, potSize: PotSize = '4" Ceramic') => {
    const unitPrice = plant.price + POT_SIZE_UPCHARGE[potSize];
    setCart((prev) => {
      const idx = prev.findIndex(
        (i) => i.plantId === plant.id && i.potSize === potSize
      );
      if (idx >= 0) {
        const next = [...prev];
        next[idx] = { ...next[idx], quantity: next[idx].quantity + 1 };
        return next;
      }
      return [...prev, { plantId: plant.id, potSize, quantity: 1, unitPrice }];
    });
  };

  const handleUpdateQty = (plantId: string, potSize: PotSize, delta: number) => {
    setCart((prev) =>
      prev
        .map((item) =>
          item.plantId === plantId && item.potSize === potSize
            ? { ...item, quantity: item.quantity + delta }
            : item
        )
        .filter((item) => item.quantity > 0)
    );
  };

  const handleRemoveItem = (plantId: string, potSize: PotSize) => {
    setCart((prev) =>
      prev.filter((item) => !(item.plantId === plantId && item.potSize === potSize))
    );
  };

  const handleToggleWishlist = (plantId: string) => {
    setWishlist((prev) =>
      prev.includes(plantId) ? prev.filter((id) => id !== plantId) : [...prev, plantId]
    );
  };

  const handleSubmitReview = (
    plantId: string,
    review: Omit<PlantReview, 'id' | 'date'>
  ) => {
    const entry: PlantReview = {
      ...review,
      id: `rev-${Date.now()}`,
      date: new Date().toLocaleDateString('en-IN', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
      }),
    };
    setExtraReviews((prev) => ({
      ...prev,
      [plantId]: [entry, ...(prev[plantId] ?? [])],
    }));
  };

  const handlePlaceOrder = (
    orderInput: Omit<OrderRecord, 'id' | 'date' | 'status'>
  ): OrderRecord => {
    const newOrder: OrderRecord = {
      ...orderInput,
      id: `#RB-${1042 + orders.length}`,
      date: new Date().toLocaleDateString('en-IN', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
      }),
      status: 'Confirmed',
    };
    setOrders((prev) => [newOrder, ...prev]);
    setCart([]);

    // Persist to MySQL via Java REST API when connected
    if (dbConnected) {
      const custId = profile?.customerId ?? 1;
      nurseryApi
        .placeOrder({
          customerId: custId,
          deliveryAddress: orderInput.address,
          city: orderInput.city,
          pincode: orderInput.pinCode || '560038',
          contactNumber: orderInput.phone,
          paymentMethod:
            orderInput.paymentMethod === 'Cash on Delivery'
              ? 'Cash on Delivery'
              : 'Online Payment - Demo Mode',
          orderNotes: 'Placed from Root & Bloom Web Storefront',
          items: orderInput.items.map((i) => ({
            plantId: Number(i.plantId),
            quantity: i.quantity,
          })),
        })
        .then(() => refreshPlantsFromDb())
        .catch((err) => console.error('MySQL order sync failed:', err));
    }

    return newOrder;
  };

  const cartCount = cart.reduce((sum, item) => sum + item.quantity, 0);
  const activePlant = activePlantId
    ? plants.find((p) => p.id === activePlantId) ?? null
    : null;

  return (
    <div className="min-h-screen flex flex-col bg-[#FAF7EF] text-[#18291D]">
      <Header
        activeView={activeView}
        searchQuery={searchQuery}
        cartCount={cartCount}
        wishlistCount={wishlist.length}
        isSignedIn={profile !== null}
        plants={plants}
        onNavigate={handleNavigate}
        onSelectCategory={handleSelectCategory}
        onQuickFilter={handleQuickFilter}
        onSearchChange={setSearchQuery}
        onOpenPlant={(id) => setActivePlantId(id)}
        onOpenCart={() => setCartOpen(true)}
        onOpenProfile={() => setProfileOpen(true)}
      />

      <main className="flex-1">
        {activeView === 'home' && (
          <HomeView
            plants={plants}
            wishlist={wishlist}
            onExploreAll={() => handleQuickFilter('all')}
            onOpenFinder={() => setFinderOpen(true)}
            onSelectCategory={(slug) => handleSelectCategory(slug)}
            onOpenBeginner={() => handleQuickFilter('beginner')}
            onToggleWishlist={handleToggleWishlist}
            onAddToCart={(plant) => handleAddToCart(plant)}
            onOpenPlantDetail={(id) => setActivePlantId(id)}
          />
        )}

        {activeView === 'shop' && (
          <ShopView
            plants={plants}
            wishlist={wishlist}
            selectedCategory={selectedCategory}
            quickFilter={quickFilter}
            searchQuery={searchQuery}
            sortBy={sortBy}
            onSelectCategory={setSelectedCategory}
            onSelectQuickFilter={setQuickFilter}
            onSearchChange={setSearchQuery}
            onSortChange={setSortBy}
            onResetFilters={handleResetFilters}
            onBackHome={() => handleNavigate('home')}
            onToggleWishlist={handleToggleWishlist}
            onAddToCart={(plant) => handleAddToCart(plant)}
            onOpenPlantDetail={(id) => setActivePlantId(id)}
          />
        )}

        {activeView === 'care' && (
          <PlantCareView
            plants={plants}
            onBackHome={() => handleNavigate('home')}
            onOpenPlantDetail={(id) => setActivePlantId(id)}
            onExploreShop={() => handleQuickFilter('all')}
          />
        )}

        {activeView === 'about' && (
          <AboutView
            onBackHome={() => handleNavigate('home')}
            onExploreShop={() => handleQuickFilter('all')}
          />
        )}
      </main>

      {/* Quiet Botanical Footer */}
      <footer className="border-t border-[#E6E1D4] bg-[#F6F2E8]">
        <div className="max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-8 py-7 flex flex-col sm:flex-row items-center justify-between gap-4 text-[13px] text-[#4C5D50]">
          <div className="flex items-center gap-2.5">
            <BrandLogoMark className="w-6 h-6" />
            <span className="font-display font-bold text-[#123D25] text-[15px]">
              Root &amp; Bloom Nursery
            </span>
            <span className="hidden sm:inline text-[#B9B3A3]">·</span>
            <span className="hidden sm:inline">Bengaluru, India</span>
          </div>

          <div className="flex flex-wrap items-center justify-center gap-5 font-medium">
            <button
              type="button"
              onClick={() => handleNavigate('home')}
              className="hover:text-[#123D25] transition-colors"
            >
              Home
            </button>
            <button
              type="button"
              onClick={() => handleQuickFilter('all')}
              className="hover:text-[#123D25] transition-colors"
            >
              Shop Plants
            </button>
            <button
              type="button"
              onClick={() => handleNavigate('care')}
              className="hover:text-[#123D25] transition-colors"
            >
              Plant Care
            </button>
            <button
              type="button"
              onClick={() => handleNavigate('about')}
              className="hover:text-[#123D25] transition-colors"
            >
              About
            </button>
            <button
              type="button"
              onClick={() => setAdminOpen(true)}
              className="px-3 py-1 rounded-full bg-[#E8EEDB] text-[#123D25] hover:bg-[#dce6c8] transition-colors font-semibold"
            >
              Admin Console
            </button>
          </div>

          <p className="text-[12px] text-[#667368] flex items-center gap-2">
            <span
              className={`inline-block w-2 h-2 rounded-full ${
                dbConnected ? 'bg-[#17652F]' : 'bg-amber-500'
              }`}
            />
            <span>{dbConnected ? 'MySQL Live' : 'Offline Preview'} · © 2026 Root &amp; Bloom Nursery</span>
          </p>
        </div>
      </footer>

      {/* Interactive Drawers & Modals */}
      <PlantDetailModal
        plant={activePlant}
        isWishlisted={activePlant ? wishlist.includes(activePlant.id) : false}
        onClose={() => setActivePlantId(null)}
        onToggleWishlist={handleToggleWishlist}
        onAddToCart={handleAddToCart}
        onSubmitReview={handleSubmitReview}
      />

      <CartDrawer
        open={cartOpen}
        cart={cart}
        plants={plants}
        profile={profile}
        onClose={() => setCartOpen(false)}
        onUpdateQty={handleUpdateQty}
        onRemoveItem={handleRemoveItem}
        onPlaceOrder={handlePlaceOrder}
        onBrowsePlants={() => handleQuickFilter('all')}
      />

      <PlantFinderModal
        open={finderOpen}
        plants={plants}
        onClose={() => setFinderOpen(false)}
        onAddToCart={(plant) => handleAddToCart(plant)}
        onOpenPlantDetail={(id) => setActivePlantId(id)}
      />

      <ProfileModal
        open={profileOpen}
        profile={profile}
        wishlist={wishlist}
        orders={orders}
        plants={plants}
        onClose={() => setProfileOpen(false)}
        onSaveProfile={(p) => setProfile(p)}
        onSignOut={() => setProfile(null)}
        onToggleWishlist={handleToggleWishlist}
        onAddToCart={(plant) => handleAddToCart(plant)}
        onOpenPlantDetail={(id) => setActivePlantId(id)}
        onOpenAdmin={() => {
          setProfileOpen(false);
          setAdminOpen(true);
        }}
      />

      <AdminDashboardModal
        open={adminOpen}
        onClose={() => setAdminOpen(false)}
        onDataChanged={refreshPlantsFromDb}
      />
    </div>
  );
}
