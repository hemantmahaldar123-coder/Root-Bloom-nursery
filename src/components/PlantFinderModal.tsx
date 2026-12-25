import React, { useMemo, useState } from 'react';
import { ArrowRight, ShoppingCart, X } from 'lucide-react';
import { LightRequirement, Plant } from '../types/nursery';

interface PlantFinderModalProps {
  open: boolean;
  plants: Plant[];
  onClose: () => void;
  onAddToCart: (plant: Plant) => void;
  onOpenPlantDetail: (plantId: string) => void;
}

type SpaceChoice = 'Living Room' | 'Bedroom' | 'Office Desk' | 'Sunny Balcony';

export function PlantFinderModal({
  open,
  plants,
  onClose,
  onAddToCart,
  onOpenPlantDetail,
}: PlantFinderModalProps) {
  const [space, setSpace] = useState<SpaceChoice>('Living Room');
  const [light, setLight] = useState<LightRequirement | 'Any'>('Any');
  const [beginnerOnly, setBeginnerOnly] = useState(true);

  const matches = useMemo(() => {
    return plants
      .filter((p) => {
        if (!p.spaces.includes(space)) return false;
        if (light !== 'Any' && p.light !== light) return false;
        if (beginnerOnly && !p.beginnerFriendly) return false;
        return true;
      })
      .slice(0, 4);
  }, [plants, space, light, beginnerOnly]);

  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 bg-[#122619]/45 backdrop-blur-[2px] flex items-center justify-center p-3 sm:p-6 overflow-y-auto"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-labelledby="finder-title"
    >
      <div
        className="bg-[#FAF7EF] w-full max-w-[740px] max-h-[90vh] overflow-y-auto rounded-2xl border border-[#E5E0D3] card-shadow-hover p-6 sm:p-7 relative animate-modal-in"
        onClick={(e) => e.stopPropagation()}
      >
        <button
          type="button"
          onClick={onClose}
          aria-label="Close plant finder"
          className="absolute top-4 right-4 w-8 h-8 rounded-full bg-white border border-[#E4DFD2] flex items-center justify-center text-[#18291D] hover:bg-[#123D25] hover:text-white transition-colors"
        >
          <X className="w-4 h-4" />
        </button>

        <h2
          id="finder-title"
          className="font-display font-bold text-[26px] sm:text-[30px] text-[#123D25] pr-10"
        >
          Find your ideal plant
        </h2>
        <p className="text-[14px] text-[#4C5D50] mt-1">
          Tell us where your plant will live and we will suggest varieties suited to that spot.
        </p>

        <div className="mt-6 space-y-5">
          {/* Space */}
          <div>
            <span className="text-[12.5px] font-semibold text-[#2A3F2E] block mb-2">
              1. Where will you place it?
            </span>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
              {(['Living Room', 'Bedroom', 'Office Desk', 'Sunny Balcony'] as SpaceChoice[]).map(
                (item) => (
                  <button
                    key={item}
                    type="button"
                    onClick={() => setSpace(item)}
                    className={`py-2.5 px-3 rounded-xl border text-[13px] font-medium transition-colors ${
                      space === item
                        ? 'bg-[#123D25] border-[#123D25] text-white'
                        : 'bg-white border-[#E2DDD0] text-[#18291D] hover:border-[#B6CAA0]'
                    }`}
                  >
                    {item}
                  </button>
                )
              )}
            </div>
          </div>

          {/* Light */}
          <div>
            <span className="text-[12.5px] font-semibold text-[#2A3F2E] block mb-2">
              2. How much sunlight does the spot receive?
            </span>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
              {(['Any', 'Low Light', 'Bright Indirect', 'Direct Sun'] as const).map((lvl) => (
                <button
                  key={lvl}
                  type="button"
                  onClick={() => setLight(lvl)}
                  className={`py-2.5 px-3 rounded-xl border text-[13px] font-medium transition-colors ${
                    light === lvl
                      ? 'bg-[#E1EBC9] border-[#17652F] text-[#123D25]'
                      : 'bg-white border-[#E2DDD0] text-[#18291D] hover:border-[#B6CAA0]'
                  }`}
                >
                  {lvl === 'Any' ? 'Any Light' : lvl}
                </button>
              ))}
            </div>
          </div>

          {/* Experience */}
          <label className="inline-flex items-center gap-2.5 text-[13.5px] font-medium text-[#18291D] cursor-pointer">
            <input
              type="checkbox"
              checked={beginnerOnly}
              onChange={(e) => setBeginnerOnly(e.target.checked)}
              className="w-4 h-4 accent-[#17652F] rounded"
            />
            <span>Show only easy-care, beginner-friendly plants</span>
          </label>
        </div>

        {/* Recommendations */}
        <div className="mt-7 pt-5 border-t border-[#E5E0D3]">
          <div className="flex items-center justify-between mb-3">
            <h3 className="text-[14px] font-bold text-[#123D25]">
              Recommended for your {space.toLowerCase()}
            </h3>
            <span className="text-[12.5px] text-[#5B685E] tabular-nums">
              {matches.length} {matches.length === 1 ? 'match' : 'matches'}
            </span>
          </div>

          {matches.length > 0 ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
              {matches.map((plant) => (
                <div
                  key={plant.id}
                  onClick={() => {
                    onClose();
                    onOpenPlantDetail(plant.id);
                  }}
                  className="bg-white border border-[#E7E2D5] rounded-xl p-3 flex items-center gap-3 cursor-pointer hover:border-[#B6CAA0] transition-colors card-shadow"
                >
                  <img
                    src={plant.image}
                    alt={plant.name}
                    referrerPolicy="no-referrer"
                    className="w-16 h-16 rounded-lg object-cover bg-[#E8EEDB] shrink-0"
                  />
                  <div className="flex-1 min-w-0">
                    <div className="text-[14px] font-bold text-[#18291D] truncate">
                      {plant.name}
                    </div>
                    <div className="text-[12px] text-[#5B685E]">
                      {plant.light} · ₹{plant.price}
                    </div>
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onAddToCart(plant);
                      }}
                      className="mt-1.5 inline-flex items-center gap-1 text-[12px] font-semibold text-[#17652F] hover:underline"
                    >
                      <ShoppingCart className="w-3.5 h-3.5" />
                      <span>Add to Cart</span>
                    </button>
                  </div>
                  <ArrowRight className="w-4 h-4 text-[#78827A] shrink-0" />
                </div>
              ))}
            </div>
          ) : (
            <div className="bg-[#F4F0E5] rounded-xl p-5 text-center text-[13.5px] text-[#4C5D50]">
              No exact match for that sunlight combination. Try switching sunlight to &ldquo;Any Light&rdquo; or unchecking easy-care only.
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
