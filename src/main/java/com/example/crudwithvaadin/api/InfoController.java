package com.example.crudwithvaadin.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/info : information about the running application. The values come
 * from application.properties and the endpoint needs no authentication.
 */
@RestController
public class InfoController {

	private final AppInfo appInfo;

	public InfoController(
			@Value("${app.student-id}") String studentId,
			@Value("${app.application-name}") String applicationName,
			@Value("${app.version}") String version) {
		this.appInfo = new AppInfo(studentId, applicationName, version);
	}

	@GetMapping("/api/info")
	public AppInfo info() {
		return appInfo;
	}

}
