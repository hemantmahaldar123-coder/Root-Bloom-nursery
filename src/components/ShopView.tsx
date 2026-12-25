import React, { useMemo } from 'react';
import { ArrowLeft, Search, SlidersHorizontal, X } from 'lucide-react';
import { CATEGORIES } from '../data/nurseryData';
import { CategorySlug, Plant } from '../types/nursery';
import { LeafSprig } from './BotanicalIcons';
import { ProductCard } from './ProductCard';

export type QuickFilterKey =
  | 'all'
  | 'beginner'
  | 'air-purifying'
  | 'pet-friendly'
  | 'under-299';

export type SortOption = 'featured' | 'price-asc' | 'price-desc' | 'rating-desc';

interface ShopViewProps {
  plants: Plant[];
  wishlist: string[];
  selectedCategory: CategorySlug | 'all';
  quickFilter: QuickFilterKey;
  searchQuery: string;
  sortBy: SortOption;
  onSelectCategory: (cat: CategorySlug | 'all') => void;
  onSelectQuickFilter: (f: QuickFilterKey) => void;
  onSearchChange: (q: string) => void;
  onSortChange: (s: SortOption) => void;
  onResetFilters: () => void;
  onBackHome: () => void;
  onToggleWishlist: (plantId: string) => void;
  onAddToCart: (plant: Plant) => void;
  onOpenPlantDetail: (plantId: string) => void;
}

