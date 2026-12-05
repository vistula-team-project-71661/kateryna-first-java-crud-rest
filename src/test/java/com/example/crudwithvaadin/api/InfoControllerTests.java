package com.example.crudwithvaadin.api;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests of GET /api/info. */
@SpringBootTest
@AutoConfigureMockMvc
class InfoControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldReturnApplicationInformation() throws Exception {
		mockMvc.perform(get("/api/info"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.studentId").value("72354"))
				.andExpect(jsonPath("$.applicationName").value("First Java CRUD REST"))
				.andExpect(jsonPath("$.version").value(not(emptyString())));
	}

}
