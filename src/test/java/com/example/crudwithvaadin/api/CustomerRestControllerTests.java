package com.example.crudwithvaadin.api;

import com.example.crudwithvaadin.Customer;
import com.example.crudwithvaadin.CustomerRepository;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests of the customer REST API: the five CRUD endpoints, filtering by name
 * and the status codes returned for wrong requests.
 * <p>
 * Every test runs in a transaction that is rolled back afterwards, so the tests
 * do not influence each other.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerRestControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CustomerRepository repository;

	@Test
	void shouldReturnAllCustomersAsJson() throws Exception {
		long count = repository.count();

		mockMvc.perform(get("/api/customers"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.length()").value((int) count));
	}

	@Test
	void shouldReturnSingleCustomerById() throws Exception {
		Customer saved = repository.save(new Customer("Ada", "Lovelace", "ada@example.com"));

		mockMvc.perform(get("/api/customers/{id}", saved.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(saved.getId()))
				.andExpect(jsonPath("$.firstName").value("Ada"))
				.andExpect(jsonPath("$.lastName").value("Lovelace"))
				.andExpect(jsonPath("$.email").value("ada@example.com"));
	}

	@Test
	void shouldReturnNotFoundForUnknownId() throws Exception {
		mockMvc.perform(get("/api/customers/{id}", 999999))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Customer with id 999999 not found"));
	}

	@Test
	void shouldReturnBadRequestForIdThatIsNotANumber() throws Exception {
		mockMvc.perform(get("/api/customers/{id}", "abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void shouldFilterCustomersByName() throws Exception {
		repository.save(new Customer("Josh", "Long", "josh.long@example.com"));
		repository.save(new Customer("Longin", "Smith", "longin.smith@example.com"));

		mockMvc.perform(get("/api/customers").param("name", "long"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void shouldReturnEmptyArrayWhenNoCustomerMatchesTheFilter() throws Exception {
		mockMvc.perform(get("/api/customers").param("name", "nobody-has-this-name"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void shouldCreateCustomerAndReturnCreated() throws Exception {
		String body = """
				{"firstName":"Grace","lastName":"Hopper","email":"grace.hopper@example.com"}
				""";

		mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.firstName").value("Grace"))
				.andExpect(jsonPath("$.email").value("grace.hopper@example.com"));
	}

	@Test
	void shouldReturnBadRequestWhenCreatingCustomerWithInvalidData() throws Exception {
		String body = """
				{"firstName":"","lastName":"Hopper","email":"not-an-email"}
				""";

		mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.fieldErrors.firstName").exists())
				.andExpect(jsonPath("$.fieldErrors.email").exists());
	}

	@Test
	void shouldReturnBadRequestWhenBodyIsNotJson() throws Exception {
		mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void shouldUpdateExistingCustomer() throws Exception {
		Customer saved = repository.save(new Customer("Alan", "Turing", "alan@example.com"));
		String body = """
				{"firstName":"Alan","lastName":"Turing","email":"alan.turing@example.com"}
				""";

		mockMvc.perform(put("/api/customers/{id}", saved.getId())
						.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(saved.getId()))
				.andExpect(jsonPath("$.email").value("alan.turing@example.com"));
	}

	@Test
	void shouldReturnNotFoundWhenUpdatingUnknownCustomer() throws Exception {
		String body = """
				{"firstName":"Alan","lastName":"Turing","email":"alan.turing@example.com"}
				""";

		mockMvc.perform(put("/api/customers/{id}", 999999)
						.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isNotFound());
	}

	@Test
	void shouldDeleteExistingCustomerAndReturnNoContent() throws Exception {
		Customer saved = repository.save(new Customer("Edsger", "Dijkstra", "edsger@example.com"));

		mockMvc.perform(delete("/api/customers/{id}", saved.getId()))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/customers/{id}", saved.getId()))
				.andExpect(status().isNotFound());
	}

	@Test
	void shouldReturnNotFoundWhenDeletingUnknownCustomer() throws Exception {
		mockMvc.perform(delete("/api/customers/{id}", 999999))
				.andExpect(status().isNotFound());
	}

}
