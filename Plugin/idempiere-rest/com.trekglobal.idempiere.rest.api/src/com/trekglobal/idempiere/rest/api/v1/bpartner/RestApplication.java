package com.trekglobal.idempiere.rest.api.v1.bpartner;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import com.trekglobal.idempiere.rest.api.v1.bpartner.BaseResponse;

// In your JAX-RS application class
@ApplicationPath("/api")
public class RestApplication extends Application {
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        // ... existing classes
        classes.add(CustomRestEndpoint.class); // Add this line
        return classes;
    }
}