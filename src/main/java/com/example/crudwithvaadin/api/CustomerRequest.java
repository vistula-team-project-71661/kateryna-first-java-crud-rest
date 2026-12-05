package com.example.crudwithvaadin.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body of POST /api/customers and PUT /api/customers/{id}.
 * <p>
 * A separate type is used instead of the entity so that a client cannot set the
 * generated identifier, and so that validation rules live next to the API.
 * A violated rule is answered with 400 Bad Request.
 */
public record CustomerRequest(

		@NotBlank(message = "firstName must not be blank")
		@Size(max = 100, message = "firstName must be at most 100 characters")
		String firstName,

		@NotBlank(message = "lastName must not be blank")
		@Size(max = 100, message = "lastName must be at most 100 characters")
		String lastName,

		@NotBlank(message = "email must not be blank")
		@Email(message = "email must be a valid email address")
		@Size(max = 200, message = "email must be at most 200 characters")
		String email) {
}
