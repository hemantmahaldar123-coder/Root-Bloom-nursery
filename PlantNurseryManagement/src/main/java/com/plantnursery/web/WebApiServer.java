package com.plantnursery.web;

import com.plantnursery.config.DBConnection;
import com.plantnursery.dao.OrderDAO;
import com.plantnursery.model.Admin;
import com.plantnursery.model.CartItem;
import com.plantnursery.model.Category;
import com.plantnursery.model.Customer;
import com.plantnursery.model.DashboardStats;
import com.plantnursery.model.Order;
import com.plantnursery.model.OrderItem;
import com.plantnursery.model.Plant;
import com.plantnursery.model.Review;
import com.plantnursery.service.AuthService;
import com.plantnursery.service.NurseryService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Embedded Java 17 HttpServer exposing the MySQL-backed NurseryService & AuthService as a JSON REST API
 * for the browser frontend (http://localhost:3000 via Vite proxy).
 */
public class WebApiServer {

    private static final AuthService AUTH_SERVICE = new AuthService();
    private static final NurseryService NURSERY_SERVICE = new NurseryService();
    private static final OrderDAO ORDER_DAO = new OrderDAO();
    private static HttpServer server;

    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (!DBConnection.testConnection()) {
            System.err.println("ERROR: Cannot connect to MySQL at " + DBConnection.getUrl());
            System.exit(1);
        }
        start(port);
        System.out.println("Root & Bloom Java REST API running at http://localhost:" + port + "/api/health");
        Thread.currentThread().join();
    }

    public static synchronized void startIfNotRunning(int port) {
        if (server != null) return;
        try {
            start(port);
        } catch (IOException e) {
            System.err.println("Note: WebApiServer could not bind port " + port + ": " + e.getMessage());
        }
    }

    public static synchronized void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", WebApiServer::handleApi);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
    }

    private static void handleApi(HttpExchange ex) throws IOException {
        addCors(ex);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            return;
        }

        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase();
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());

        try {
            if ("GET".equals(method) && "/api/health".equals(path)) {
                sendJson(ex, 200, Map.of(
                        "status", "ok",
                        "databaseConnected", DBConnection.testConnection(),
                        "databaseUrl", DBConnection.getUrl()
                ));
                return;
            }

            if ("GET".equals(method) && "/api/categories".equals(path)) {
                List<Map<String, Object>> cats = new ArrayList<>();
                for (Category c : NURSERY_SERVICE.getAllCategories()) {
                    cats.add(Map.of(
                            "categoryId", c.getCategoryId(),
                            "categoryName", c.getCategoryName(),
                            "description", c.getDescription() == null ? "" : c.getDescription()
                    ));
                }
                sendJson(ex, 200, cats);
                return;
            }

            // Plants CRUD
            if ("/api/plants".equals(path)) {
                if ("GET".equals(method)) {
                    String search = query.get("search");
                    Integer catId = parseIntOrNull(query.get("categoryId"));
                    BigDecimal minP = parseDecimalOrNull(query.get("minPrice"));
                    BigDecimal maxP = parseDecimalOrNull(query.get("maxPrice"));
                    boolean inStock = "true".equalsIgnoreCase(query.get("inStock"));
                    boolean includeInactive = "true".equalsIgnoreCase(query.get("includeInactive"));
                    String sort = query.getOrDefault("sort", "DEFAULT");
                    List<Plant> plants = NURSERY_SERVICE.searchPlants(search, catId, minP, maxP, inStock, sort, !includeInactive);
                    List<Map<String, Object>> out = new ArrayList<>();
                    for (Plant p : plants) out.add(plantToMap(p));
                    sendJson(ex, 200, out);
                    return;
                }
                if ("POST".equals(method)) {
                    Map<String, Object> body = readJsonBody(ex);
                    Plant p = new Plant();
                    applyPlantFields(p, body, true);
                    String by = str(body.get("updatedBy"), "admin@rootandbloom.com");
                    Plant saved = NURSERY_SERVICE.savePlant(p, by);
                    sendJson(ex, 201, plantToMap(saved));
                    return;
                }
            }

            if (path.startsWith("/api/plants/")) {
                int plantId = Integer.parseInt(path.substring("/api/plants/".length()));
                if ("GET".equals(method)) {
                    Plant p = NURSERY_SERVICE.getPlantById(plantId);
                    if (p == null) { sendError(ex, 404, "Plant not found"); return; }
                    Map<String, Object> map = plantToMap(p);
                    List<Map<String, Object>> revs = new ArrayList<>();
                    for (Review r : NURSERY_SERVICE.getReviewsForPlant(plantId)) {
                        Map<String, Object> rm = new LinkedHashMap<>();
                        rm.put("reviewId", r.getReviewId());
                        rm.put("customerName", r.getCustomerName());
                        rm.put("rating", r.getRating());
                        rm.put("reviewText", r.getReviewText());
                        rm.put("createdAt", String.valueOf(r.getCreatedAt()));
                        revs.add(rm);
                    }
                    map.put("reviews", revs);
                    sendJson(ex, 200, map);
                    return;
                }
                if ("PUT".equals(method)) {
                    Plant existing = NURSERY_SERVICE.getPlantById(plantId);
                    if (existing == null) { sendError(ex, 404, "Plant not found"); return; }
                    Map<String, Object> body = readJsonBody(ex);
                    applyPlantFields(existing, body, false);
                    Plant updated = NURSERY_SERVICE.savePlant(existing, str(body.get("updatedBy"), "admin@rootandbloom.com"));
                    if (body.containsKey("stockQuantity")) {
                        int newStock = toInt(body.get("stockQuantity"));
                        if (newStock != updated.getStockQuantity()) {
                            NURSERY_SERVICE.updatePlantStock(plantId, newStock,
                                    str(body.get("reason"), "Updated via Web Admin"),
                                    str(body.get("updatedBy"), "admin@rootandbloom.com"));
                            updated = NURSERY_SERVICE.getPlantById(plantId);
                        }
                    }
                    sendJson(ex, 200, plantToMap(updated));
                    return;
                }
                if ("DELETE".equals(method)) {
                    boolean hardDeleted = NURSERY_SERVICE.deactivateOrDeletePlant(plantId);
                    sendJson(ex, 200, Map.of("deleted", hardDeleted, "softDeactivated", !hardDeleted));
                    return;
                }
            }

            // Auth
            if ("POST".equals(method) && "/api/auth/register".equals(path)) {
                Map<String, Object> b = readJsonBody(ex);
                Customer c = AUTH_SERVICE.registerCustomer(
                        str(b.get("name"), ""), str(b.get("email"), ""), str(b.get("phone"), ""),
                        str(b.get("password"), ""), str(b.get("confirmPassword"), str(b.get("password"), "")),
                        str(b.get("address"), ""), str(b.get("city"), ""), str(b.get("pincode"), "")
                );
                sendJson(ex, 201, customerToMap(c));
                return;
            }
            if ("POST".equals(method) && "/api/auth/login".equals(path)) {
                Map<String, Object> b = readJsonBody(ex);
                Customer c = AUTH_SERVICE.loginCustomer(str(b.get("email"), ""), str(b.get("password"), ""));
                sendJson(ex, 200, customerToMap(c));
                return;
            }
            if ("POST".equals(method) && "/api/auth/admin-login".equals(path)) {
                Map<String, Object> b = readJsonBody(ex);
                Admin a = AUTH_SERVICE.loginAdmin(str(b.get("email"), ""), str(b.get("password"), ""));
                sendJson(ex, 200, Map.of(
                        "adminId", a.getAdminId(),
                        "name", a.getName(),
                        "email", a.getEmail()
                ));
                return;
            }

            // Orders
            if ("/api/orders".equals(path)) {
                if ("GET".equals(method)) {
                    Integer custId = parseIntOrNull(query.get("customerId"));
                    if (custId == null) { sendError(ex, 400, "customerId is required"); return; }
                    List<Map<String, Object>> out = new ArrayList<>();
                    for (Order o : NURSERY_SERVICE.getCustomerOrders(custId)) out.add(orderToMap(o));
                    sendJson(ex, 200, out);
                    return;
                }
                if ("POST".equals(method)) {
                    Map<String, Object> b = readJsonBody(ex);
                    int customerId = toInt(b.get("customerId"));
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> rawItems = (List<Map<String, Object>>) b.get("items");
                    if (rawItems == null || rawItems.isEmpty()) {
                        sendError(ex, 400, "Order items are required");
                        return;
                    }
                    List<CartItem> cartItems = new ArrayList<>();
                    for (Map<String, Object> ri : rawItems) {
                        int pid = toInt(ri.get("plantId"));
                        int qty = toInt(ri.get("quantity"));
                        Plant plant = NURSERY_SERVICE.getPlantById(pid);
                        if (plant == null) { sendError(ex, 404, "Plant not found: " + pid); return; }
                        cartItems.add(new CartItem(plant, qty));
                    }
                    Order placed = ORDER_DAO.placeOrderTransactional(
                            customerId,
                            str(b.get("deliveryAddress"), ""),
                            str(b.get("city"), ""),
                            str(b.get("pincode"), ""),
                            str(b.get("contactNumber"), ""),
                            str(b.get("paymentMethod"), "Cash on Delivery"),
                            str(b.get("orderNotes"), ""),
                            cartItems
                    );
                    sendJson(ex, 201, orderToMap(placed));
                    return;
                }
            }

            if ("POST".equals(method) && "/api/reviews".equals(path)) {
                Map<String, Object> b = readJsonBody(ex);
                NURSERY_SERVICE.submitReview(
                        toInt(b.get("customerId")),
                        toInt(b.get("plantId")),
                        toInt(b.get("orderId")),
                        toInt(b.get("rating")),
                        str(b.get("reviewText"), "")
                );
                sendJson(ex, 201, Map.of("saved", true));
                return;
            }

            // Admin Endpoints
            if ("GET".equals(method) && "/api/admin/dashboard".equals(path)) {
                DashboardStats s = NURSERY_SERVICE.getDashboardStats();
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("totalPlants", s.getTotalPlants());
                m.put("totalCustomers", s.getTotalCustomers());
                m.put("totalOrders", s.getTotalOrders());
                m.put("pendingOrders", s.getPendingOrders());
                m.put("completedOrders", s.getCompletedOrders());
                m.put("cancelledOrders", s.getCancelledOrders());
                m.put("totalRevenue", s.getTotalRevenue());
                m.put("lowStockPlants", s.getLowStockPlants());
                m.put("monthlySales", s.getMonthlySales());
                m.put("orderStatusCounts", s.getOrderStatusCounts());
                m.put("popularPlants", s.getPopularPlants());
                m.put("inventoryByCategory", s.getInventoryByCategory());
                sendJson(ex, 200, m);
                return;
            }

            if ("GET".equals(method) && "/api/admin/orders".equals(path)) {
                String status = query.getOrDefault("status", "All");
                List<Map<String, Object>> out = new ArrayList<>();
                for (Order o : NURSERY_SERVICE.getAllOrders(status)) out.add(orderToMap(o));
                sendJson(ex, 200, out);
                return;
            }

            if ("PUT".equals(method) && path.startsWith("/api/admin/orders/") && path.endsWith("/status")) {
                String mid = path.substring("/api/admin/orders/".length(), path.length() - "/status".length());
                int orderId = Integer.parseInt(mid);
                Map<String, Object> b = readJsonBody(ex);
                NURSERY_SERVICE.updateOrderStatus(orderId, str(b.get("status"), ""), str(b.get("updatedBy"), "admin@rootandbloom.com"));
                sendJson(ex, 200, Map.of("updated", true));
                return;
            }

            if ("GET".equals(method) && "/api/admin/customers".equals(path)) {
                List<Map<String, Object>> out = new ArrayList<>();
                for (Customer c : NURSERY_SERVICE.getAllCustomers(query.get("search"))) out.add(customerToMap(c));
                sendJson(ex, 200, out);
                return;
            }

            sendError(ex, 404, "Endpoint not found: " + method + " " + path);
        } catch (IllegalArgumentException | IllegalStateException e) {
            sendError(ex, 400, e.getMessage());
        } catch (Exception e) {
            sendError(ex, 500, e.getMessage() != null ? e.getMessage() : "Internal server error");
        }
    }

    private static Map<String, Object> plantToMap(Plant p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("plantId", p.getPlantId());
        m.put("categoryId", p.getCategoryId());
        m.put("categoryName", p.getCategoryName());
        m.put("name", p.getName());
        m.put("description", p.getDescription());
        m.put("price", p.getPrice());
        m.put("stockQuantity", p.getStockQuantity());
        // Map /images/foo.jpg -> /assets/nursery/foo.jpg for the Vite web app
        String img = p.getImagePath() == null ? "" : p.getImagePath();
        if (img.startsWith("/images/")) {
            img = "/assets/nursery/" + img.substring("/images/".length());
        }
        m.put("imagePath", img);
        m.put("wateringRequirements", p.getWateringRequirements());
        m.put("sunlightRequirements", p.getSunlightRequirements());
        m.put("soilRequirements", p.getSoilRequirements());
        m.put("careInstructions", p.getCareInstructions());
        m.put("active", p.isActive());
        m.put("averageRating", p.getAverageRating());
        m.put("reviewCount", p.getReviewCount());
        return m;
    }

    private static Map<String, Object> customerToMap(Customer c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("customerId", c.getCustomerId());
        m.put("name", c.getName());
        m.put("email", c.getEmail());
        m.put("phone", c.getPhone());
        m.put("address", c.getAddress());
        m.put("city", c.getCity());
        m.put("pincode", c.getPincode());
        return m;
    }

    private static Map<String, Object> orderToMap(Order o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orderId", o.getOrderId());
        m.put("customerId", o.getCustomerId());
        m.put("customerName", o.getCustomerName());
        m.put("customerEmail", o.getCustomerEmail());
        m.put("orderDate", String.valueOf(o.getOrderDate()));
        m.put("totalAmount", o.getTotalAmount());
        m.put("deliveryAddress", o.getDeliveryAddress());
        m.put("city", o.getCity());
        m.put("pincode", o.getPincode());
        m.put("contactNumber", o.getContactNumber());
        m.put("paymentMethod", o.getPaymentMethod());
        m.put("paymentStatus", o.getPaymentStatus());
        m.put("orderStatus", o.getOrderStatus());
        m.put("orderNotes", o.getOrderNotes() == null ? "" : o.getOrderNotes());
        List<Map<String, Object>> items = new ArrayList<>();
        for (OrderItem oi : o.getItems()) {
            Map<String, Object> im = new LinkedHashMap<>();
            im.put("plantId", oi.getPlantId());
            im.put("plantName", oi.getPlantName());
            im.put("quantity", oi.getQuantity());
            im.put("unitPrice", oi.getUnitPrice());
            im.put("subtotal", oi.getSubtotal());
            items.add(im);
        }
        m.put("items", items);
        return m;
    }

    private static void applyPlantFields(Plant p, Map<String, Object> b, boolean isNew) {
        if (b.containsKey("name")) p.setName(str(b.get("name"), ""));
        if (b.containsKey("categoryId")) p.setCategoryId(toInt(b.get("categoryId")));
        if (b.containsKey("description")) p.setDescription(str(b.get("description"), ""));
        if (b.containsKey("price")) p.setPrice(new BigDecimal(String.valueOf(b.get("price"))));
        if (isNew && b.containsKey("stockQuantity")) p.setStockQuantity(toInt(b.get("stockQuantity")));
        if (b.containsKey("imagePath")) {
            String img = str(b.get("imagePath"), "/images/cat-indoor.jpg");
            if (img.startsWith("/assets/nursery/")) {
                img = "/images/" + img.substring("/assets/nursery/".length());
            }
            p.setImagePath(img);
        }
        if (b.containsKey("wateringRequirements")) p.setWateringRequirements(str(b.get("wateringRequirements"), ""));
        if (b.containsKey("sunlightRequirements")) p.setSunlightRequirements(str(b.get("sunlightRequirements"), ""));
        if (b.containsKey("soilRequirements")) p.setSoilRequirements(str(b.get("soilRequirements"), ""));
        if (b.containsKey("careInstructions")) p.setCareInstructions(str(b.get("careInstructions"), ""));
        if (b.containsKey("active")) p.setActive(Boolean.TRUE.equals(b.get("active")));
    }

    private static Map<String, Object> readJsonBody(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            String raw = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return JsonUtils.parseObject(raw);
        }
    }

    private static void sendJson(HttpExchange ex, int status, Object payload) throws IOException {
        byte[] bytes = JsonUtils.toJson(payload).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendError(HttpExchange ex, int status, String message) throws IOException {
        sendJson(ex, status, Map.of("error", message == null ? "Error" : message));
    }

    private static void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) return map;
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String k = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static String str(Object o, String def) {
        return o == null ? def : String.valueOf(o);
    }

    private static int toInt(Object o) {
        if (o instanceof Number n) return n.intValue();
        return Integer.parseInt(String.valueOf(o));
    }

    private static Integer parseIntOrNull(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    private static BigDecimal parseDecimalOrNull(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.trim()); } catch (NumberFormatException e) { return null; }
    }
}
