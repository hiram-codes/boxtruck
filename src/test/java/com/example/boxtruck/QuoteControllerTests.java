package com.example.boxtruck;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
}
