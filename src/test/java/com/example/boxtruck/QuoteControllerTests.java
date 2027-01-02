package com.example.boxtruck;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
                 "pickupDate":"%s","palletCount":%d,"weightLbs":4200}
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
                 "pickupDate":"%s","palletCount":6,"weightLbs":4200,"status":"BOOKED"}
                """.formatted(LocalDate.now().plusDays(7));
        mvc.perform(post("/quotes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"));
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
    void cannotBookTheTruckTwiceOnTheSameDay() throws Exception {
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
}
