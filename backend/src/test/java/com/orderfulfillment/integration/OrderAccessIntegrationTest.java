package com.orderfulfillment.integration;

import com.orderfulfillment.repository.AppUserRepository;
import com.orderfulfillment.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs the real app (security filters, controllers, services, H2) against the dev-profile seed data:
 * product 1 (Laptop) is stocked in warehouse 1, and user "customer"/"customer" owns "Demo Customer".
 */
@SpringBootTest
@AutoConfigureMockMvc
class OrderAccessIntegrationTest {

    private static final long LAPTOP = 1L;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private AppUserRepository userRepository;

    // ---- helpers -------------------------------------------------------------------------

    private static String group(String body, String regex) {
        Matcher m = Pattern.compile(regex).matcher(body);
        assertTrue(m.find(), "no match for " + regex + " in " + body);
        return m.group(1);
    }

    private String loginAs(String username, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return group(body, "\"token\":\"([^\"]+)\"");
    }

    private MvcResult register(String username, String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"email\":\"" + email
                                + "\",\"password\":\"" + password + "\"}"))
                .andReturn();
    }

    private String registerNewCustomer() throws Exception {
        String name = "user" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult result = register(name, name + "@example.com", "secret1");
        assertEquals(200, result.getResponse().getStatus());
        return group(result.getResponse().getContentAsString(), "\"token\":\"([^\"]+)\"");
    }

    /** Places an order as a customer. The customerId is deliberately wrong: the server must ignore it. */
    private long placeOrder(String token, int quantity) throws Exception {
        String body = mvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":999,\"shippingAddress\":\"1 Test St\","
                                + "\"items\":[{\"productId\":" + LAPTOP + ",\"quantity\":" + quantity + "}]}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(group(body, "\"id\":(\\d+)"));
    }

    private int reservedLaptops() {
        return inventoryRepository.findByProductIdAndWarehouseId(LAPTOP, 1L).get(0).getReservedQuantity();
    }

    // ---- customer scoping ----------------------------------------------------------------

    @Test
    void customerCannotSeeOrCancelAnotherCustomersOrder() throws Exception {
        String owner = loginAs("customer", "customer");
        long orderId = placeOrder(owner, 1);
        String intruder = registerNewCustomer();

        mvc.perform(get("/api/orders/" + orderId).header("Authorization", "Bearer " + intruder))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/orders/" + orderId + "/cancel").header("Authorization", "Bearer " + intruder))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/shipments/order/" + orderId).header("Authorization", "Bearer " + intruder))
                .andExpect(status().isNotFound());

        // The owner still can.
        mvc.perform(get("/api/orders/" + orderId).header("Authorization", "Bearer " + owner))
                .andExpect(status().isOk());
        mvc.perform(post("/api/orders/" + orderId + "/cancel").header("Authorization", "Bearer " + owner))
                .andExpect(status().isNoContent());
    }

    @Test
    void customerOrdersAreAlwaysPlacedForTheirOwnRecord() throws Exception {
        String token = registerNewCustomer();
        long orderId = placeOrder(token, 1); // request claimed customerId 999

        String order = mvc.perform(get("/api/orders/" + orderId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(order.contains("\"customerId\":999"));

        mvc.perform(post("/api/orders/" + orderId + "/cancel").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void customerCannotUseStaffEndpoints() throws Exception {
        String token = loginAs("customer", "customer");

        mvc.perform(get("/api/customers").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/inventory").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/orders/1/status?status=CONFIRMED").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    // ---- concurrency ---------------------------------------------------------------------

    @Test
    void concurrentCancelsReleaseReservedStockExactlyOnce() throws Exception {
        String token = loginAs("customer", "customer");
        // Another open order keeps 5 units reserved. Releasing stock is clamped at zero, so without
        // it a double release would be invisible; with it, a double release drops below the baseline.
        long keeperId = placeOrder(token, 5);
        int baseline = reservedLaptops();
        long orderId = placeOrder(token, 3);
        assertEquals(baseline + 3, reservedLaptops());

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> calls = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            calls.add(pool.submit(() -> {
                go.await();
                return mvc.perform(post("/api/orders/" + orderId + "/cancel")
                                .header("Authorization", "Bearer " + token))
                        .andReturn().getResponse().getStatus();
            }));
        }
        go.countDown();

        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> call : calls) {
            statuses.add(call.get(30, TimeUnit.SECONDS));
        }
        pool.shutdown();
        Collections.sort(statuses);

        // Cancelling an already-cancelled order is an idempotent no-op, so both calls succeed.
        assertEquals(List.of(204, 204), statuses);
        assertEquals(baseline, reservedLaptops(), "stock must be released once, not twice");

        mvc.perform(post("/api/orders/" + keeperId + "/cancel").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    // ---- authentication ------------------------------------------------------------------

    @Test
    void tokenForADeletedUserIsRejectedWithA401() throws Exception {
        String name = "gone" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult result = register(name, name + "@example.com", "secret1");
        String token = group(result.getResponse().getContentAsString(), "\"token\":\"([^\"]+)\"");

        mvc.perform(get("/api/orders").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        userRepository.delete(userRepository.findByUsername(name).orElseThrow());

        mvc.perform(get("/api/orders").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestsWithoutATokenGetA401() throws Exception {
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
    }

    // ---- registration --------------------------------------------------------------------

    @Test
    void registrationValidatesInputAndRejectsDuplicates() throws Exception {
        String name = "reg" + UUID.randomUUID().toString().substring(0, 8);

        assertEquals(400, register("ab", name + "@example.com", "secret1").getResponse().getStatus(), "short username");
        assertEquals(400, register(name, "not-an-email", "secret1").getResponse().getStatus(), "bad email");
        assertEquals(400, register(name, name + "@example.com", "123").getResponse().getStatus(), "short password");

        assertEquals(200, register(name, name + "@example.com", "secret1").getResponse().getStatus());
        assertEquals(409, register(name, "other-" + name + "@example.com", "secret1").getResponse().getStatus(), "username taken");
        assertEquals(409, register("other" + name, name + "@example.com", "secret1").getResponse().getStatus(), "email taken");
        assertEquals(409, register("hijack" + name, "customer@test.com", "secret1").getResponse().getStatus(),
                "an existing customer's email cannot be claimed");
    }
}
