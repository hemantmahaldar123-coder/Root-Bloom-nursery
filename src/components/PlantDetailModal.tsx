import React, { useEffect, useState } from 'react';
import {
  Check,
  Droplets,
  Heart,
  Leaf,
  Ruler,
  ShoppingCart,
  Star,
  Sun,
  X,
} from 'lucide-react';
import { POT_SIZE_UPCHARGE } from '../data/nurseryData';
import { Plant, PlantReview, PotSize } from '../types/nursery';

interface PlantDetailModalProps {
  plant: Plant | null;
  isWishlisted: boolean;
  onClose: () => void;
  onToggleWishlist: (plantId: string) => void;
  onAddToCart: (plant: Plant, potSize: PotSize) => void;
  onSubmitReview: (plantId: string, review: Omit<PlantReview, 'id' | 'date'>) => void;
}

const POT_OPTIONS: PotSize[] = ['4" Ceramic', '6" Terracotta', '8" Self-Watering'];

export function PlantDetailModal({
  plant,
  isWishlisted,
  onClose,
  onToggleWishlist,
  onAddToCart,
  onSubmitReview,
}: PlantDetailModalProps) {
  const [selectedPot, setSelectedPot] = useState<PotSize>('4" Ceramic');
  const [added, setAdded] = useState(false);
  const [reviewOpen, setReviewOpen] = useState(false);
  const [author, setAuthor] = useState('');
  const [city, setCity] = useState('');
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');

  useEffect(() => {
    setSelectedPot('4" Ceramic');
    setAdded(false);
    setReviewOpen(false);
    setAuthor('');
    setCity('');
    setRating(5);
    setComment('');
  }, [plant?.id]);

  useEffect(() => {
    if (!plant) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [plant, onClose]);

  if (!plant) return null;

  const unitPrice = plant.price + POT_SIZE_UPCHARGE[selectedPot];

  const handleAdd = () => {
    onAddToCart(plant, selectedPot);
    setAdded(true);
    window.setTimeout(() => setAdded(false), 1200);
  };

  const handleReviewSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!author.trim() || !comment.trim()) return;
    onSubmitReview(plant.id, {
      author: author.trim(),
      city: city.trim() || 'India',
      rating,
      comment: comment.trim(),
    });
    setAuthor('');
    setCity('');
    setRating(5);
    setComment('');
    setReviewOpen(false);
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-[#122619]/45 backdrop-blur-[2px] flex items-center justify-center p-3 sm:p-6 overflow-y-auto"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-labelledby="pdp-title"
    >
      <div
        className="bg-[#FAF7EF] w-full max-w-[920px] max-h-[92vh] rounded-2xl overflow-y-auto card-shadow-hover border border-[#E5E0D3] animate-modal-in relative"
        onClick={(e) => e.stopPropagation()}
      >
        <button
          type="button"
          onClick={onClose}
          aria-label="Close plant details"
          className="absolute top-3.5 right-3.5 z-10 w-9 h-9 rounded-full bg-white/95 border border-[#E4DFD2] flex items-center justify-center text-[#18291D] hover:bg-[#123D25] hover:text-white transition-colors"
        >
          <X className="w-4 h-4" />
        </button>

        <div className="grid grid-cols-1 md:grid-cols-12">
          {/* Left Gallery */}
          <div className="md:col-span-5 bg-[#EFEBE0] relative min-h-[260px] md:min-h-full">
            <img
              src={plant.image}
              alt={plant.name}
              referrerPolicy="no-referrer"
              className="w-full h-full object-cover object-center"
            />
          </div>

          {/* Right Contiguous Purchase Module */}
          <div className="md:col-span-7 p-6 sm:p-7 flex flex-col gap-5">
            <div>
              <div className="flex items-center gap-2 text-[12px] font-medium text-[#4C5D50]">
                <span>{plant.categoryLabel}</span>
                <span aria-hidden="true">·</span>
                <span className="italic">{plant.botanicalName}</span>
              </div>

              <h2
                id="pdp-title"
                className="font-display font-bold text-[28px] sm:text-[32px] leading-tight text-[#123D25] mt-1"
              >
                {plant.name}
              </h2>

              <div className="flex flex-wrap items-center gap-4 mt-2">
                {plant.rating !== null && plant.reviewCount > 0 && (
                  <div className="flex items-center gap-1.5">
                    <Star className="w-4 h-4 fill-[#F2B705] text-[#F2B705]" />
                    <span className="text-[14px] font-bold text-[#18291D] tabular-nums">
                      {plant.rating.toFixed(1)}
                    </span>
                    <span className="text-[13px] text-[#5B685E] tabular-nums">
                      ({plant.reviewCount} reviews)
                    </span>
                  </div>
                )}
                <span className="text-[13px] text-[#17652F] font-medium tabular-nums">
                  {plant.stockCount} healthy plants in stock
                </span>
              </div>
            </div>

            <p className="text-[14.5px] leading-relaxed text-[#354639]">
              {plant.description}
            </p>

            {/* Quick specs row */}
            <div className="grid grid-cols-3 gap-3 bg-[#F4F0E5] border border-[#E5E0D3] rounded-xl p-3.5 text-[12.5px]">
              <div className="flex flex-col gap-1">
                <span className="text-[#566759] inline-flex items-center gap-1">
                  <Sun className="w-3.5 h-3.5 text-[#78AE54]" /> Light
                </span>
                <span className="font-semibold text-[#18291D]">{plant.light}</span>
              </div>
              <div className="flex flex-col gap-1 border-x border-[#DFDACE] px-3">
                <span className="text-[#566759] inline-flex items-center gap-1">
                  <Droplets className="w-3.5 h-3.5 text-[#17652F]" /> Watering
                </span>
                <span className="font-semibold text-[#18291D] tabular-nums">
                  {plant.watering}
                </span>
              </div>
              <div className="flex flex-col gap-1 pl-1">
                <span className="text-[#566759] inline-flex items-center gap-1">
                  <Ruler className="w-3.5 h-3.5 text-[#17652F]" /> Height
                </span>
                <span className="font-semibold text-[#18291D] tabular-nums">
                  {plant.heightCm}
                </span>
              </div>
            </div>

            {/* Pot Size Selector */}
            <div>
              <span className="text-[12.5px] font-semibold text-[#2A3F2E] block mb-2">
                Select Planter Size
              </span>
              <div className="grid grid-cols-3 gap-2">
                {POT_OPTIONS.map((pot) => {
                  const active = selectedPot === pot;
                  const extra = POT_SIZE_UPCHARGE[pot];
                  return (
                    <button
                      key={pot}
                      type="button"
                      onClick={() => setSelectedPot(pot)}
                      className={`px-3 py-2.5 rounded-xl border text-left transition-colors ${
                        active
                          ? 'bg-[#E1EBC9] border-[#17652F] text-[#123D25]'
                          : 'bg-white border-[#E2DDD0] text-[#18291D] hover:border-[#B6CAA0]'
                      }`}
                    >
                      <div className="text-[12.5px] font-semibold leading-tight">{pot}</div>
                      <div className="text-[11.5px] text-[#4C5D50] mt-0.5 tabular-nums">
                        {extra === 0 ? 'Included' : `+₹${extra}`}
                      </div>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Price + Actions */}
            <div className="flex flex-wrap items-center gap-3 pt-1">
              <div className="mr-auto">
                <span className="text-[11.5px] text-[#566759] block">Total price</span>
                <span className="text-[28px] font-bold text-[#123D25] tabular-nums leading-none">
                  ₹{unitPrice}
                </span>
              </div>

              <button
                type="button"
                onClick={() => onToggleWishlist(plant.id)}
                aria-label="Save to wishlist"
                className={`h-11 w-11 rounded-xl border flex items-center justify-center transition-colors ${
                  isWishlisted
                    ? 'bg-[#FDECEA] border-[#F2B8B5] text-[#D94336]'
                    : 'bg-white border-[#DCD6C8] text-[#18291D] hover:border-[#17652F]'
                }`}
              >
                <Heart
                  className={`w-5 h-5 ${isWishlisted ? 'fill-[#D94336]' : ''}`}
                />
              </button>

              <button
                type="button"
                onClick={handleAdd}
                className="h-11 px-6 rounded-xl bg-[#123D25] hover:bg-[#17652F] text-white text-[14px] font-semibold inline-flex items-center gap-2 transition-colors whitespace-nowrap"
              >
                {added ? (
                  <>
                    <Check className="w-4 h-4" />
                    <span>Added to Cart</span>
                  </>
                ) : (
                  <>
                    <ShoppingCart className="w-4 h-4" />
                    <span>Add to Cart</span>
                  </>
                )}
              </button>
            </div>

            {/* Care Tips */}
            <div className="border-t border-[#E5E0D3] pt-4">
              <h3 className="text-[13.5px] font-bold text-[#123D25] mb-2">
                Simple Care Tips
              </h3>
              <ul className="space-y-1.5 text-[13px] text-[#425345]">
                {plant.careTips.map((tip) => (
                  <li key={tip} className="flex items-start gap-2">
                    <Leaf className="w-3.5 h-3.5 text-[#6BA147] shrink-0 mt-0.5" />
                    <span>{tip}</span>
                  </li>
                ))}
              </ul>
            </div>

            {/* Reviews Section */}
            <div className="border-t border-[#E5E0D3] pt-4">
              <div className="flex items-center justify-between gap-2 mb-3">
                <h3 className="text-[13.5px] font-bold text-[#123D25]">
                  Customer Reviews ({plant.reviews.length} featured)
                </h3>
                <button
                  type="button"
                  onClick={() => setReviewOpen((o) => !o)}
                  className="text-[12.5px] font-semibold text-[#17652F] hover:underline"
                >
                  {reviewOpen ? 'Cancel' : 'Write a review'}
                </button>
              </div>

              {reviewOpen && (
                <form
                  onSubmit={handleReviewSubmit}
                  className="bg-white border border-[#E4DFD2] rounded-xl p-4 mb-4 space-y-3"
                >
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <input
                      type="text"
                      required
                      value={author}
                      onChange={(e) => setAuthor(e.target.value)}
                      placeholder="Your name"
                      className="h-9 px-3 rounded-lg border border-[#DCD6C8] text-[13px] focus:outline-none focus:border-[#17652F]"
                    />
                    <input
                      type="text"
                      value={city}
                      onChange={(e) => setCity(e.target.value)}
                      placeholder="City (optional)"
                      className="h-9 px-3 rounded-lg border border-[#DCD6C8] text-[13px] focus:outline-none focus:border-[#17652F]"
                    />
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="text-[12.5px] text-[#4C5D50]">Rating:</span>
                    {[1, 2, 3, 4, 5].map((num) => (
                      <button
                        key={num}
                        type="button"
                        onClick={() => setRating(num)}
                        aria-label={`Rate ${num} stars`}
                      >
                        <Star
                          className={`w-4 h-4 ${
                            num <= rating
                              ? 'fill-[#F2B705] text-[#F2B705]'
                              : 'text-[#D6D1C4]'
                          }`}
                        />
                      </button>
                    ))}
                  </div>
                  <textarea
                    required
                    rows={2}
                    value={comment}
                    onChange={(e) => setComment(e.target.value)}
                    placeholder="Share how this plant arrived and settled in your space..."
                    className="w-full p-3 rounded-lg border border-[#DCD6C8] text-[13px] focus:outline-none focus:border-[#17652F]"
                  />
                  <button
                    type="submit"
                    className="h-9 px-4 rounded-lg bg-[#17652F] hover:bg-[#123D25] text-white text-[13px] font-semibold transition-colors"
                  >
                    Submit Review
                  </button>
                </form>
              )}

              {plant.reviews.length > 0 ? (
                <div className="space-y-3">
                  {plant.reviews.map((rev) => (
                    <div
                      key={rev.id}
                      className="bg-white border border-[#EBE6DA] rounded-xl p-3.5"
                    >
                      <div className="flex items-center justify-between gap-2 text-[12.5px]">
                        <span className="font-semibold text-[#18291D]">
                          {rev.author} <span className="font-normal text-[#607063]">· {rev.city}</span>
                        </span>
                        <span className="text-[#6B766E] tabular-nums">{rev.date}</span>
                      </div>
                      <div className="flex items-center gap-0.5 mt-1">
                        {[1, 2, 3, 4, 5].map((s) => (
                          <Star
                            key={s}
                            className={`w-3 h-3 ${
                              s <= rev.rating
                                ? 'fill-[#F2B705] text-[#F2B705]'
                                : 'text-[#DFDCD3]'
                            }`}
                          />
                        ))}
                      </div>
                      <p className="text-[13px] text-[#3E4F41] mt-1.5 leading-relaxed">
                        {rev.comment}
                      </p>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-[13px] text-[#5B685E]">
                  No reviews yet — be the first to share how this plant grows in your home.
                </p>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
