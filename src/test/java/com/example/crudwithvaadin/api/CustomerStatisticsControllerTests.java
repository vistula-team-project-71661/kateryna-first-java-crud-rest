package com.example.crudwithvaadin.api;

import com.example.crudwithvaadin.Customer;
import com.example.crudwithvaadin.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerStatisticsControllerTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CustomerRepository repository;

    @Test
    void countsCurrentCustomersOnEveryRequest() throws Exception {
        long initialCount = repository.count();
        expectCount(initialCount);
        Customer customer = repository.saveAndFlush(new Customer("Ada", "Lovelace", "ada@example.com"));
        expectCount(initialCount + 1);
        repository.delete(customer);
        expectCount(initialCount);
    }

    private void expectCount(long count) throws Exception {
        mvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value((int) count))
                .andExpect(jsonPath("$.contributorStudentId").value("71661"));
    }
}
