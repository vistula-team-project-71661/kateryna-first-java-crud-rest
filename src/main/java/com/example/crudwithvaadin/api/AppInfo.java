package com.example.crudwithvaadin.api;

/** JSON body of GET /api/info. */
public record AppInfo(String studentId, String applicationName, String version) {
}
