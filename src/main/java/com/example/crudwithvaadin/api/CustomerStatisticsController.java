package com.example.crudwithvaadin.api;

import com.example.crudwithvaadin.CustomerRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerStatisticsController {

    private final CustomerRepository repository;

    public CustomerStatisticsController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/customers/statistics")
    public CustomerStatistics statistics() {
        return new CustomerStatistics(repository.count(), "71661");
    }

    public record CustomerStatistics(long totalCustomers, String contributorStudentId) {
    }
}
