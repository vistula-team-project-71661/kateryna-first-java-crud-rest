package com.example.crudwithvaadin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	/** Used by the filter field of the Vaadin user interface. */
	List<Customer> findByLastNameStartsWithIgnoreCase(String lastName);

	/** Used by GET /api/customers?name=... : matches first name or last name. */
	List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
			String firstName, String lastName);
}
