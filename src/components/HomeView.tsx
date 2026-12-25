import React, { useState } from 'react';
import { ArrowRight, Droplet, Home, Leaf, Sprout } from 'lucide-react';
import { CATEGORIES } from '../data/nurseryData';
import { CategorySlug, Plant } from '../types/nursery';
import {
  CategoryIcon,
  HeroGreenUnderline,
  LeafSprig,
  SubtleBrushUnderline,
  TrustBookIcon,
  TrustSproutIcon,
  TrustTruckIcon,
} from './BotanicalIcons';
import { ProductCard } from './ProductCard';

interface HomeViewProps {
  plants: Plant[];
  wishlist: string[];
  onExploreAll: () => void;
  onOpenFinder: () => void;
  onSelectCategory: (slug: CategorySlug) => void;
  onOpenBeginner: () => void;
  onToggleWishlist: (plantId: string) => void;
  onAddToCart: (plant: Plant) => void;
  onOpenPlantDetail: (plantId: string) => void;
}

export function HomeView({
  plants,
  wishlist,
  onExploreAll,
  onOpenFinder,
  onSelectCategory,
  onOpenBeginner,
  onToggleWishlist,
  onAddToCart,
  onOpenPlantDetail,
}: HomeViewProps) {
  const [heroImgFailed, setHeroImgFailed] = useState(false);
  const featuredPlants = plants.filter((p) => p.featured).slice(0, 4);

  return (
    <div>
      {/* HERO SECTION — Split layout matching reference */}
      <section className="relative bg-[#FAF7EF] overflow-x-clip">
        <div className="max-w-[1200px] mx-auto relative">
          <div className="grid grid-cols-1 lg:grid-cols-12 items-stretch lg:min-h-[372px]">
            {/* Left Copy Column (~45%) */}
            <div className="relative z-10 lg:col-span-5 px-4 sm:px-6 lg:pl-8 lg:pr-4 pt-10 pb-8 lg:py-11 flex flex-col justify-center">
              <div className="flex items-center gap-3 mb-4">
                <span className="text-[10.5px] sm:text-[11px] font-semibold tracking-[0.14em] uppercase text-[#2A3F2E]">
                  Plant Nursery Management System
                </span>
                <span className="w-8 h-[1.5px] bg-[#78AE54]" aria-hidden="true" />
              </div>

              <h1 className="font-display font-bold text-[#123D25] text-[clamp(2.35rem,4.3vw,3.35rem)] leading-[1.06] tracking-[-0.025em]">
                Bring a little more
                <span className="block mt-0.5">
                  <span className="relative inline-block italic font-bold text-[#2D7A32] pr-1.5 mr-2">
                    green
                    <HeroGreenUnderline className="absolute left-0 -bottom-1 w-full h-[10px]" />
                  </span>
                  <span>home.</span>
                </span>
              </h1>

              <p className="mt-5 text-[15px] sm:text-[15.5px] leading-[1.58] text-[#354639] max-w-[380px]">
                Discover a wide range of healthy, high-quality plants for every
                space — home, office or garden.
              </p>

              <div className="mt-7 flex flex-wrap items-center gap-6">
                <button
                  type="button"
                  onClick={onExploreAll}
                  className="h-[46px] px-6 rounded-full bg-[#123D25] hover:bg-[#17652F] text-white text-[14.5px] font-semibold inline-flex items-center gap-2 transition-colors shadow-sm focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#17652F] focus-visible:ring-offset-2 focus-visible:ring-offset-[#FAF7EF] whitespace-nowrap"
                >
                  <Leaf className="w-4 h-4 text-[#A9D18E]" strokeWidth={1.9} />
                  <span>Explore Plants</span>
                  <ArrowRight className="w-4 h-4" strokeWidth={2} />
                </button>

                <button
                  type="button"
                  onClick={onOpenFinder}
                  className="relative inline-flex flex-col items-start text-[14.5px] font-semibold text-[#18291D] hover:text-[#17652F] transition-colors pb-1 focus-visible:outline-none whitespace-nowrap"
                >
                  <span>Find your plant</span>
                  <SubtleBrushUnderline className="w-full h-[6px] mt-0.5" />
                </button>
              </div>
            </div>

            {/* Right Botanical Photography Column (~55%) */}
            <div className="relative lg:col-span-7 h-[280px] sm:h-[340px] lg:h-auto lg:min-h-[372px] lg:-ml-16">
              {!heroImgFailed ? (
                <img
                  src="/assets/nursery/hero.jpg"
                  alt="Sunlit indoor botanical nursery with monstera, hanging vines, wooden plant shelves, and ceramic pots"
                  referrerPolicy="no-referrer"
                  onError={() => setHeroImgFailed(true)}
                  className="w-full h-full object-cover object-right lg:object-center"
                />
              ) : (
                <div className="w-full h-full bg-gradient-to-br from-[#DCE8CC] via-[#BBD1A3] to-[#8FB072] flex items-center justify-center p-8 text-center">
                  <span className="font-display text-2xl text-[#123D25]">
                    Sunlit Botanical Nursery
                  </span>
                </div>
              )}

              {/* Smooth organic ivory curve blending photo into left hero column on desktop */}
              <svg
                viewBox="0 0 180 400"
                preserveAspectRatio="none"
                aria-hidden="true"
                className="hidden lg:block pointer-events-none absolute inset-y-0 left-0 h-full w-[125px] text-[#FAF7EF]"
              >
                <path
                  d="M0,0 L122,0 C74,105 56,245 14,400 L0,400 Z"
                  fill="currentColor"
                />
              </svg>
            </div>
          </div>

          {/* Left decorative botanical sprig peeking at hero base */}
          <img
            src="/assets/nursery/leaf-left.png"
            alt=""
            aria-hidden="true"
            className="hidden xl:block pointer-events-none select-none absolute -left-8 bottom-[-38px] w-[78px] h-auto z-20"
          />
        </div>

        {/* TRUST / SERVICE HIGHLIGHT STRIP */}
        <div className="relative z-20 max-w-[1140px] mx-auto px-4 sm:px-6 lg:px-8 -mt-5 lg:-mt-7">
          <div className="bg-[#F4F0E5] border border-[#E7E2D5] rounded-[14px] strip-shadow px-4 py-4 sm:px-6 sm:py-5 grid grid-cols-1 md:grid-cols-3 gap-5 md:gap-0 items-center">
            <div className="flex items-center justify-start md:justify-center gap-3.5 md:px-6">
              <TrustSproutIcon className="w-9 h-9 shrink-0" />
              <div>
                <h2 className="text-[14.5px] font-bold text-[#18291D] leading-snug">
                  Carefully nurtured
                </h2>
                <p className="text-[12.5px] text-[#4C5D50] mt-0.5">
                  Healthy, garden-fresh plants
                </p>
              </div>
            </div>

            <div className="flex items-center justify-start md:justify-center gap-3.5 md:px-6 md:border-x md:border-[#DFDACE]">
              <TrustTruckIcon className="w-10 h-9 shrink-0" />
              <div>
                <h2 className="text-[14.5px] font-bold text-[#18291D] leading-snug">
                  Secure delivery
                </h2>
                <p className="text-[12.5px] text-[#4C5D50] mt-0.5">
                  Safe packaging to your doorstep
                </p>
              </div>
            </div>

            <div className="flex items-center justify-start md:justify-center gap-3.5 md:px-6">
              <TrustBookIcon className="w-9 h-9 shrink-0" />
              <div>
                <h2 className="text-[14.5px] font-bold text-[#18291D] leading-snug">
                  Plant care guidance
                </h2>
                <p className="text-[12.5px] text-[#4C5D50] mt-0.5">
                  Simple care tips for lasting greenery
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* CATEGORY SECTION — "Find plants for your space" */}
      <section
        id="categories"
        className="max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-8 pt-10 sm:pt-12 pb-6 sm:pb-8"
      >
        <div className="flex items-center justify-center gap-2.5 sm:gap-3 mb-7">
          <LeafSprig className="w-7 h-7 sm:w-8 sm:h-8 shrink-0" />
          <h2 className="font-display font-bold text-[clamp(1.65rem,2.6vw,2.15rem)] text-[#123D25] tracking-[-0.02em] text-center">
            Find plants for your space
          </h2>
          <LeafSprig className="w-7 h-7 sm:w-8 sm:h-8 shrink-0" flip />
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3.5 sm:gap-4">
          {CATEGORIES.map((category) => (
            <button
              key={category.slug}
              type="button"
              onClick={() => onSelectCategory(category.slug)}
              className="group rounded-[14px] overflow-hidden bg-[#E8EEDB] border border-[#DFE6CE] hover:border-[#B6CAA0] hover:-translate-y-0.5 card-shadow hover:card-shadow-hover transition-all duration-200 text-left flex flex-col focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#17652F]"
            >
              <div className="relative aspect-[5/3] w-full overflow-hidden bg-[#DCE4CE]">
                <img
                  src={category.image}
                  alt={category.name}
                  referrerPolicy="no-referrer"
                  className="w-full h-full object-cover object-center transition-transform duration-300 group-hover:scale-105"
                />
              </div>
              <div className="px-2.5 py-3 flex items-center justify-center gap-2 bg-[#E8EEDB] group-hover:bg-[#E1EBC9] transition-colors mt-auto">
                <CategoryIcon slug={category.slug} className="w-[18px] h-[18px] shrink-0" />
                <span className="text-[13px] sm:text-[13.5px] font-bold text-[#18291D] whitespace-nowrap truncate">
                  {category.name}
                </span>
              </div>
            </button>
          ))}
        </div>
      </section>

      {/* FEATURED PRODUCTS SECTION — "The nursery favourites" */}
      <section
        id="favourites"
        className="max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-8 pt-6 sm:pt-8 pb-8 sm:pb-10"
      >
        <div className="flex items-end justify-between gap-4 mb-5">
          <div className="flex items-center gap-2.5">
            <LeafSprig className="w-7 h-7 sm:w-8 sm:h-8 shrink-0" />
            <h2 className="font-display font-bold text-[clamp(1.55rem,2.4vw,2rem)] text-[#123D25] tracking-[-0.02em]">
              The nursery favourites
            </h2>
          </div>

          <button
            type="button"
            onClick={onExploreAll}
            className="inline-flex items-center gap-1.5 text-[13.5px] sm:text-[14px] font-bold text-[#18291D] hover:text-[#17652F] transition-colors whitespace-nowrap shrink-0 pb-1"
          >
            <span>View All Plants</span>
            <ArrowRight className="w-4 h-4" strokeWidth={2} />
          </button>
        </div>

        <div className="grid grid-cols-2 lg:grid-cols-4 gap-3.5 sm:gap-5">
          {featuredPlants.map((plant) => (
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
      </section>

      {/* BEGINNER-FRIENDLY PROMOTIONAL BANNER */}
      <section className="relative max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-8 pt-2 pb-12 sm:pb-14">
        <div
          role="button"
          tabIndex={0}
          onClick={onOpenBeginner}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              onOpenBeginner();
            }
          }}
          className="relative rounded-[16px] bg-[#F4F0E5] border border-[#E7E1D3] overflow-hidden cursor-pointer group hover:border-[#C5D3B3] transition-colors strip-shadow"
        >
          <div className="flex flex-col md:flex-row items-center justify-between gap-6 md:gap-4 min-h-[128px]">
            {/* Left Plant Arrangement */}
            <div className="w-full md:w-[250px] lg:w-[280px] h-[120px] md:h-[132px] shrink-0 relative overflow-hidden">
              <img
                src="/assets/nursery/banner-plants.png"
                alt="Easy-care indoor potted plants arrangement"
                referrerPolicy="no-referrer"
                className="w-full h-full object-cover object-left transition-transform duration-300 group-hover:scale-[1.03]"
              />
            </div>

            {/* Center Text */}
            <div className="px-6 md:px-2 lg:px-4 text-center md:text-left shrink-0">
              <h3 className="font-display font-bold text-[26px] sm:text-[30px] leading-[1.1] text-[#123D25] tracking-[-0.02em]">
                New to plants?
              </h3>
              <p className="relative inline-block text-[16px] sm:text-[18px] font-medium text-[#18291D] mt-1">
                Start with easy-care favourites.
                <SubtleBrushUnderline className="absolute left-0 -bottom-1.5 w-[108px] h-[7px]" />
              </p>
            </div>

            {/* Right Three Benefits */}
            <div className="w-full md:w-auto px-5 pb-6 md:py-4 md:pr-8 lg:pr-12 grid grid-cols-3 gap-2 md:gap-0 items-center">
              <div className="flex flex-col items-center text-center px-2 sm:px-5">
                <Sprout className="w-6 h-6 text-[#17652F] mb-1.5" strokeWidth={1.7} />
                <span className="text-[12px] sm:text-[12.5px] font-medium text-[#18291D] whitespace-nowrap">
                  Easy to grow
                </span>
              </div>

              <div className="flex flex-col items-center text-center px-2 sm:px-5 border-x border-[#DFDACE]">
                <Droplet className="w-6 h-6 text-[#17652F] mb-1.5" strokeWidth={1.7} />
                <span className="text-[12px] sm:text-[12.5px] font-medium text-[#18291D] whitespace-nowrap">
                  Low maintenance
                </span>
              </div>

              <div className="flex flex-col items-center text-center px-2 sm:px-5">
                <Home className="w-6 h-6 text-[#17652F] mb-1.5" strokeWidth={1.7} />
                <span className="text-[12px] sm:text-[12.5px] font-medium text-[#18291D] leading-tight">
                  Perfect for home &amp; office
                </span>
              </div>
            </div>
          </div>
        </div>

        {/* Decorative bottom-right leaf accent */}
        <img
          src="/assets/nursery/leaf-right.png"
          alt=""
          aria-hidden="true"
          className="hidden xl:block pointer-events-none select-none absolute right-[-6px] bottom-[44px] w-[96px] h-auto z-20"
        />
      </section>
    </div>
  );
}
