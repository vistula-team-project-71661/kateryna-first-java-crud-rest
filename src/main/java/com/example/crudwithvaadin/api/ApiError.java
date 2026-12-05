package com.example.crudwithvaadin.api;

import java.time.OffsetDateTime;
import java.util.Map;

/** JSON body returned for every error answer of the REST API. */
public record ApiError(
		OffsetDateTime timestamp,
		int status,
		String error,
		String message,
		String path,
		Map<String, String> fieldErrors) {
}
