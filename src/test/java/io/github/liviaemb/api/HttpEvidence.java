package io.github.liviaemb.api;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.concurrent.TimeUnit;

record HttpEvidence(String target) implements Filter {
    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification response,
                           FilterContext context) {
        String route = request.getUserDefinedPath().split("[?#]", 2)[0];
        String operation = request.getMethod() + " " + route;
        long start = System.nanoTime();
        String outcome = "No response";
        try {
            Response result = context.next(request, response);
            outcome = "HTTP " + result.statusCode();
            return result;
        } finally {
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            String details = "Target: %s%nRequest: %s%nResult: %s%nElapsed: %d ms%n"
                .formatted(target, operation, outcome, elapsed);
            Allure.addAttachment(operation + " — " + outcome, "text/plain", details, ".txt");
        }
    }
}
