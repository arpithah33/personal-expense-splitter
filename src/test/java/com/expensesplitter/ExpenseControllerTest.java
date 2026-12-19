package com.expensesplitter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {
    @Autowired MockMvc mvc;

    @Test void homePageLoads() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
    }
    @Test void calculatesRupeeSettlement() throws Exception {
        mvc.perform(post("/split").param("participants","Asha, Rahul, Kiran")
                .param("totalAmount","900").param("paidBy","Asha"))
                .andExpect(status().isOk()).andExpect(view().name("result"))
                .andExpect(model().attribute("formattedTotal","900.00"))
                .andExpect(model().attribute("formattedShare","300.00"));
    }
    @Test void showsValidationErrorForNegativeExpense() throws Exception {
        mvc.perform(post("/split").param("participants","Asha, Rahul")
                .param("totalAmount","-10").param("paidBy","Asha"))
                .andExpect(status().isOk()).andExpect(view().name("index"))
                .andExpect(model().attributeExists("error"));
    }
}
