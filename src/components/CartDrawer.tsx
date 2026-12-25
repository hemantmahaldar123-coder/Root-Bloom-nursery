import React, { useEffect, useState } from 'react';
import {
  ArrowLeft,
  CheckCircle2,
  Minus,
  Plus,
  ShoppingBag,
  Trash2,
  X,
} from 'lucide-react';
import { FREE_DELIVERY_THRESHOLD, STANDARD_DELIVERY_FEE } from '../data/nurseryData';
import { CartItem, OrderRecord, Plant, UserProfile } from '../types/nursery';

interface CartDrawerProps {
  open: boolean;
  cart: CartItem[];
  plants: Plant[];
  profile: UserProfile | null;
  onClose: () => void;
  onUpdateQty: (plantId: string, potSize: CartItem['potSize'], delta: number) => void;
  onRemoveItem: (plantId: string, potSize: CartItem['potSize']) => void;
  onPlaceOrder: (order: Omit<OrderRecord, 'id' | 'date' | 'status'>) => OrderRecord;
  onBrowsePlants: () => void;
}

export function CartDrawer({
  open,
  cart,
  plants,
  profile,
  onClose,
  onUpdateQty,
  onRemoveItem,
  onPlaceOrder,
  onBrowsePlants,
}: CartDrawerProps) {
  const [step, setStep] = useState<'cart' | 'checkout' | 'confirmed'>('cart');
  const [confirmedOrder, setConfirmedOrder] = useState<OrderRecord | null>(null);
  const [customerName, setCustomerName] = useState('');
  const [phone, setPhone] = useState('');
  const [address, setAddress] = useState('');
  const [city, setCity] = useState('');
  const [pinCode, setPinCode] = useState('');
  const [paymentMethod, setPaymentMethod] = useState<'Cash on Delivery' | 'UPI' | 'Card'>(
    'Cash on Delivery'
  );

  useEffect(() => {
    if (open) {
      setStep('cart');
      setConfirmedOrder(null);
      if (profile) {
        setCustomerName(profile.name);
        setPhone(profile.phone);
        setAddress(profile.address);
        setCity(profile.city);
      }
    }
  }, [open, profile]);

  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  if (!open) return null;

  const detailedItems = cart
    .map((item) => {
      const plant = plants.find((p) => p.id === item.plantId);
      if (!plant) return null;
      return { ...item, plant };
    })
    .filter((v): v is CartItem & { plant: Plant } => v !== null);

  const subtotal = detailedItems.reduce(
    (sum, item) => sum + item.unitPrice * item.quantity,
    0
  );
  const deliveryFee =
    subtotal === 0 || subtotal >= FREE_DELIVERY_THRESHOLD ? 0 : STANDARD_DELIVERY_FEE;
  const total = subtotal + deliveryFee;
  const amountForFreeDelivery = Math.max(0, FREE_DELIVERY_THRESHOLD - subtotal);
  const freeDeliveryProgress = Math.min(100, (subtotal / FREE_DELIVERY_THRESHOLD) * 100);

  const handleCheckoutSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const record = onPlaceOrder({
      items: detailedItems.map((d) => ({
        plantId: d.plantId,
        name: d.plant.name,
        image: d.plant.image,
        potSize: d.potSize,
        quantity: d.quantity,
        unitPrice: d.unitPrice,
      })),
      subtotal,
      deliveryFee,
      total,
      paymentMethod,
      customerName: customerName.trim(),
      phone: phone.trim(),
      address: address.trim(),
      city: city.trim(),
      pinCode: pinCode.trim(),
    });
    setConfirmedOrder(record);
    setStep('confirmed');
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-[#122619]/40 backdrop-blur-[2px] flex justify-end"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-label="Shopping cart"
    >
      <aside
        className="w-full max-w-[430px] h-full bg-[#FAF7EF] border-l border-[#E5E0D3] flex flex-col animate-slide-in-right shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Drawer Header */}
        <div className="px-5 py-4 border-b border-[#E5E0D3] flex items-center justify-between bg-[#FAF7EF]">
          <div className="flex items-center gap-2.5">
            {step === 'checkout' && (
              <button
                type="button"
                onClick={() => setStep('cart')}
                aria-label="Back to cart"
                className="p-1.5 rounded-lg hover:bg-[#EFECE1] text-[#18291D]"
              >
                <ArrowLeft className="w-4 h-4" />
              </button>
            )}
            <h2 className="font-display font-bold text-[21px] text-[#123D25]">
              {step === 'cart'
                ? 'Your Cart'
                : step === 'checkout'
                ? 'Delivery Details'
                : 'Order Confirmed'}
            </h2>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Close shopping cart"
            className="w-8 h-8 rounded-full hover:bg-[#EFECE1] flex items-center justify-center text-[#18291D] transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Cart View */}
        {step === 'cart' && (
          <>
            {detailedItems.length > 0 && (
              <div className="px-5 py-3 bg-[#E8EEDB]/75 border-b border-[#DCE4CC]">
                <p className="text-[12.5px] font-medium text-[#123D25] tabular-nums">
                  {amountForFreeDelivery === 0
                    ? 'You unlocked free doorstep delivery!'
                    : `Add ₹${amountForFreeDelivery} more for free doorstep delivery`}
                </p>
                <div className="w-full h-1.5 bg-white/80 rounded-full overflow-hidden mt-1.5">
                  <div
                    className="h-full bg-[#17652F] rounded-full transition-all duration-300"
                    style={{ width: `${freeDeliveryProgress}%` }}
                  />
                </div>
              </div>
            )}

            <div className="flex-1 overflow-y-auto px-5 py-4 space-y-3.5">
              {detailedItems.length === 0 ? (
                <div className="h-full flex flex-col items-center justify-center text-center py-12 px-4">
                  <div className="w-14 h-14 rounded-full bg-[#E8EEDB] flex items-center justify-center text-[#17652F] mb-4">
                    <ShoppingBag className="w-6 h-6" />
                  </div>
                  <h3 className="font-display text-xl font-bold text-[#123D25]">
                    Your cart is empty
                  </h3>
                  <p className="text-[13.5px] text-[#566759] mt-1.5 max-w-[240px]">
                    Explore our healthy indoor, flowering, and low-maintenance plants to get started.
                  </p>
                  <button
                    type="button"
                    onClick={() => {
                      onClose();
                      onBrowsePlants();
                    }}
                    className="mt-6 h-10 px-5 rounded-full bg-[#123D25] hover:bg-[#17652F] text-white text-[13.5px] font-semibold transition-colors"
                  >
                    Browse Plants
                  </button>
                </div>
              ) : (
                detailedItems.map((item) => (
                  <div
                    key={`${item.plantId}-${item.potSize}`}
                    className="bg-white border border-[#EAE5D9] rounded-xl p-3 flex gap-3 card-shadow"
                  >
                    <img
                      src={item.plant.image}
                      alt={item.plant.name}
                      referrerPolicy="no-referrer"
                      className="w-[74px] h-[74px] rounded-lg object-cover bg-[#E8EEDB] shrink-0"
                    />
                    <div className="flex-1 min-w-0 flex flex-col justify-between">
                      <div className="flex items-start justify-between gap-2">
                        <div className="min-w-0">
                          <h3 className="text-[14px] font-bold text-[#18291D] truncate">
                            {item.plant.name}
                          </h3>
                          <p className="text-[12px] text-[#5B685E]">{item.potSize}</p>
                        </div>
                        <button
                          type="button"
                          onClick={() => onRemoveItem(item.plantId, item.potSize)}
                          aria-label={`Remove ${item.plant.name}`}
                          className="text-[#78827A] hover:text-[#D94336] p-1 transition-colors"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>

                      <div className="flex items-center justify-between mt-2">
                        <div className="inline-flex items-center border border-[#DFDACE] rounded-lg bg-[#FAF7EF]">
                          <button
                            type="button"
                            onClick={() => onUpdateQty(item.plantId, item.potSize, -1)}
                            aria-label="Decrease quantity"
                            className="w-7 h-7 flex items-center justify-center text-[#18291D] hover:text-[#17652F]"
                          >
                            <Minus className="w-3.5 h-3.5" />
                          </button>
                          <span className="w-6 text-center text-[13px] font-semibold tabular-nums">
                            {item.quantity}
                          </span>
                          <button
                            type="button"
                            onClick={() => onUpdateQty(item.plantId, item.potSize, 1)}
                            aria-label="Increase quantity"
                            className="w-7 h-7 flex items-center justify-center text-[#18291D] hover:text-[#17652F]"
                          >
                            <Plus className="w-3.5 h-3.5" />
                          </button>
                        </div>

                        <span className="text-[15px] font-bold text-[#123D25] tabular-nums">
                          ₹{item.unitPrice * item.quantity}
                        </span>
                      </div>
                    </div>
                  </div>
                ))
              )}
            </div>

            {detailedItems.length > 0 && (
              <div className="p-5 border-t border-[#E5E0D3] bg-white space-y-3">
                <div className="space-y-1.5 text-[13.5px]">
                  <div className="flex justify-between text-[#4C5D50]">
                    <span>Subtotal</span>
                    <span className="tabular-nums font-medium text-[#18291D]">
                      ₹{subtotal}
                    </span>
                  </div>
                  <div className="flex justify-between text-[#4C5D50]">
                    <span>Doorstep delivery</span>
                    <span className="tabular-nums font-medium text-[#17652F]">
                      {deliveryFee === 0 ? 'Free' : `₹${deliveryFee}`}
                    </span>
                  </div>
                  <div className="flex justify-between pt-2 border-t border-[#EFECE1] text-[16px] font-bold text-[#123D25]">
                    <span>Total</span>
                    <span className="tabular-nums">₹{total}</span>
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => setStep('checkout')}
                  className="w-full h-11 rounded-xl bg-[#123D25] hover:bg-[#17652F] text-white text-[14.5px] font-semibold transition-colors"
                >
                  Proceed to Checkout
                </button>
              </div>
            )}
          </>
        )}

        {/* Checkout View */}
        {step === 'checkout' && (
          <form onSubmit={handleCheckoutSubmit} className="flex-1 flex flex-col overflow-hidden">
            <div className="flex-1 overflow-y-auto px-5 py-4 space-y-4">
              <div>
                <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                  Full Name
                </label>
                <input
                  type="text"
                  required
                  value={customerName}
                  onChange={(e) => setCustomerName(e.target.value)}
                  placeholder="Ananya Sharma"
                  className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F]"
                />
              </div>

              <div>
                <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                  Mobile Number
                </label>
                <input
                  type="tel"
                  required
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  placeholder="+91 98765 43210"
                  className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F] tabular-nums"
                />
              </div>

              <div>
                <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                  Delivery Address
                </label>
                <textarea
                  required
                  rows={2}
                  value={address}
                  onChange={(e) => setAddress(e.target.value)}
                  placeholder="Flat 402, Green Park Residency, Indiranagar"
                  className="w-full p-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F]"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                    City
                  </label>
                  <input
                    type="text"
                    required
                    value={city}
                    onChange={(e) => setCity(e.target.value)}
                    placeholder="Bengaluru"
                    className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F]"
                  />
                </div>
                <div>
                  <label className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-1">
                    PIN Code
                  </label>
                  <input
                    type="text"
                    required
                    pattern="[0-9]{6}"
                    maxLength={6}
                    value={pinCode}
                    onChange={(e) => setPinCode(e.target.value.replace(/\D/g, ''))}
                    placeholder="560038"
                    className="w-full h-10 px-3 rounded-lg bg-white border border-[#DCD6C8] text-[13.5px] focus:outline-none focus:border-[#17652F] tabular-nums"
                  />
                </div>
              </div>

              <div className="pt-1">
                <span className="block text-[12.5px] font-semibold text-[#2A3F2E] mb-2">
                  Payment Method
                </span>
                <div className="space-y-2">
                  {(['Cash on Delivery', 'UPI', 'Card'] as const).map((method) => (
                    <label
                      key={method}
                      className={`flex items-center justify-between px-3.5 py-2.5 rounded-xl border cursor-pointer transition-colors ${
                        paymentMethod === method
                          ? 'bg-[#E1EBC9] border-[#17652F]'
                          : 'bg-white border-[#E2DDD0] hover:border-[#B6CAA0]'
                      }`}
                    >
                      <span className="text-[13.5px] font-medium text-[#18291D]">
                        {method}
                      </span>
                      <input
                        type="radio"
                        name="paymentMethod"
                        checked={paymentMethod === method}
                        onChange={() => setPaymentMethod(method)}
                        className="accent-[#17652F]"
                      />
                    </label>
                  ))}
                </div>
              </div>
            </div>

            <div className="p-5 border-t border-[#E5E0D3] bg-white space-y-3">
              <div className="flex justify-between text-[15px] font-bold text-[#123D25]">
                <span>Amount Payable</span>
                <span className="tabular-nums">₹{total}</span>
              </div>
              <button
                type="submit"
                className="w-full h-11 rounded-xl bg-[#123D25] hover:bg-[#17652F] text-white text-[14.5px] font-semibold transition-colors"
              >
                Confirm Order
              </button>
              <p className="text-[11.5px] text-center text-[#5B685E]">
                Demo checkout — no real payment is charged.
              </p>
            </div>
          </form>
        )}

        {/* Order Confirmed View */}
        {step === 'confirmed' && confirmedOrder && (
          <div className="flex-1 overflow-y-auto px-6 py-10 flex flex-col items-center text-center">
            <div className="w-14 h-14 rounded-full bg-[#E1EBC9] flex items-center justify-center text-[#17652F] mb-4">
              <CheckCircle2 className="w-8 h-8" />
            </div>
            <h3 className="font-display font-bold text-[24px] text-[#123D25]">
              Order {confirmedOrder.id} Confirmed
            </h3>
            <p className="text-[14px] text-[#4C5D50] mt-2 max-w-[290px]">
              Thank you, {confirmedOrder.customerName}. Our nursery team is preparing your plants with care for delivery to {confirmedOrder.city}.
            </p>

            <div className="w-full bg-white border border-[#E5E0D3] rounded-xl p-4 mt-6 text-left space-y-2.5 text-[13px]">
              <div className="flex justify-between text-[#566759]">
                <span>Payment</span>
                <span className="font-medium text-[#18291D]">
                  {confirmedOrder.paymentMethod}
                </span>
              </div>
              <div className="flex justify-between text-[#566759]">
                <span>Items</span>
                <span className="font-medium text-[#18291D] tabular-nums">
                  {confirmedOrder.items.reduce((s, i) => s + i.quantity, 0)}
                </span>
              </div>
              <div className="flex justify-between pt-2 border-t border-[#EFECE1] font-bold text-[#123D25] text-[14.5px]">
                <span>Total</span>
                <span className="tabular-nums">₹{confirmedOrder.total}</span>
              </div>
            </div>

            <button
              type="button"
              onClick={onClose}
              className="mt-6 h-11 px-7 rounded-full bg-[#123D25] hover:bg-[#17652F] text-white text-[14px] font-semibold transition-colors"
            >
              Continue Browsing
            </button>
          </div>
        )}
      </aside>
    </div>
  );
}
