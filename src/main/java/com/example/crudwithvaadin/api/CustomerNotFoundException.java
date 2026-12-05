package com.example.crudwithvaadin.api;

/** Thrown when no customer exists for the requested identifier. */
public class CustomerNotFoundException extends RuntimeException {

	public CustomerNotFoundException(Long id) {
		super("Customer with id " + id + " not found");
	}
}
