package com.university;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Configures Jakarta RESTful Web Services for the application.
 * All REST resources under the "resources" path will be discovered automatically.
 */
@ApplicationPath("resources")
public class JakartaRestConfiguration extends Application {
}