package com.herokuapp.restfulbooker.support;

import io.cucumber.java.Before;

public class ApiHooks {
    public static final ApiContext CONTEXT = new ApiContext();

    @Before
    public void setupScenario() {
        CONTEXT.reset();
    }
}