export function ShopView({
  plants,
  wishlist,
  selectedCategory,
  quickFilter,
  searchQuery,
  sortBy,
  onSelectCategory,
  onSelectQuickFilter,
  onSearchChange,
  onSortChange,
  onResetFilters,
  onBackHome,
  onToggleWishlist,
  onAddToCart,
  onOpenPlantDetail,
}: ShopViewProps) {
  const filteredPlants = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    const list = plants.filter((p) => {
      if (selectedCategory !== 'all' && p.category !== selectedCategory) return false;
      if (quickFilter === 'beginner' && !p.beginnerFriendly) return false;
      if (quickFilter === 'air-purifying' && !p.airPurifying) return false;
      if (quickFilter === 'pet-friendly' && !p.petFriendly) return false;
      if (quickFilter === 'under-299' && p.price > 299) return false;
      if (q) {
        return (
          p.name.toLowerCase().includes(q) ||
          p.botanicalName.toLowerCase().includes(q) ||
          p.categoryLabel.toLowerCase().includes(q) ||
          p.description.toLowerCase().includes(q)
        );
      }
      return true;
    });

    const sorted = [...list];
    if (sortBy === 'price-asc') sorted.sort((a, b) => a.price - b.price);
    else if (sortBy === 'price-desc') sorted.sort((a, b) => b.price - a.price);
    else if (sortBy === 'rating-desc') sorted.sort((a, b) => (b.rating ?? 0) - (a.rating ?? 0));
    else sorted.sort((a, b) => Number(b.featured) - Number(a.featured));
    return sorted;
  }, [plants, selectedCategory, quickFilter, searchQuery, sortBy]);

  const activeCategoryObj = CATEGORIES.find((c) => c.slug === selectedCategory);

  return (
    <div className="max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-8 py-8 sm:py-10 animate-fade-in-up">
      <button
        type="button"
        onClick={onBackHome}
        className="inline-flex items-center gap-1.5 text-[13.5px] font-medium text-[#4C5D50] hover:text-[#123D25] mb-5 transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>Back to Home</span>
      </button>

      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 pb-6 border-b border-[#E5E0D3]">
        <div>
          <div className="flex items-center gap-2.5">
            <LeafSprig className="w-7 h-7 shrink-0" />
            <h1 className="font-display font-bold text-[clamp(1.85rem,3vw,2.45rem)] text-[#123D25] tracking-[-0.02em]">
              {activeCategoryObj ? activeCategoryObj.name : 'Shop Plants'}
            </h1>
          </div>
          <p className="text-[14.5px] text-[#4C5D50] mt-2 max-w-[560px]">
            {activeCategoryObj
              ? activeCategoryObj.shortDesc
              : 'Browse carefully nurtured indoor, flowering, low-light, succulent, and medicinal plants ready for your home.'}
          </p>
        </div>

        <div className="flex items-center gap-3 shrink-0">
          <span className="text-[13px] text-[#4C5D50] tabular-nums whitespace-nowrap">
            {filteredPlants.length} {filteredPlants.length === 1 ? 'plant' : 'plants'}
          </span>
          <select
            value={sortBy}
            onChange={(e) => onSortChange(e.target.value as SortOption)}
            aria-label="Sort plants"
            className="h-10 px-3.5 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] font-medium text-[#18291D] focus:outline-none focus:border-[#17652F]"
          >
            <option value="featured">Sort: Featured</option>
            <option value="price-asc">Price: Low to High</option>
            <option value="price-desc">Price: High to Low</option>
            <option value="rating-desc">Top Rated</option>
          </select>
        </div>
      </div>

      {/* Interactive Filter Controls */}
      <div className="py-5 space-y-3.5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          {/* Category Segmented Buttons */}
          <div className="flex flex-wrap items-center gap-1.5" role="group" aria-label="Filter by category">
            <button
              type="button"
              onClick={() => onSelectCategory('all')}
              className={`px-3.5 py-1.5 rounded-full text-[13px] font-medium transition-colors whitespace-nowrap ${
                selectedCategory === 'all'
                  ? 'bg-[#123D25] text-white'
                  : 'bg-[#EFECE1] text-[#18291D] hover:bg-[#E1EBC9]'
              }`}
            >
              All Categories
            </button>
            {CATEGORIES.map((cat) => (
              <button
                key={cat.slug}
                type="button"
                onClick={() => onSelectCategory(cat.slug)}
                className={`px-3.5 py-1.5 rounded-full text-[13px] font-medium transition-colors whitespace-nowrap ${
                  selectedCategory === cat.slug
                    ? 'bg-[#123D25] text-white'
                    : 'bg-[#EFECE1] text-[#18291D] hover:bg-[#E1EBC9]'
                }`}
              >
                {cat.name}
              </button>
            ))}
          </div>

          {/* Search within catalog */}
          <div className="relative w-full sm:w-[240px]">
            <Search className="w-4 h-4 text-[#5B685E] absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
            <input
              type="search"
              value={searchQuery}
              onChange={(e) => onSearchChange(e.target.value)}
              placeholder="Filter by name..."
              className="w-full h-9 pl-9 pr-8 rounded-full bg-white border border-[#DCD6C8] text-[13px] text-[#18291D] focus:outline-none focus:border-[#17652F]"
            />
            {searchQuery && (
              <button
                type="button"
                onClick={() => onSearchChange('')}
                className="absolute right-2.5 top-1/2 -translate-y-1/2 text-[#5B685E] hover:text-[#123D25]"
                aria-label="Clear filter text"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
          </div>
        </div>

        {/* Secondary Trait Filters */}
        <div className="flex flex-wrap items-center gap-2 pt-1">
          <span className="inline-flex items-center gap-1.5 text-[12.5px] font-medium text-[#566759] mr-1">
            <SlidersHorizontal className="w-3.5 h-3.5" />
            <span>Refine:</span>
          </span>
          {(
            [
              { key: 'all', label: 'Any trait' },
              { key: 'beginner', label: 'Easy Care' },
              { key: 'air-purifying', label: 'Air Purifying' },
              { key: 'pet-friendly', label: 'Pet Friendly' },
              { key: 'under-299', label: 'Under ₹299' },
            ] as Array<{ key: QuickFilterKey; label: string }>
          ).map((f) => (
            <button
              key={f.key}
              type="button"
              onClick={() => onSelectQuickFilter(f.key)}
              className={`px-3 py-1 rounded-lg text-[12.5px] font-medium border transition-colors whitespace-nowrap ${
                quickFilter === f.key
                  ? 'bg-[#E1EBC9] border-[#B2C999] text-[#123D25]'
                  : 'bg-white border-[#E2DDD0] text-[#415245] hover:border-[#B6CAA0]'
              }`}
            >
              {f.label}
            </button>
          ))}

          {(selectedCategory !== 'all' || quickFilter !== 'all' || searchQuery.trim()) && (
            <button
              type="button"
              onClick={onResetFilters}
              className="ml-auto text-[12.5px] font-semibold text-[#17652F] hover:underline whitespace-nowrap"
            >
              Reset filters
            </button>
          )}
        </div>
      </div>

      {/* Product Grid */}
      {filteredPlants.length > 0 ? (
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4 sm:gap-5 pt-2 pb-8">
          {filteredPlants.map((plant) => (
            <ProductCard
              key={plant.id}
              plant={plant}
              isWishlisted={wishlist.includes(plant.id)}
              onToggleWishlist={onToggleWishlist}
              onAddToCart={onAddToCart}
              onOpenDetail={onOpenPlantDetail}
            />
          ))}
        </div>
      ) : (
        <div className="bg-[#F4F0E5] border border-[#E5E0D3] rounded-2xl py-16 px-6 text-center my-6">
          <h2 className="font-display text-2xl font-bold text-[#123D25]">
            No matching plants found
          </h2>
          <p className="text-[14.5px] text-[#4C5D50] mt-2 max-w-md mx-auto">
            Try clearing one of your active filters or searching for another plant variety such as Snake Plant, Peace Lily, or Tulsi.
          </p>
          <button
            type="button"
            onClick={onResetFilters}
            className="mt-6 h-11 px-6 rounded-full bg-[#123D25] hover:bg-[#17652F] text-white text-[14px] font-semibold transition-colors"
          >
            Show All Plants
          </button>
        </div>
      )}
    </div>
  );
}
