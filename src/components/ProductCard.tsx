import React, { useState } from 'react';
import { Check, Heart, ShoppingCart, Star } from 'lucide-react';
import { Plant } from '../types/nursery';

interface ProductCardProps {
  plant: Plant;
  isWishlisted: boolean;
  onToggleWishlist: (plantId: string) => void;
  onAddToCart: (plant: Plant) => void;
  onOpenDetail: (plantId: string) => void;
}

export function ProductCard({
  plant,
  isWishlisted,
  onToggleWishlist,
  onAddToCart,
  onOpenDetail,
}: ProductCardProps) {
  const [imgError, setImgError] = useState(false);
  const [justAdded, setJustAdded] = useState(false);

  const handleAdd = (e: React.MouseEvent) => {
    e.stopPropagation();
    onAddToCart(plant);
    setJustAdded(true);
    window.setTimeout(() => setJustAdded(false), 1200);
  };

  const handleWish = (e: React.MouseEvent) => {
    e.stopPropagation();
    onToggleWishlist(plant.id);
  };

  const fullStars = plant.rating !== null ? Math.floor(plant.rating) : 0;
  const hasHalf = plant.rating !== null && plant.rating - fullStars >= 0.35;

  return (
    <article
      onClick={() => onOpenDetail(plant.id)}
      className="group bg-white rounded-[14px] border border-[#EDE8DC] card-shadow hover:card-shadow-hover hover:-translate-y-0.5 transition-all duration-200 overflow-hidden flex flex-col cursor-pointer"
    >
      {/* Image container */}
      <div className="relative aspect-[4/3] w-full overflow-hidden bg-[#ECE7DA]">
        {!imgError ? (
          <img
            src={plant.image}
            alt={plant.name}
            referrerPolicy="no-referrer"
            onError={() => setImgError(true)}
            className="w-full h-full object-cover object-center transition-transform duration-300 group-hover:scale-[1.04]"
          />
        ) : (
          <div
            className={`w-full h-full bg-gradient-to-br ${plant.fallbackTone} flex flex-col items-center justify-center p-4 text-center`}
          >
            <span className="font-display text-lg font-semibold text-[#123D25]">
              {plant.name}
            </span>
            <span className="text-xs text-[#4C5D50] mt-1">{plant.categoryLabel}</span>
          </div>
        )}

        {/* Wishlist Heart */}
        <button
          type="button"
          onClick={handleWish}
          aria-label={
            isWishlisted ? `Remove ${plant.name} from wishlist` : `Save ${plant.name} to wishlist`
          }
          aria-pressed={isWishlisted}
          className="absolute top-2.5 right-2.5 w-8 h-8 rounded-full bg-white/95 backdrop-blur-[2px] flex items-center justify-center shadow-sm border border-black/5 hover:scale-105 active:scale-95 transition-transform focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#17652F]"
        >
          <Heart
            className={`w-[16px] h-[16px] transition-colors ${
              isWishlisted
                ? 'fill-[#D94336] text-[#D94336]'
                : 'text-[#18291D] group-hover:text-[#123D25]'
            }`}
            strokeWidth={1.85}
          />
        </button>
      </div>

      {/* Content */}
      <div className="p-3.5 sm:p-4 flex flex-col flex-1 justify-between gap-2.5">
        <div>
          <h3 className="text-[15px] sm:text-[16px] font-bold text-[#18291D] leading-snug group-hover:text-[#123D25] transition-colors truncate">
            {plant.name}
          </h3>

          {/* Rating row shown only when actual reviews exist */}
          {plant.rating !== null && plant.reviewCount > 0 ? (
            <div className="flex items-center gap-1 mt-1" aria-label={`Rated ${plant.rating} out of 5 from ${plant.reviewCount} reviews`}>
              <div className="flex items-center gap-[1.5px]">
                {[1, 2, 3, 4, 5].map((starIndex) => {
                  const isFilled = starIndex <= fullStars;
                  const isPartial = !isFilled && hasHalf && starIndex === fullStars + 1;
                  return (
                    <Star
                      key={starIndex}
                      className={`w-3.5 h-3.5 ${
                        isFilled
                          ? 'fill-[#F2B705] text-[#F2B705]'
                          : isPartial
                          ? 'fill-[#F2B705]/60 text-[#F2B705]'
                          : 'fill-[#E7E3D7] text-[#E7E3D7]'
                      }`}
                    />
                  );
                })}
              </div>
              <span className="text-[12px] text-[#4C5D50] font-medium tabular-nums ml-0.5">
                {plant.rating.toFixed(1)} ({plant.reviewCount})
              </span>
            </div>
          ) : (
            <p className="text-[12px] text-[#5B685E] mt-1">{plant.light}</p>
          )}
        </div>

        {/* Baseline row: Price + Add to Cart */}
        <div className="flex items-center justify-between gap-2 pt-0.5 mt-auto">
          <span className="text-[18px] sm:text-[20px] font-bold text-[#18291D] tabular-nums tracking-[-0.02em] whitespace-nowrap">
            ₹{plant.price}
          </span>

          <button
            type="button"
            onClick={handleAdd}
            className={`h-[34px] px-2.5 sm:px-3.5 rounded-[8px] text-[12px] sm:text-[12.5px] font-semibold flex items-center gap-1.5 transition-all duration-150 whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#17652F] ${
              justAdded
                ? 'bg-[#123D25] text-white'
                : 'bg-[#17652F] hover:bg-[#123D25] text-white active:scale-[0.97]'
            }`}
          >
            {justAdded ? (
              <>
                <Check className="w-3.5 h-3.5" strokeWidth={2.5} />
                <span>Added</span>
              </>
            ) : (
              <>
                <ShoppingCart className="w-3.5 h-3.5" strokeWidth={1.9} />
                <span>Add to Cart</span>
              </>
            )}
          </button>
        </div>
      </div>
    </article>
  );
}
