import React, { useEffect, useState } from 'react';
import { Heart, LogOut, Package, ShieldCheck, ShoppingCart, Trash2, User, X } from 'lucide-react';
import { OrderRecord, Plant, UserProfile } from '../types/nursery';
import { nurseryApi } from '../services/api';

interface ProfileModalProps {
  open: boolean;
  profile: UserProfile | null;
  wishlist: string[];
  orders: OrderRecord[];
  plants: Plant[];
  onClose: () => void;
  onSaveProfile: (profile: UserProfile) => void;
  onSignOut: () => void;
  onToggleWishlist: (plantId: string) => void;
  onAddToCart: (plant: Plant) => void;
  onOpenPlantDetail: (plantId: string) => void;
  onOpenAdmin?: () => void;
}

export function ProfileModal({
  open,
  profile,
  wishlist,
  orders,
  plants,
  onClose,
  onSaveProfile,
  onSignOut,
  onToggleWishlist,
  onAddToCart,
  onOpenPlantDetail,
  onOpenAdmin,
}: ProfileModalProps) {
  const [tab, setTab] = useState<'account' | 'wishlist' | 'orders'>('account');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [city, setCity] = useState('');
  const [address, setAddress] = useState('');
  const [password, setPassword] = useState('customer123');
  const [authError, setAuthError] = useState('');

  useEffect(() => {
    if (open) {
      setName(profile?.name ?? '');
      setEmail(profile?.email ?? '');
      setPhone(profile?.phone ?? '');
      setCity(profile?.city ?? '');
      setAddress(profile?.address ?? '');
    }
  }, [open, profile]);

  if (!open) return null;

  const savedPlants = plants.filter((p) => wishlist.includes(p.id));

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!email.trim()) return;
    setAuthError('');
    try {
      const c = await nurseryApi.loginCustomer(email.trim(), password);
      onSaveProfile(c);
    } catch {
      if (!name.trim()) {
        setAuthError('Invalid MySQL login (or enter your full name to register/save locally).');
        return;
      }
      onSaveProfile({
        name: name.trim(),
        email: email.trim(),
        phone: phone.trim(),
        city: city.trim(),
        address: address.trim(),
      });
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-[#122619]/45 backdrop-blur-[2px] flex items-center justify-center p-3 sm:p-6 overflow-y-auto"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-labelledby="profile-modal-title"
    >
      <div
        className="bg-[#FAF7EF] w-full max-w-[540px] max-h-[88vh] overflow-y-auto rounded-2xl border border-[#E5E0D3] card-shadow-hover animate-modal-in relative"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-6 pt-5 pb-4 border-b border-[#E5E0D3] flex items-center justify-between">
          <div>
            <h2
              id="profile-modal-title"
              className="font-display font-bold text-[24px] text-[#123D25]"
            >
              {profile ? `Welcome, ${profile.name.split(' ')[0]}` : 'Your Account'}
            </h2>
            <p className="text-[12.5px] text-[#5B685E]">
              Manage your saved plants, orders, and delivery preferences.
            </p>
            {onOpenAdmin && (
              <button
                type="button"
                onClick={onOpenAdmin}
                className="mt-2 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-[#123D25] text-white text-[11.5px] font-semibold hover:bg-[#17652F]"
              >
                <ShieldCheck className="w-3.5 h-3.5 text-[#83B65C]" />
                Admin / Nursery Manager Portal
              </button>
            )}
            {authError && (
              <p className="mt-1.5 text-[12px] text-red-700">{authError}</p>
            )}
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close account modal"
            className="w-8 h-8 rounded-full bg-white border border-[#E4DFD2] flex items-center justify-center text-[#18291D] hover:bg-[#123D25] hover:text-white transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Tabs */}
        <div className="px-6 pt-4 flex gap-2 border-b border-[#EBE6DA]">
          <button
            type="button"
            onClick={() => setTab('account')}
            className={`px-3 pb-2.5 text-[13.5px] font-semibold border-b-2 transition-colors inline-flex items-center gap-1.5 ${
              tab === 'account'
                ? 'border-[#123D25] text-[#123D25]'
                : 'border-transparent text-[#5B685E] hover:text-[#18291D]'
            }`}
          >
            <User className="w-4 h-4" />
            <span>Profile</span>
          </button>
          <button
            type="button"
            onClick={() => setTab('wishlist')}
            className={`px-3 pb-2.5 text-[13.5px] font-semibold border-b-2 transition-colors inline-flex items-center gap-1.5 tabular-nums ${
              tab === 'wishlist'
                ? 'border-[#123D25] text-[#123D25]'
                : 'border-transparent text-[#5B685E] hover:text-[#18291D]'
            }`}
          >
            <Heart className="w-4 h-4" />
            <span>Wishlist ({savedPlants.length})</span>
          </button>
          <button
            type="button"
            onClick={() => setTab('orders')}
            className={`px-3 pb-2.5 text-[13.5px] font-semibold border-b-2 transition-colors inline-flex items-center gap-1.5 tabular-nums ${
              tab === 'orders'
                ? 'border-[#123D25] text-[#123D25]'
                : 'border-transparent text-[#5B685E] hover:text-[#18291D]'
            }`}
          >
            <Package className="w-4 h-4" />
            <span>Orders ({orders.length})</span>
          </button>
        </div>

        <div className="p-6">
          {tab === 'account' && (
            <form onSubmit={handleSubmit} className="space-y-3.5">
              <div>
                <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                  Full Name
                </label>
                <input
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="Your name"
                  className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F]"
                />
              </div>

              <div>
                <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                  Email Address
                </label>
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@example.com"
                  className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F]"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                    Phone
                  </label>
                  <input
                    type="tel"
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                    placeholder="+91 98765 43210"
                    className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F] tabular-nums"
                  />
                </div>
                <div>
                  <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                    City
                  </label>
                  <input
                    type="text"
                    value={city}
                    onChange={(e) => setCity(e.target.value)}
                    placeholder="Bengaluru"
                    className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F]"
                  />
                </div>
              </div>

              <div>
                <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                  Default Delivery Address
                </label>
                <textarea
                  rows={2}
                  value={address}
                  onChange={(e) => setAddress(e.target.value)}
                  placeholder="Street, apartment, landmark"
                  className="w-full p-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F]"
                />
              </div>

              <div className="pt-2 flex items-center justify-between gap-3">
                <button
                  type="submit"
                  className="h-10 px-5 rounded-xl bg-[#123D25] hover:bg-[#17652F] text-white text-[13.5px] font-semibold transition-colors"
                >
                  {profile ? 'Update Profile' : 'Save & Sign In'}
                </button>
                {profile && (
                  <button
                    type="button"
                    onClick={onSignOut}
                    className="inline-flex items-center gap-1.5 text-[13px] font-medium text-[#5B685E] hover:text-[#D94336] transition-colors"
                  >
                    <LogOut className="w-4 h-4" />
                    <span>Sign Out</span>
                  </button>
                )}
              </div>
              <p className="text-[11.5px] text-[#6B766E]">
                Saved locally in this browser for seamless demo shopping.
              </p>
            </form>
          )}

          {tab === 'wishlist' && (
            <div className="space-y-3">
              {savedPlants.length === 0 ? (
                <p className="text-center py-8 text-[14px] text-[#5B685E]">
                  Tap the heart icon on any plant to save it here for later.
                </p>
              ) : (
                savedPlants.map((plant) => (
                  <div
                    key={plant.id}
                    className="bg-white border border-[#E7E2D5] rounded-xl p-3 flex items-center gap-3"
                  >
                    <img
                      src={plant.image}
                      alt={plant.name}
                      referrerPolicy="no-referrer"
                      onClick={() => {
                        onClose();
                        onOpenPlantDetail(plant.id);
                      }}
                      className="w-16 h-16 rounded-lg object-cover bg-[#E8EEDB] shrink-0 cursor-pointer"
                    />
                    <div className="flex-1 min-w-0">
                      <button
                        type="button"
                        onClick={() => {
                          onClose();
                          onOpenPlantDetail(plant.id);
                        }}
                        className="text-[14px] font-bold text-[#18291D] hover:text-[#17652F] truncate block"
                      >
                        {plant.name}
                      </button>
                      <span className="text-[13px] font-semibold text-[#123D25] tabular-nums">
                        ₹{plant.price}
                      </span>
                    </div>
                    <button
                      type="button"
                      onClick={() => onAddToCart(plant)}
                      className="h-9 px-3 rounded-lg bg-[#17652F] hover:bg-[#123D25] text-white text-[12px] font-semibold inline-flex items-center gap-1.5 transition-colors"
                    >
                      <ShoppingCart className="w-3.5 h-3.5" />
                      <span>Add</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => onToggleWishlist(plant.id)}
                      aria-label={`Remove ${plant.name} from wishlist`}
                      className="p-2 text-[#78827A] hover:text-[#D94336]"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                ))
              )}
            </div>
          )}

          {tab === 'orders' && (
            <div className="space-y-3">
              {orders.length === 0 ? (
                <p className="text-center py-8 text-[14px] text-[#5B685E]">
                  You have not placed any orders yet.
                </p>
              ) : (
                orders.map((order) => (
                  <div
                    key={order.id}
                    className="bg-white border border-[#E7E2D5] rounded-xl p-4 space-y-2"
                  >
                    <div className="flex items-center justify-between text-[13.5px]">
                      <span className="font-bold text-[#123D25]">{order.id}</span>
                      <span className="text-[#5B685E] tabular-nums">{order.date}</span>
                    </div>
                    <div className="text-[12.5px] text-[#4C5D50]">
                      {order.items
                        .map((i) => `${i.quantity}× ${i.name} (${i.potSize})`)
                        .join(', ')}
                    </div>
                    <div className="flex items-center justify-between pt-2 border-t border-[#EFECE1] text-[13.5px]">
                      <span className="text-[#17652F] font-semibold">
                        {order.status} · {order.paymentMethod}
                      </span>
                      <span className="font-bold text-[#18291D] tabular-nums">
                        ₹{order.total}
                      </span>
                    </div>
                  </div>
                ))
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
