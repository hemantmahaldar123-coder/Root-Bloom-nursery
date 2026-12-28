import React, { useEffect, useState } from 'react';
import { Leaf, Plus, RefreshCw, ShieldCheck, Trash2, X } from 'lucide-react';
import { ApiCategory, ApiDashboardStats, ApiOrder, ApiPlant, nurseryApi } from '../services/api';

interface AdminDashboardModalProps {
  open: boolean;
  onClose: () => void;
  onDataChanged: () => void;
}

export function AdminDashboardModal({
  open,
  onClose,
  onDataChanged,
}: AdminDashboardModalProps) {
  const [admin, setAdmin] = useState<{ adminId: number; name: string; email: string } | null>(null);
  const [email, setEmail] = useState('admin@rootandbloom.com');
  const [password, setPassword] = useState('admin123');
  const [tab, setTab] = useState<'dashboard' | 'plants' | 'orders'>('dashboard');
  const [stats, setStats] = useState<ApiDashboardStats | null>(null);
  const [plants, setPlants] = useState<ApiPlant[]>([]);
  const [categories, setCategories] = useState<ApiCategory[]>([]);
  const [orders, setOrders] = useState<ApiOrder[]>([]);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  // Add Plant Form
  const [newName, setNewName] = useState('');
  const [newCatId, setNewCatId] = useState<number>(1);
  const [newPrice, setNewPrice] = useState('299');
  const [newStock, setNewStock] = useState('15');
  const [newDesc, setNewDesc] = useState('');

  // Edit Stock/Price
  const [editingPlant, setEditingPlant] = useState<ApiPlant | null>(null);
  const [editPrice, setEditPrice] = useState('');
  const [editStock, setEditStock] = useState('');

  const loadAll = async () => {
    try {
      setError('');
      const [s, p, c, o] = await Promise.all([
        nurseryApi.getDashboardStats(),
        nurseryApi.getPlants(true),
        nurseryApi.getCategories(),
        nurseryApi.getAdminOrders('All'),
      ]);
      setStats(s);
      setPlants(p);
      setCategories(c);
      setOrders(o);
      if (c.length > 0 && !c.some((x) => x.categoryId === newCatId)) {
        setNewCatId(c[0].categoryId);
      }
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load admin data');
    }
  };

  useEffect(() => {
    if (open && admin) {
      loadAll();
    }
  }, [open, admin]);

  if (!open) return null;

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      const a = await nurseryApi.loginAdmin(email, password);
      setAdmin(a);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Login failed');
    }
  };

  const handleAddPlant = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setNotice('');
    try {
      await nurseryApi.createPlant({
        name: newName,
        categoryId: newCatId,
        price: Number(newPrice),
        stockQuantity: Number(newStock),
        description: newDesc || 'Healthy nursery-grown plant.',
        imagePath: '/images/cat-indoor.jpg',
        updatedBy: admin?.email || 'admin@rootandbloom.com',
      });
      setNewName('');
      setNewDesc('');
      setNotice(`Added "${newName}" to MySQL plants table.`);
      await loadAll();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create plant');
    }
  };

  const handleSaveEdit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editingPlant) return;
    setError('');
    setNotice('');
    try {
      await nurseryApi.updatePlant(editingPlant.plantId, {
        price: Number(editPrice),
        stockQuantity: Number(editStock),
        updatedBy: admin?.email || 'admin@rootandbloom.com',
      });
      setNotice(`Updated "${editingPlant.name}" in MySQL.`);
      setEditingPlant(null);
      await loadAll();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not update plant');
    }
  };

  const handleDeletePlant = async (p: ApiPlant) => {
    setError('');
    setNotice('');
    try {
      const res = await nurseryApi.deletePlant(p.plantId);
      setNotice(
        res.deleted
          ? `Deleted "${p.name}" from MySQL.`
          : `Soft-deactivated "${p.name}" (preserved historical orders).`
      );
      await loadAll();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not delete plant');
    }
  };

  const handleOrderStatus = async (orderId: number, status: string) => {
    setError('');
    setNotice('');
    try {
      await nurseryApi.updateOrderStatus(orderId, status, admin?.email || 'admin@rootandbloom.com');
      setNotice(`Order #${orderId} updated to ${status}.`);
      await loadAll();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not update order');
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-[#122619]/50 backdrop-blur-[2px] flex items-center justify-center p-3 sm:p-6 overflow-y-auto"
      onClick={onClose}
    >
      <div
        className="bg-[#FAF7EF] w-full max-w-[960px] max-h-[90vh] overflow-y-auto rounded-2xl border border-[#E5E0D3] shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-6 py-4 bg-[#123D25] text-white flex items-center justify-between rounded-t-2xl">
          <div className="flex items-center gap-2.5">
            <ShieldCheck className="w-5 h-5 text-[#83B65C]" />
            <div>
              <h2 className="font-display font-bold text-[20px]">
                Root &amp; Bloom — Admin Console (Live MySQL)
              </h2>
              <p className="text-[11.5px] text-[#E8EEDB]">
                Connected via Java JDBC REST API to plant_nursery_db
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 flex items-center justify-center"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-6">
          {error && (
            <div className="mb-4 px-4 py-2.5 rounded-xl bg-red-50 border border-red-200 text-red-700 text-[13px]">
              {error}
            </div>
          )}
          {notice && (
            <div className="mb-4 px-4 py-2.5 rounded-xl bg-[#E8EEDB] border border-[#83B65C] text-[#123D25] text-[13px] font-medium">
              {notice}
            </div>
          )}

          {!admin ? (
            <form onSubmit={handleLogin} className="max-w-[420px] mx-auto bg-white p-6 rounded-2xl border border-[#E5E0D3]">
              <h3 className="font-display font-bold text-[22px] text-[#123D25] mb-1">
                Nursery Manager Login
              </h3>
              <p className="text-[12.5px] text-[#5B685E] mb-4">
                Sign in with your administrator credentials stored in MySQL.
              </p>
              <label className="block text-[12px] font-semibold mb-1">Admin Email</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full h-10 px-3 rounded-xl border border-[#DCD7C9] mb-3 text-[13.5px]"
                required
              />
              <label className="block text-[12px] font-semibold mb-1">Password</label>
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full h-10 px-3 rounded-xl border border-[#DCD7C9] mb-4 text-[13.5px]"
                required
              />
              <button
                type="submit"
                className="w-full h-11 rounded-full bg-[#123D25] hover:bg-[#17652F] text-white font-semibold text-[14px]"
              >
                Open Admin Dashboard
              </button>
              <p className="mt-3 text-[11.5px] text-[#5B685E]">
                Seeded Admin: admin@rootandbloom.com / admin123
              </p>
            </form>
          ) : (
            <div>
              <div className="flex flex-wrap items-center justify-between gap-3 mb-5">
                <div className="flex items-center gap-2 bg-[#F4F0E5] p-1 rounded-full border border-[#E5E0D3]">
                  {(['dashboard', 'plants', 'orders'] as const).map((t) => (
                    <button
                      key={t}
                      type="button"
                      onClick={() => setTab(t)}
                      className={`px-4 py-1.5 rounded-full text-[13px] font-semibold capitalize transition-colors ${
                        tab === t ? 'bg-[#123D25] text-white' : 'text-[#18291D] hover:bg-white/60'
                      }`}
                    >
                      {t === 'plants' ? 'Manage Plants (CRUD)' : t}
                    </button>
                  ))}
                </div>

                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={loadAll}
                    className="h-9 px-3.5 rounded-full bg-white border border-[#DCD7C9] text-[12.5px] font-semibold flex items-center gap-1.5"
                  >
                    <RefreshCw className="w-3.5 h-3.5" /> Refresh
                  </button>
                  <button
                    type="button"
                    onClick={() => setAdmin(null)}
                    className="h-9 px-3.5 rounded-full bg-white border border-[#DCD7C9] text-[12.5px] font-semibold text-red-700"
                  >
                    Logout
                  </button>
                </div>
              </div>

              {tab === 'dashboard' && stats && (
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3.5">
                  {[
                    ['Total Plants', stats.totalPlants],
                    ['Total Customers', stats.totalCustomers],
                    ['Total Orders', stats.totalOrders],
                    ['Pending Orders', stats.pendingOrders],
                    ['Completed Orders', stats.completedOrders],
                    ['Total Revenue', `₹${stats.totalRevenue}`],
                    ['Low Stock Alerts', stats.lowStockPlants],
                    ['Cancelled Orders', stats.cancelledOrders],
                  ].map(([label, val]) => (
                    <div key={String(label)} className="bg-white p-4 rounded-xl border border-[#E5E0D3]">
                      <div className="text-[11.5px] font-semibold text-[#5B685E]">{label}</div>
                      <div className="font-display font-bold text-[26px] text-[#123D25] mt-1">{val}</div>
                    </div>
                  ))}
                </div>
              )}

              {tab === 'plants' && (
                <div className="space-y-5">
                  {/* CREATE Plant */}
                  <form onSubmit={handleAddPlant} className="bg-white p-4 rounded-xl border border-[#E5E0D3]">
                    <div className="font-semibold text-[14px] text-[#123D25] mb-3 flex items-center gap-1.5">
                      <Plus className="w-4 h-4" /> Add New Plant (INSERT into MySQL)
                    </div>
                    <div className="grid grid-cols-1 sm:grid-cols-5 gap-2.5">
                      <input
                        placeholder="Plant name *"
                        value={newName}
                        onChange={(e) => setNewName(e.target.value)}
                        className="h-9 px-3 rounded-lg border border-[#DCD7C9] text-[13px]"
                        required
                      />
                      <select
                        value={newCatId}
                        onChange={(e) => setNewCatId(Number(e.target.value))}
                        className="h-9 px-2 rounded-lg border border-[#DCD7C9] text-[13px]"
                      >
                        {categories.map((c) => (
                          <option key={c.categoryId} value={c.categoryId}>
                            {c.categoryName}
                          </option>
                        ))}
                      </select>
                      <input
                        type="number"
                        placeholder="Price ₹ *"
                        value={newPrice}
                        onChange={(e) => setNewPrice(e.target.value)}
                        className="h-9 px-3 rounded-lg border border-[#DCD7C9] text-[13px]"
                        required
                      />
                      <input
                        type="number"
                        placeholder="Stock *"
                        value={newStock}
                        onChange={(e) => setNewStock(e.target.value)}
                        className="h-9 px-3 rounded-lg border border-[#DCD7C9] text-[13px]"
                        required
                      />
                      <button
                        type="submit"
                        className="h-9 rounded-lg bg-[#17652F] hover:bg-[#123D25] text-white font-semibold text-[13px]"
                      >
                        Create Plant
                      </button>
                    </div>
                    <input
                      placeholder="Short botanical description (optional)"
                      value={newDesc}
                      onChange={(e) => setNewDesc(e.target.value)}
                      className="w-full h-9 px-3 rounded-lg border border-[#DCD7C9] text-[13px] mt-2.5"
                    />
                  </form>

                  {/* UPDATE Modal inline */}
                  {editingPlant && (
                    <form onSubmit={handleSaveEdit} className="bg-[#E8EEDB] p-4 rounded-xl border border-[#83B65C] flex flex-wrap items-center gap-3">
                      <span className="font-semibold text-[13px] text-[#123D25]">
                        Editing: {editingPlant.name}
                      </span>
                      <label className="text-[12px]">
                        Price ₹:
                        <input
                          type="number"
                          value={editPrice}
                          onChange={(e) => setEditPrice(e.target.value)}
                          className="ml-1.5 w-24 h-8 px-2 rounded-lg border border-[#DCD7C9] bg-white"
                          required
                        />
                      </label>
                      <label className="text-[12px]">
                        Stock:
                        <input
                          type="number"
                          value={editStock}
                          onChange={(e) => setEditStock(e.target.value)}
                          className="ml-1.5 w-20 h-8 px-2 rounded-lg border border-[#DCD7C9] bg-white"
                          required
                        />
                      </label>
                      <button type="submit" className="h-8 px-4 rounded-lg bg-[#123D25] text-white text-[12.5px] font-semibold">
                        Save Update
                      </button>
                      <button type="button" onClick={() => setEditingPlant(null)} className="h-8 px-3 rounded-lg bg-white text-[12.5px]">
                        Cancel
                      </button>
                    </form>
                  )}

                  {/* READ + UPDATE + DELETE table */}
                  <div className="bg-white rounded-xl border border-[#E5E0D3] overflow-x-auto">
                    <table className="w-full text-left text-[13px]">
                      <thead className="bg-[#F4F0E5] text-[#123D25]">
                        <tr>
                          <th className="p-3">ID</th>
                          <th className="p-3">Plant</th>
                          <th className="p-3">Category</th>
                          <th className="p-3">Price</th>
                          <th className="p-3">Stock</th>
                          <th className="p-3">Status</th>
                          <th className="p-3 text-right">Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {plants.map((p) => (
                          <tr key={p.plantId} className="border-t border-[#EFECE2]">
                            <td className="p-3">{p.plantId}</td>
                            <td className="p-3 font-semibold flex items-center gap-2">
                              <Leaf className="w-3.5 h-3.5 text-[#17652F]" />
                              {p.name}
                            </td>
                            <td className="p-3 text-[#5B685E]">{p.categoryName}</td>
                            <td className="p-3 font-semibold">₹{p.price}</td>
                            <td className="p-3">{p.stockQuantity}</td>
                            <td className="p-3">
                              <span className={`px-2 py-0.5 rounded-full text-[11px] font-semibold ${p.active ? 'bg-[#E8EEDB] text-[#123D25]' : 'bg-red-100 text-red-700'}`}>
                                {p.active ? 'Active' : 'Inactive'}
                              </span>
                            </td>
                            <td className="p-3 text-right space-x-2">
                              <button
                                type="button"
                                onClick={() => {
                                  setEditingPlant(p);
                                  setEditPrice(String(p.price));
                                  setEditStock(String(p.stockQuantity));
                                }}
                                className="px-2.5 py-1 rounded-lg bg-[#F4F0E5] hover:bg-[#E8EEDB] text-[#123D25] font-semibold text-[12px]"
                              >
                                Edit
                              </button>
                              <button
                                type="button"
                                onClick={() => handleDeletePlant(p)}
                                className="px-2.5 py-1 rounded-lg bg-red-50 hover:bg-red-100 text-red-700 font-semibold text-[12px] inline-flex items-center gap-1"
                              >
                                <Trash2 className="w-3 h-3" /> Delete
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {tab === 'orders' && (
                <div className="bg-white rounded-xl border border-[#E5E0D3] overflow-x-auto">
                  <table className="w-full text-left text-[13px]">
                    <thead className="bg-[#F4F0E5] text-[#123D25]">
                      <tr>
                        <th className="p-3">Order #</th>
                        <th className="p-3">Customer</th>
                        <th className="p-3">Amount</th>
                        <th className="p-3">Payment</th>
                        <th className="p-3">Status</th>
                        <th className="p-3 text-right">Next Transition</th>
                      </tr>
                    </thead>
                    <tbody>
                      {orders.map((o) => (
                        <tr key={o.orderId} className="border-t border-[#EFECE2]">
                          <td className="p-3 font-semibold">#{o.orderId}</td>
                          <td className="p-3">{o.customerName}</td>
                          <td className="p-3 font-semibold">₹{o.totalAmount}</td>
                          <td className="p-3 text-[#5B685E]">{o.paymentStatus}</td>
                          <td className="p-3 font-semibold text-[#123D25]">{o.orderStatus}</td>
                          <td className="p-3 text-right space-x-1.5">
                            {o.orderStatus === 'Placed' && (
                              <button onClick={() => handleOrderStatus(o.orderId, 'Confirmed')} className="px-2.5 py-1 rounded-lg bg-[#E8EEDB] text-[#123D25] text-[12px] font-semibold">
                                Confirm
                              </button>
                            )}
                            {o.orderStatus === 'Confirmed' && (
                              <button onClick={() => handleOrderStatus(o.orderId, 'Packed')} className="px-2.5 py-1 rounded-lg bg-[#E8EEDB] text-[#123D25] text-[12px] font-semibold">
                                Mark Packed
                              </button>
                            )}
                            {o.orderStatus === 'Packed' && (
                              <button onClick={() => handleOrderStatus(o.orderId, 'Shipped')} className="px-2.5 py-1 rounded-lg bg-[#E8EEDB] text-[#123D25] text-[12px] font-semibold">
                                Ship
                              </button>
                            )}
                            {o.orderStatus === 'Shipped' && (
                              <button onClick={() => handleOrderStatus(o.orderId, 'Delivered')} className="px-2.5 py-1 rounded-lg bg-[#17652F] text-white text-[12px] font-semibold">
                                Deliver
                              </button>
                            )}
                            {['Placed', 'Confirmed', 'Packed'].includes(o.orderStatus) && (
                              <button onClick={() => handleOrderStatus(o.orderId, 'Cancelled')} className="px-2.5 py-1 rounded-lg bg-red-50 text-red-700 text-[12px] font-semibold">
                                Cancel
                              </button>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
