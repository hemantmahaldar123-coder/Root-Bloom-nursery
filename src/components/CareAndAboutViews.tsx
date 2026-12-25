import React from 'react';
import { ArrowLeft, ArrowRight, Droplets, Leaf, MapPin, Phone, Mail, Sun } from 'lucide-react';
import { CARE_GUIDES } from '../data/nurseryData';
import { Plant } from '../types/nursery';
import { LeafSprig } from './BotanicalIcons';

interface CareViewProps {
  plants: Plant[];
  onBackHome: () => void;
  onOpenPlantDetail: (plantId: string) => void;
  onExploreShop: () => void;
}

export function PlantCareView({
  plants,
  onBackHome,
  onOpenPlantDetail,
  onExploreShop,
}: CareViewProps) {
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

      <div className="pb-8 border-b border-[#E5E0D3] max-w-2xl">
        <div className="flex items-center gap-2.5">
          <LeafSprig className="w-7 h-7 shrink-0" />
          <h1 className="font-display font-bold text-[clamp(1.85rem,3vw,2.5rem)] text-[#123D25] tracking-[-0.02em]">
            Plant Care Guide
          </h1>
        </div>
        <p className="text-[15px] leading-relaxed text-[#425345] mt-3">
          Practical, season-aware guidance written by our nursery growers for bright balconies, warm summers, and calm Indian interiors.
        </p>
      </div>

      {/* Four core care pillars */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6 py-8">
        {CARE_GUIDES.map((guide, index) => (
          <section
            key={guide.title}
            className="bg-[#F4F0E5] border border-[#E5E0D3] rounded-2xl p-6"
          >
            <div className="flex items-baseline gap-2.5">
              <span className="font-display text-lg font-bold text-[#17652F] tabular-nums">
                0{index + 1}.
              </span>
              <h2 className="font-display font-bold text-[22px] text-[#123D25]">
                {guide.title}
              </h2>
            </div>
            <p className="text-[14.5px] font-medium text-[#2A3F2E] mt-2">
              {guide.summary}
            </p>
            <ul className="mt-4 space-y-2.5 text-[14px] leading-relaxed text-[#425345]">
              {guide.details.map((tip) => (
                <li key={tip} className="flex items-start gap-2.5">
                  <Leaf className="w-4 h-4 text-[#6BA147] shrink-0 mt-1" />
                  <span>{tip}</span>
                </li>
              ))}
            </ul>
          </section>
        ))}
      </div>

      {/* Quick Reference Care Table */}
      <div className="bg-white border border-[#E6E1D4] rounded-2xl overflow-hidden card-shadow mt-2 mb-10">
        <div className="px-6 py-5 border-b border-[#ECE7DB] flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="font-display font-bold text-[22px] text-[#123D25]">
              Quick Care Reference
            </h2>
            <p className="text-[13.5px] text-[#566759] mt-0.5">
              Click any plant name to view full pot sizes and detailed notes.
            </p>
          </div>
          <button
            type="button"
            onClick={onExploreShop}
            className="inline-flex items-center gap-1.5 text-[13.5px] font-semibold text-[#17652F] hover:underline"
          >
            <span>Browse all plants</span>
            <ArrowRight className="w-4 h-4" />
          </button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse min-w-[640px]">
            <thead>
              <tr className="bg-[#F7F4EC] text-[12px] font-semibold uppercase tracking-[0.06em] text-[#4C5D50] border-b border-[#E8E3D6]">
                <th className="py-3 px-6">Plant</th>
                <th className="py-3 px-4">Light</th>
                <th className="py-3 px-4">Watering</th>
                <th className="py-3 px-4">Difficulty</th>
                <th className="py-3 px-6 text-right">Height</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE1] text-[14px]">
              {plants.map((plant) => (
                <tr
                  key={plant.id}
                  onClick={() => onOpenPlantDetail(plant.id)}
                  className="hover:bg-[#F9F7F1] transition-colors cursor-pointer"
                >
                  <td className="py-3.5 px-6">
                    <div className="flex items-center gap-3">
                      <img
                        src={plant.image}
                        alt={plant.name}
                        referrerPolicy="no-referrer"
                        className="w-10 h-10 rounded-lg object-cover bg-[#E8EEDB] shrink-0"
                      />
                      <div>
                        <div className="font-semibold text-[#18291D]">{plant.name}</div>
                        <div className="text-[12px] text-[#5B685E] italic">
                          {plant.botanicalName}
                        </div>
                      </div>
                    </div>
                  </td>
                  <td className="py-3.5 px-4 text-[#2F4133]">
                    <span className="inline-flex items-center gap-1.5">
                      <Sun className="w-3.5 h-3.5 text-[#78AE54]" />
                      {plant.light}
                    </span>
                  </td>
                  <td className="py-3.5 px-4 text-[#2F4133]">
                    <span className="inline-flex items-center gap-1.5 tabular-nums">
                      <Droplets className="w-3.5 h-3.5 text-[#17652F]" />
                      {plant.watering}
                    </span>
                  </td>
                  <td className="py-3.5 px-4 text-[#2F4133]">{plant.difficulty}</td>
                  <td className="py-3.5 px-6 text-right text-[#4C5D50] tabular-nums">
                    {plant.heightCm}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

interface AboutViewProps {
  onBackHome: () => void;
  onExploreShop: () => void;
}

export function AboutView({ onBackHome, onExploreShop }: AboutViewProps) {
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

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-12 items-center pb-12 border-b border-[#E5E0D3]">
        <div className="lg:col-span-6 space-y-5">
          <div className="flex items-center gap-2.5">
            <LeafSprig className="w-7 h-7 shrink-0" />
            <h1 className="font-display font-bold text-[clamp(1.9rem,3vw,2.6rem)] text-[#123D25] tracking-[-0.02em]">
              About Root &amp; Bloom Nursery
            </h1>
          </div>
          <p className="text-[15.5px] leading-[1.7] text-[#354639]">
            Root &amp; Bloom Nursery started with a simple belief: bringing living plants into your home should feel calm, honest, and enduring — never overwhelming.
          </p>
          <p className="text-[15.5px] leading-[1.7] text-[#354639]">
            Every plant leaves our shade-houses only after developing strong roots in breathable organic soil. We pair each specimen with durable ceramic or hand-thrown terracotta pots, pack them inside ventilated corrugated sleeves, and include clear care cards suited to Indian homes.
          </p>
          <button
            type="button"
            onClick={onExploreShop}
            className="h-11 px-6 rounded-full bg-[#123D25] hover:bg-[#17652F] text-white text-[14px] font-semibold inline-flex items-center gap-2 transition-colors"
          >
            <span>Explore Our Plants</span>
            <ArrowRight className="w-4 h-4" />
          </button>
        </div>

        <div className="lg:col-span-6">
          <div className="rounded-2xl overflow-hidden card-shadow bg-[#E8EEDB] aspect-[16/10]">
            <img
              src="/assets/nursery/hero.jpg"
              alt="Sunlit shelves inside Root & Bloom Nursery"
              referrerPolicy="no-referrer"
              className="w-full h-full object-cover"
            />
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 py-10">
        <div className="bg-[#F4F0E5] border border-[#E5E0D3] rounded-2xl p-6">
          <h2 className="font-display text-xl font-bold text-[#123D25]">
            Grown with Patience
          </h2>
          <p className="text-[14px] leading-relaxed text-[#425345] mt-2">
            We avoid artificial leaf-shine sprays and rushed greenhouse forcing so every plant adjusts smoothly to your rooms.
          </p>
        </div>

        <div className="bg-[#F4F0E5] border border-[#E5E0D3] rounded-2xl p-6">
          <h2 className="font-display text-xl font-bold text-[#123D25]">
            Crafted Planters
          </h2>
          <p className="text-[14px] leading-relaxed text-[#425345] mt-2">
            Breathable terracotta and matte stoneware pots with proper drainage holes protect roots from accidental overwatering.
          </p>
        </div>

        <div className="bg-[#F4F0E5] border border-[#E5E0D3] rounded-2xl p-6">
          <h2 className="font-display text-xl font-bold text-[#123D25]">
            Visit or Reach Us
          </h2>
          <div className="space-y-2 mt-3 text-[13.5px] text-[#354639]">
            <div className="flex items-start gap-2">
              <MapPin className="w-4 h-4 text-[#17652F] shrink-0 mt-0.5" />
              <span>Indiranagar 12th Main, Bengaluru 560038</span>
            </div>
            <div className="flex items-center gap-2 tabular-nums">
              <Phone className="w-4 h-4 text-[#17652F] shrink-0" />
              <span>+91 98450 21490</span>
            </div>
            <div className="flex items-center gap-2">
              <Mail className="w-4 h-4 text-[#17652F] shrink-0" />
              <span>hello@rootandbloom.in</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
