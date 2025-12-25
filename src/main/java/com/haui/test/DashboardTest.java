package com.haui.test;

import com.haui.dao.OrderDao;
import com.haui.dao.impl.OrderDaoImpl;
import com.haui.dto.ProductStat;
import com.haui.tools.CacheManager;

import java.util.List;
import java.util.Map;

/**
 * Test cases for Dashboard functionality
 * Tests DAO layer, caching, and data integrity
 * 
 * HOW TO RUN:
 * 1. Make sure database is running and populated with test data
 * 2. Run this class as Java Application
 * 3. Check console output for test results
 * 
 * EXPECTED RESULTS:
 * - All tests should pass (✓)
 * - Cache should work correctly (HIT/MISS)
 * - Data should be consistent
 */
public class DashboardTest {

    private static final OrderDao orderDao = new OrderDaoImpl();
    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("DASHBOARD FUNCTIONALITY TEST SUITE");
        System.out.println("=".repeat(60));
        System.out.println();

        // Run all tests
        testRevenueByMonth();
        testTopSellingProducts();
        testRecentOrders();
        testTopCustomers();
        testRecentCustomers();
        testTotalOrders();
        testTotalCustomers();
        testWeeklyRevenue();
        testTotalProductViews();
        testAverageRating();
        testGrossProfit();
        testInventoryValue();
        testCancellationRate();
        testCacheManager();

        // Print summary
        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println("TEST SUMMARY");
        System.out.println("=".repeat(60));
        System.out.println("✓ Passed: " + passedTests);
        System.out.println("✗ Failed: " + failedTests);
        System.out.println("Total: " + (passedTests + failedTests));
        System.out.println("Success Rate: " + (passedTests * 100.0 / (passedTests + failedTests)) + "%");
        System.out.println("=".repeat(60));
    }

    private static void testRevenueByMonth() {
        System.out.println("Test 1: Revenue By Month");
        try {
            Map<Integer, Double> revenue = orderDao.getRevenueByMonth();
            assert revenue != null : "Revenue map should not be null";
            assert revenue.size() == 12 : "Should have 12 months";
            System.out.println("✓ PASSED - Revenue data: " + revenue.size() + " months");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testTopSellingProducts() {
        System.out.println("Test 2: Top Selling Products");
        try {
            List<ProductStat> products = orderDao.getTopSellingProducts(5);
            assert products != null : "Products list should not be null";
            assert products.size() <= 5 : "Should return max 5 products";
            System.out.println("✓ PASSED - Found " + products.size() + " top products");
            for (ProductStat p : products) {
                System.out.println("  - " + p.getName() + ": " + p.getTotalSold() + " sold");
            }
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testRecentOrders() {
        System.out.println("Test 3: Recent Orders");
        try {
            List<com.haui.dto.CartDetails> orders = orderDao.getRecentOrders(6);
            assert orders != null : "Orders list should not be null";
            assert orders.size() <= 6 : "Should return max 6 orders";
            System.out.println("✓ PASSED - Found " + orders.size() + " recent orders");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testTopCustomers() {
        System.out.println("Test 4: Top Customers");
        try {
            List<ProductStat> customers = orderDao.getTopCustomers(5);
            assert customers != null : "Customers list should not be null";
            assert customers.size() <= 5 : "Should return max 5 customers";
            System.out.println("✓ PASSED - Found " + customers.size() + " top customers");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testRecentCustomers() {
        System.out.println("Test 5: Recent Customers");
        try {
            List<com.haui.entity.User> customers = orderDao.getRecentCustomers(5);
            assert customers != null : "Customers list should not be null";
            assert customers.size() <= 5 : "Should return max 5 customers";
            System.out.println("✓ PASSED - Found " + customers.size() + " recent customers");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testTotalOrders() {
        System.out.println("Test 6: Total Orders");
        try {
            int total = orderDao.getTotalOrders();
            assert total >= 0 : "Total orders should be non-negative";
            System.out.println("✓ PASSED - Total orders: " + total);
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testTotalCustomers() {
        System.out.println("Test 7: Total Customers");
        try {
            int total = orderDao.getTotalCustomers();
            assert total >= 0 : "Total customers should be non-negative";
            System.out.println("✓ PASSED - Total customers: " + total);
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testWeeklyRevenue() {
        System.out.println("Test 8: Weekly Revenue");
        try {
            Map<String, Double> revenue = orderDao.getWeeklyRevenue();
            assert revenue != null : "Weekly revenue should not be null";
            System.out.println("✓ PASSED - Weekly revenue data: " + revenue.size() + " days");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testTotalProductViews() {
        System.out.println("Test 9: Total Product Views");
        try {
            int views = orderDao.getTotalProductViews();
            assert views >= 0 : "Views should be non-negative";
            System.out.println("✓ PASSED - Total views: " + views);
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testAverageRating() {
        System.out.println("Test 10: Average Rating");
        try {
            double rating = orderDao.getAverageRating();
            assert rating >= 0 && rating <= 5 : "Rating should be between 0 and 5";
            System.out.println("✓ PASSED - Average rating: " + rating);
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testGrossProfit() {
        System.out.println("Test 11: Gross Profit");
        try {
            double profit = orderDao.getGrossProfit();
            assert profit >= 0 : "Profit should be non-negative";
            System.out.println("✓ PASSED - Gross profit: $" + profit);
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testInventoryValue() {
        System.out.println("Test 12: Inventory Value");
        try {
            double value = orderDao.getInventoryValue();
            assert value >= 0 : "Inventory value should be non-negative";
            System.out.println("✓ PASSED - Inventory value: $" + value);
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testCancellationRate() {
        System.out.println("Test 13: Cancellation Rate");
        try {
            double rate = orderDao.getCancellationRate();
            assert rate >= 0 && rate <= 100 : "Rate should be between 0 and 100";
            System.out.println("✓ PASSED - Cancellation rate: " + rate + "%");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            failedTests++;
        }
        System.out.println();
    }

    private static void testCacheManager() {
        System.out.println("Test 14: Cache Manager");
        try {
            // Clear cache first
            CacheManager.clear();

            // Test cache miss
            Object cached = CacheManager.get("test_key");
            assert cached == null : "Should be cache miss";

            // Test cache put and get
            CacheManager.put("test_key", "test_value", 60);
            cached = CacheManager.get("test_key");
            assert cached != null : "Should be cache hit";
            assert cached.equals("test_value") : "Value should match";

            // Test cache expiration
            CacheManager.put("expire_key", "expire_value", 1);
            Thread.sleep(1100); // Wait for expiration
            cached = CacheManager.get("expire_key");
            assert cached == null : "Should be expired";

            // Test cache stats
            Map<String, Object> stats = CacheManager.getStats();
            assert stats != null : "Stats should not be null";

            System.out.println("✓ PASSED - Cache manager working correctly");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ FAILED - " + e.getMessage());
            e.printStackTrace();
            failedTests++;
        }
        System.out.println();
    }
}
