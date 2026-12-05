package com.example.crudwithvaadin.api;

import java.net.URI;
import java.util.List;

import com.example.crudwithvaadin.Customer;
import com.example.crudwithvaadin.CustomerRepository;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API for customers. Exchanges JSON and works on the same repository as
 * the Vaadin user interface.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

	private final CustomerRepository repository;

	public CustomerRestController(CustomerRepository repository) {
		this.repository = repository;
	}

	/**
	 * GET /api/customers returns every customer, GET /api/customers?name=John
	 * returns the customers whose first or last name contains the given text.
	 * Answers 200 OK, with an empty array when nothing matches.
	 */
	@GetMapping
	public List<Customer> findAll(@RequestParam(required = false) String name) {
		if (!StringUtils.hasText(name)) {
			return repository.findAll();
		}
		return repository
				.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
	}

	/** GET /api/customers/{id} : 200 OK, or 404 Not Found. */
	@GetMapping("/{id}")
	public Customer findById(@PathVariable Long id) {
		return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
	}

	/** POST /api/customers : 201 Created with a Location header, or 400 Bad Request. */
	@PostMapping
	public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
		Customer saved = repository.save(
				new Customer(request.firstName(), request.lastName(), request.email()));
		return ResponseEntity.created(URI.create("/api/customers/" + saved.getId())).body(saved);
	}

	/** PUT /api/customers/{id} : 200 OK, 400 Bad Request, or 404 Not Found. */
	@PutMapping("/{id}")
	public Customer update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
		Customer customer = repository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException(id));
		customer.setFirstName(request.firstName());
		customer.setLastName(request.lastName());
		customer.setEmail(request.email());
		return repository.save(customer);
	}

	/** DELETE /api/customers/{id} : 204 No Content, or 404 Not Found. */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		if (!repository.existsById(id)) {
			throw new CustomerNotFoundException(id);
		}
		repository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}
