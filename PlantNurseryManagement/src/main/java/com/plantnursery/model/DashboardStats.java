package com.plantnursery.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardStats {
    private int totalPlants;
    private int totalCustomers;
    private int totalOrders;
    private int pendingOrders;
    private int completedOrders;
    private int cancelledOrders;
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private int lowStockPlants;

    private Map<String, BigDecimal> monthlySales = new LinkedHashMap<>();
    private Map<String, Integer> orderStatusCounts = new LinkedHashMap<>();
    private Map<String, Integer> popularPlants = new LinkedHashMap<>();
    private Map<String, Integer> inventoryByCategory = new LinkedHashMap<>();

    public int getTotalPlants() { return totalPlants; }
    public void setTotalPlants(int totalPlants) { this.totalPlants = totalPlants; }

    public int getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(int totalCustomers) { this.totalCustomers = totalCustomers; }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

    public int getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(int pendingOrders) { this.pendingOrders = pendingOrders; }

    public int getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(int completedOrders) { this.completedOrders = completedOrders; }

    public int getCancelledOrders() { return cancelledOrders; }
    public void setCancelledOrders(int cancelledOrders) { this.cancelledOrders = cancelledOrders; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public int getLowStockPlants() { return lowStockPlants; }
    public void setLowStockPlants(int lowStockPlants) { this.lowStockPlants = lowStockPlants; }

    public Map<String, BigDecimal> getMonthlySales() { return monthlySales; }
    public void setMonthlySales(Map<String, BigDecimal> monthlySales) { this.monthlySales = monthlySales; }

    public Map<String, Integer> getOrderStatusCounts() { return orderStatusCounts; }
    public void setOrderStatusCounts(Map<String, Integer> orderStatusCounts) { this.orderStatusCounts = orderStatusCounts; }

    public Map<String, Integer> getPopularPlants() { return popularPlants; }
    public void setPopularPlants(Map<String, Integer> popularPlants) { this.popularPlants = popularPlants; }

    public Map<String, Integer> getInventoryByCategory() { return inventoryByCategory; }
    public void setInventoryByCategory(Map<String, Integer> inventoryByCategory) { this.inventoryByCategory = inventoryByCategory; }
}
