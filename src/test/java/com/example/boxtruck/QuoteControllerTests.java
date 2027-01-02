package com.example.boxtruck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class QuoteControllerTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private QuoteRepository quotes;

    @BeforeEach
    void emptyDatabase() {
        quotes.deleteAll();
    }

    private ResultActions sendQuote(int pallets, String phone) throws Exception {
        String json = """
                {"contactName":"Sam Lee","phone":"%s","email":"sam@example.com",
                 "pickupAddress":"12 Oak St","deliveryAddress":"90 Pine Ave",
                 "pickupDate":"%s","timeWindow":"MORNING","palletCount":%d,"weightLbs":4200}
                """.formatted(phone, LocalDate.now().plusDays(7), pallets);
        return mvc.perform(post("/quotes").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void savesAGoodQuote() throws Exception {
        sendQuote(12, "555-0100").andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber());
        mvc.perform(get("/quotes").with(httpBasic("admin", "test-password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].weightLbs").value(4200.0));
    }

    @Test
    void rejectsTooManyPallets() throws Exception {
        sendQuote(13, "555-0100").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.palletCount").exists());
    }

    @Test
    void rejectsAMissingPhoneNumber() throws Exception {
        sendQuote(6, "").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.phone").value("Please enter a phone number"));
    }

    @Test
    void hidesQuotesFromVisitors() throws Exception {
        mvc.perform(get("/quotes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/quotes/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/quotes").with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    void returns404ForAMissingQuote() throws Exception {
        mvc.perform(get("/quotes/999").with(httpBasic("admin", "test-password")))
                .andExpect(status().isNotFound());
    }

    private ResultActions changeStatus(Long id, String status) throws Exception {
        return mvc.perform(patch("/quotes/" + id + "/status")
                .with(httpBasic("admin", "test-password"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"" + status + "\"}"));
    }

    @Test
    void newQuotesStartAsNewEvenIfTheCustomerSaysOtherwise() throws Exception {
        String json = """
                {"contactName":"Sam Lee","phone":"555-0100","email":"sam@example.com",
                 "pickupAddress":"12 Oak St","deliveryAddress":"90 Pine Ave",
                 "pickupDate":"%s","timeWindow":"MORNING","palletCount":6,"weightLbs":4200,
                 "status":"BOOKED","notes":"from customer"}
                """.formatted(LocalDate.now().plusDays(7));
        mvc.perform(post("/quotes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.notes").isEmpty());
    }

    @Test
    void adminCanChangeAStatusEvenAfterThePickupDate() throws Exception {
        sendQuote(6, "555-0100");
        Quote quote = quotes.findAll().get(0);
        quote.setPickupDate(LocalDate.now().minusDays(1));
        quotes.save(quote);

        changeStatus(quote.getId(), "BOOKED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BOOKED"));
    }

    @Test
    void rejectsAMadeUpStatus() throws Exception {
        sendQuote(6, "555-0100");
        changeStatus(quotes.findAll().get(0).getId(), "BANANA").andExpect(status().isBadRequest());
    }

    @Test
    void visitorsCannotChangeAStatus() throws Exception {
        mvc.perform(patch("/quotes/1/status").contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"BOOKED\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void cannotBookTheSameSlotTwice() throws Exception {
        sendQuote(6, "555-0100");
        sendQuote(3, "555-0101");
        Long first = quotes.findAll().get(0).getId();
        Long second = quotes.findAll().get(1).getId();

        changeStatus(first, "BOOKED").andExpect(status().isOk());
        changeStatus(second, "BOOKED").andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());

        // Declining the first job frees the truck for the second.
        changeStatus(first, "DECLINED").andExpect(status().isOk());
        changeStatus(second, "BOOKED").andExpect(status().isOk());
    }

    @Test
    void canBookTheTruckOnDifferentDays() throws Exception {
        sendQuote(6, "555-0100");
        sendQuote(3, "555-0101");
        Quote second = quotes.findAll().get(1);
        second.setPickupDate(LocalDate.now().plusDays(8));
        quotes.save(second);

        changeStatus(quotes.findAll().get(0).getId(), "BOOKED").andExpect(status().isOk());
        changeStatus(second.getId(), "BOOKED").andExpect(status().isOk());
    }

    @Test
    void theDatabaseItselfRefusesADoubleBooking() throws Exception {
        sendQuote(6, "555-0100");
        sendQuote(3, "555-0101");
        Quote first = quotes.findAll().get(0);
        Quote second = quotes.findAll().get(1);

        // Skips BookingService, to prove the database rule works by itself.
        first.setStatus(QuoteStatus.BOOKED);
        quotes.saveAndFlush(first);
        second.setStatus(QuoteStatus.BOOKED);
        assertThrows(DataIntegrityViolationException.class, () -> quotes.saveAndFlush(second));
    }

    @Test
    void canBookTheMorningAndAfternoonOfOneDay() throws Exception {
        sendQuote(6, "555-0100");
        sendQuote(3, "555-0101");
        Quote second = quotes.findAll().get(1);
        second.setTimeWindow(TimeWindow.AFTERNOON);
        quotes.save(second);

        changeStatus(quotes.findAll().get(0).getId(), "BOOKED").andExpect(status().isOk());
        changeStatus(second.getId(), "BOOKED").andExpect(status().isOk());
    }

    @Test
    void asksForATimeWindow() throws Exception {
        mvc.perform(post("/quotes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timeWindow").exists());
    }

    @Test
    void ignoresSpamBots() throws Exception {
        String json = """
                {"contactName":"Bot","phone":"1","email":"bot@example.com","pickupAddress":"a",
                 "deliveryAddress":"b","pickupDate":"%s","timeWindow":"MORNING","palletCount":1,
                 "weightLbs":1,"website":"http://spam.example"}
                """.formatted(LocalDate.now().plusDays(7));
        mvc.perform(post("/quotes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        assertEquals(0, quotes.count());
    }

    @Test
    void onlyTheAdminCanSaveNotes() throws Exception {
        sendQuote(6, "555-0100");
        Long id = quotes.findAll().get(0).getId();
        String json = "{\"notes\":\"Call after 3pm\"}";

        mvc.perform(patch("/quotes/" + id + "/notes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch("/quotes/" + id + "/notes").with(httpBasic("admin", "test-password"))
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes").value("Call after 3pm"));
    }

    @Test
    void staysLoggedInWithACookieUntilLogOut() throws Exception {
        Cookie login = mvc.perform(get("/quotes").with(httpBasic("admin", "test-password")))
                .andReturn().getResponse().getCookie("admin-login");
        assertTrue(login.isHttpOnly());
        assertEquals("Strict", login.getAttribute("SameSite"));

        mvc.perform(get("/quotes").cookie(login)).andExpect(status().isOk());
        mvc.perform(get("/quotes").cookie(new Cookie("admin-login", "made-up"))).andExpect(status().isUnauthorized());
        mvc.perform(post("/logout").cookie(login)).andExpect(status().isOk())
                .andExpect(cookie().maxAge("admin-login", 0));
    }

    @Test
    void visitorsNeverGetALoginCookie() throws Exception {
        sendQuote(6, "555-0100").andExpect(cookie().doesNotExist("admin-login"));
        mvc.perform(get("/quotes").with(httpBasic("admin", "wrong")))
                .andExpect(status().isUnauthorized());
    }
}
