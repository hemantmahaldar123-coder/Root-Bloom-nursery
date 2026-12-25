import React, { useEffect, useRef, useState } from 'react';
import {
  ChevronDown,
  Menu,
  Search,
  ShoppingCart,
  User,
  X,
} from 'lucide-react';
import { CategorySlug, PageView, Plant } from '../types/nursery';
import { CATEGORIES } from '../data/nurseryData';
import { BrandLogoMark } from './BotanicalIcons';

interface HeaderProps {
  activeView: PageView;
  searchQuery: string;
  cartCount: number;
  wishlistCount: number;
  isSignedIn: boolean;
  plants: Plant[];
  onNavigate: (view: PageView) => void;
  onSelectCategory: (category: CategorySlug | 'all') => void;
  onQuickFilter: (filter: 'all' | 'beginner' | 'air-purifying' | 'pet-friendly' | 'under-299') => void;
  onSearchChange: (q: string) => void;
  onOpenPlant: (plantId: string) => void;
  onOpenCart: () => void;
  onOpenProfile: () => void;
}

export function Header({
  activeView,
  searchQuery,
  cartCount,
  wishlistCount,
  isSignedIn,
  plants,
  onNavigate,
  onSelectCategory,
  onQuickFilter,
  onSearchChange,
  onOpenPlant,
  onOpenCart,
  onOpenProfile,
}: HeaderProps) {
  const [openMenu, setOpenMenu] = useState<'shop' | 'categories' | null>(null);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [searchFocused, setSearchFocused] = useState(false);
  const navRef = useRef<HTMLDivElement>(null);
  const searchRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleOutside = (e: MouseEvent) => {
      if (navRef.current && !navRef.current.contains(e.target as Node)) {
        setOpenMenu(null);
      }
      if (searchRef.current && !searchRef.current.contains(e.target as Node)) {
        setSearchFocused(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  const searchMatches = searchQuery.trim()
    ? plants
        .filter((p) => {
          const q = searchQuery.trim().toLowerCase();
          return (
            p.name.toLowerCase().includes(q) ||
            p.categoryLabel.toLowerCase().includes(q) ||
            p.botanicalName.toLowerCase().includes(q)
          );
        })
        .slice(0, 5)
    : [];

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setSearchFocused(false);
    setMobileOpen(false);
    onNavigate('shop');
  };

  return (
    <header className="sticky top-0 z-40 bg-[#FAF7EF]/96 backdrop-blur-sm border-b border-[#E7E2D6]">
      <div className="max-w-[1200px] mx-auto px-4 sm:px-6 lg:px-8 h-[72px] flex items-center justify-between gap-4">
        {/* Left: Brand Lockup */}
        <button
          type="button"
          onClick={() => {
            onNavigate('home');
            setMobileOpen(false);
          }}
          className="flex items-center gap-2.5 text-left shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#17652F] rounded-lg"
          aria-label="Root & Bloom Nursery Home"
        >
          <BrandLogoMark className="w-9 h-9 shrink-0" />
          <div className="flex flex-col leading-none">
            <span className="font-display font-bold text-[19px] sm:text-[20px] tracking-[-0.015em] text-[#123D25] whitespace-nowrap">
              Root &amp; Bloom
            </span>
            <span className="font-display font-bold text-[16px] sm:text-[17px] tracking-[-0.01em] text-[#123D25] -mt-0.5 whitespace-nowrap">
              Nursery
            </span>
            <span className="hidden sm:block text-[8.5px] font-medium tracking-[0.04em] text-[#556659] mt-0.5 whitespace-nowrap">
              Plant Nursery Management System
            </span>
          </div>
        </button>

        {/* Subtle vertical divider matching reference */}
        <div className="hidden lg:block h-8 w-px bg-[#DED8CA] shrink-0" aria-hidden="true" />

        {/* Center: Navigation Links */}
        <nav
          ref={navRef}
          className="hidden lg:flex items-center gap-1 text-[14px] font-medium text-[#18291D]"
          aria-label="Main navigation"
        >
          <button
            type="button"
            onClick={() => {
              onNavigate('home');
              setOpenMenu(null);
            }}
            className={`px-3.5 py-1.5 rounded-lg transition-colors whitespace-nowrap shrink-0 ${
              activeView === 'home'
                ? 'bg-[#E1EBC9] text-[#123D25] font-semibold'
                : 'text-[#18291D] hover:bg-[#EFECE1]'
            }`}
          >
            Home
          </button>

          {/* Shop Plants dropdown */}
          <div className="relative">
            <button
              type="button"
              onClick={() => setOpenMenu((m) => (m === 'shop' ? null : 'shop'))}
              className={`px-3 py-1.5 rounded-lg flex items-center gap-1 transition-colors whitespace-nowrap shrink-0 ${
                activeView === 'shop'
                  ? 'bg-[#E1EBC9] text-[#123D25] font-semibold'
                  : 'text-[#18291D] hover:bg-[#EFECE1]'
              }`}
              aria-expanded={openMenu === 'shop'}
            >
              <span>Shop Plants</span>
              <ChevronDown
                className={`w-3.5 h-3.5 text-[#3C4D40] transition-transform duration-150 ${
                  openMenu === 'shop' ? 'rotate-180' : ''
                }`}
              />
            </button>

            {openMenu === 'shop' && (
              <div className="absolute left-0 top-full mt-2 w-52 bg-white border border-[#E6E1D5] rounded-xl py-1.5 card-shadow-hover animate-fade-in-up z-50">
                <button
                  type="button"
                  onClick={() => {
                    onQuickFilter('all');
                    setOpenMenu(null);
                  }}
                  className="w-full text-left px-4 py-2 text-[13.5px] text-[#18291D] hover:bg-[#F3F5EC] hover:text-[#123D25] transition-colors"
                >
                  All Plants
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onQuickFilter('beginner');
                    setOpenMenu(null);
                  }}
                  className="w-full text-left px-4 py-2 text-[13.5px] text-[#18291D] hover:bg-[#F3F5EC] hover:text-[#123D25] transition-colors"
                >
                  Beginner Friendly
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onQuickFilter('air-purifying');
                    setOpenMenu(null);
                  }}
                  className="w-full text-left px-4 py-2 text-[13.5px] text-[#18291D] hover:bg-[#F3F5EC] hover:text-[#123D25] transition-colors"
                >
                  Air Purifying
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onQuickFilter('pet-friendly');
                    setOpenMenu(null);
                  }}
                  className="w-full text-left px-4 py-2 text-[13.5px] text-[#18291D] hover:bg-[#F3F5EC] hover:text-[#123D25] transition-colors"
                >
                  Pet Friendly
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onQuickFilter('under-299');
                    setOpenMenu(null);
                  }}
                  className="w-full text-left px-4 py-2 text-[13.5px] text-[#18291D] hover:bg-[#F3F5EC] hover:text-[#123D25] transition-colors"
                >
                  Under ₹299
                </button>
              </div>
            )}
          </div>

          {/* Categories dropdown */}
          <div className="relative">
            <button
              type="button"
              onClick={() =>
                setOpenMenu((m) => (m === 'categories' ? null : 'categories'))
              }
              className="px-3 py-1.5 rounded-lg flex items-center gap-1 text-[#18291D] hover:bg-[#EFECE1] transition-colors whitespace-nowrap shrink-0"
              aria-expanded={openMenu === 'categories'}
            >
              <span>Categories</span>
              <ChevronDown
                className={`w-3.5 h-3.5 text-[#3C4D40] transition-transform duration-150 ${
                  openMenu === 'categories' ? 'rotate-180' : ''
                }`}
              />
            </button>

            {openMenu === 'categories' && (
              <div className="absolute left-0 top-full mt-2 w-56 bg-white border border-[#E6E1D5] rounded-xl py-1.5 card-shadow-hover animate-fade-in-up z-50">
                {CATEGORIES.map((cat) => (
                  <button
                    key={cat.slug}
                    type="button"
                    onClick={() => {
                      onSelectCategory(cat.slug);
                      setOpenMenu(null);
                    }}
                    className="w-full text-left px-4 py-2 text-[13.5px] text-[#18291D] hover:bg-[#F3F5EC] hover:text-[#123D25] transition-colors flex items-center justify-between"
                  >
                    <span>{cat.name}</span>
                  </button>
                ))}
              </div>
            )}
          </div>

          <button
            type="button"
            onClick={() => {
              onNavigate('care');
              setOpenMenu(null);
            }}
            className={`px-3 py-1.5 rounded-lg transition-colors whitespace-nowrap shrink-0 ${
              activeView === 'care'
                ? 'bg-[#E1EBC9] text-[#123D25] font-semibold'
                : 'text-[#18291D] hover:bg-[#EFECE1]'
            }`}
          >
            Plant Care
          </button>

          <button
            type="button"
            onClick={() => {
              onNavigate('about');
              setOpenMenu(null);
            }}
            className={`px-3 py-1.5 rounded-lg transition-colors whitespace-nowrap shrink-0 ${
              activeView === 'about'
                ? 'bg-[#E1EBC9] text-[#123D25] font-semibold'
                : 'text-[#18291D] hover:bg-[#EFECE1]'
            }`}
          >
            About
          </button>
        </nav>

        {/* Right: Search + Profile + Cart */}
        <div className="flex items-center gap-2.5 shrink-0">
          {/* Desktop search bar */}
          <div ref={searchRef} className="relative hidden md:block w-[220px] xl:w-[248px]">
            <form onSubmit={handleSearchSubmit}>
              <Search
                className="w-4 h-4 text-[#2D3D31] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                aria-hidden="true"
              />
              <input
                type="search"
                value={searchQuery}
                onChange={(e) => onSearchChange(e.target.value)}
                onFocus={() => setSearchFocused(true)}
                placeholder="Search plants, categories..."
                aria-label="Search plants and categories"
                className="w-full h-[38px] pl-10 pr-8 rounded-full bg-white border border-[#DCD6C8] text-[13px] text-[#18291D] placeholder:text-[#6B766E] focus:outline-none focus:border-[#17652F] focus:ring-2 focus:ring-[#17652F]/15 transition-all"
              />
              {searchQuery && (
                <button
                  type="button"
                  onClick={() => onSearchChange('')}
                  className="absolute right-2.5 top-1/2 -translate-y-1/2 text-[#6B766E] hover:text-[#123D25] p-0.5"
                  aria-label="Clear search"
                >
                  <X className="w-3.5 h-3.5" />
                </button>
              )}
            </form>

            {searchFocused && searchQuery.trim() && (
              <div className="absolute right-0 top-full mt-2 w-[300px] bg-white border border-[#E6E1D5] rounded-xl py-2 card-shadow-hover z-50 animate-fade-in-up">
                {searchMatches.length > 0 ? (
                  <>
                    {searchMatches.map((plant) => (
                      <button
                        key={plant.id}
                        type="button"
                        onClick={() => {
                          onOpenPlant(plant.id);
                          setSearchFocused(false);
                        }}
                        className="w-full flex items-center gap-3 px-3.5 py-2 hover:bg-[#F5F4EE] text-left transition-colors"
                      >
                        <img
                          src={plant.image}
                          alt={plant.name}
                          referrerPolicy="no-referrer"
                          className="w-10 h-10 rounded-lg object-cover bg-[#E8EEDB] shrink-0"
                        />
                        <div className="min-w-0 flex-1">
                          <div className="text-[13.5px] font-semibold text-[#18291D] truncate">
                            {plant.name}
                          </div>
                          <div className="text-[11.5px] text-[#5B685E] truncate">
                            {plant.categoryLabel}
                          </div>
                        </div>
                        <span className="text-[13px] font-semibold text-[#123D25] tabular-nums shrink-0">
                          ₹{plant.price}
                        </span>
                      </button>
                    ))}
                    <div className="border-t border-[#ECE7DB] mt-1 pt-1 px-3.5">
                      <button
                        type="button"
                        onClick={() => {
                          setSearchFocused(false);
                          onNavigate('shop');
                        }}
                        className="w-full text-center text-[12.5px] font-semibold text-[#17652F] py-1.5 hover:underline"
                      >
                        View all results in catalogue →
                      </button>
                    </div>
                  </>
                ) : (
                  <p className="px-4 py-3 text-[13px] text-[#5B685E]">
                    No plants matched &ldquo;{searchQuery}&rdquo;.
                  </p>
                )}
              </div>
            )}
          </div>

          {/* Profile Icon Button */}
          <button
            type="button"
            onClick={onOpenProfile}
            aria-label={isSignedIn ? 'Open account profile' : 'Sign in or open profile'}
            className="relative w-[38px] h-[38px] rounded-[10px] bg-white border border-[#DCD6C8] flex items-center justify-center text-[#18291D] hover:border-[#17652F] hover:text-[#123D25] transition-colors shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#17652F]"
          >
            <User className="w-[18px] h-[18px]" strokeWidth={1.7} />
            {wishlistCount > 0 && (
              <span
                className="sr-only"
              >
                {wishlistCount} saved plants
              </span>
            )}
          </button>

          {/* Shopping Cart Button */}
          <button
            type="button"
            onClick={onOpenCart}
            aria-label={`Open shopping cart with ${cartCount} items`}
            className="relative w-[42px] h-[38px] rounded-[10px] bg-[#123D25] hover:bg-[#17652F] flex items-center justify-center text-white transition-colors shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#17652F] focus-visible:ring-offset-2 focus-visible:ring-offset-[#FAF7EF]"
          >
            <ShoppingCart className="w-[18px] h-[18px]" strokeWidth={1.85} />
            <span
              className="absolute -top-1.5 -right-1.5 min-w-[20px] h-[20px] px-1 rounded-full bg-[#EA6E0A] text-white text-[11px] font-bold flex items-center justify-center tabular-nums leading-none shadow-sm"
            >
              {cartCount}
            </span>
          </button>

          {/* Mobile menu toggle */}
          <button
            type="button"
            onClick={() => setMobileOpen((o) => !o)}
            aria-label="Toggle navigation menu"
            aria-expanded={mobileOpen}
            className="lg:hidden w-[38px] h-[38px] rounded-[10px] bg-white border border-[#DCD6C8] flex items-center justify-center text-[#18291D] shrink-0"
          >
            {mobileOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>
      </div>

      {/* Mobile Navigation Drawer */}
      {mobileOpen && (
        <div className="lg:hidden border-t border-[#E7E2D6] bg-[#FAF7EF] px-4 py-4 space-y-4 animate-fade-in-up">
          <form onSubmit={handleSearchSubmit} className="relative">
            <Search
              className="w-4 h-4 text-[#2D3D31] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
              aria-hidden="true"
            />
            <input
              type="search"
              value={searchQuery}
              onChange={(e) => onSearchChange(e.target.value)}
              placeholder="Search plants, categories..."
              aria-label="Search plants and categories"
              className="w-full h-11 pl-10 pr-4 rounded-full bg-white border border-[#DCD6C8] text-[14px] text-[#18291D] placeholder:text-[#6B766E] focus:outline-none focus:border-[#17652F]"
            />
          </form>

          <div className="flex flex-col gap-1">
            {(
              [
                { label: 'Home', view: 'home' },
                { label: 'Shop Plants', view: 'shop' },
                { label: 'Plant Care', view: 'care' },
                { label: 'About', view: 'about' },
              ] as Array<{ label: string; view: PageView }>
            ).map((item) => (
              <button
                key={item.view}
                type="button"
                onClick={() => {
                  onNavigate(item.view);
                  setMobileOpen(false);
                }}
                className={`text-left px-4 py-2.5 rounded-lg text-[15px] font-medium transition-colors ${
                  activeView === item.view
                    ? 'bg-[#E1EBC9] text-[#123D25] font-semibold'
                    : 'text-[#18291D] hover:bg-[#EFECE1]'
                }`}
              >
                {item.label}
              </button>
            ))}
          </div>

          <div className="pt-2 border-t border-[#E6E1D5]">
            <p className="text-[12px] font-semibold text-[#566759] px-4 mb-2">
              Categories
            </p>
            <div className="grid grid-cols-2 gap-2 px-2">
              {CATEGORIES.map((cat) => (
                <button
                  key={cat.slug}
                  type="button"
                  onClick={() => {
                    onSelectCategory(cat.slug);
                    setMobileOpen(false);
                  }}
                  className="text-left px-3 py-2 rounded-lg bg-[#E8EEDB]/70 text-[13px] font-medium text-[#123D25] hover:bg-[#E1EBC9] transition-colors"
                >
                  {cat.name}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </header>
  );
}
