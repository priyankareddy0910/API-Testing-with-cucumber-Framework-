package com.herokuapp.restfulbooker.support;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class ApiContext {
    public RequestSpecification spec;
    public Response response;
    public int bookingId;

    public void reset() {
        spec = new RequestSpecBuilder()
                .setBaseUri("https://restful-booker.herokuapp.com")
                .build();
        response = null;
        bookingId = -1;
    }
}
