package io.github.liviaemb.api;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.io.IOException;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

public class PostSteps {
    private PostFixture fixture;
    private String baseUrl;
    private Response response;

    @Before
    public void configure() throws IOException {
        switch (System.getProperty("api.target", "local")) {
            case "local" -> {
                fixture = new PostFixture();
                baseUrl = fixture.baseUrl();
            }
            case "live" -> baseUrl = "https://jsonplaceholder.typicode.com";
            default -> throw new IllegalArgumentException("Choose local or live for api.target");
        }
    }

    @After
    public void close() {
        if (fixture != null) fixture.close();
    }

    @When("I request post {int}")
    public void getPost(int id) {
        var request = given().baseUri(baseUrl).accept(ContentType.JSON);
        String proxy = System.getProperty("https.proxyHost");
        if (fixture == null && proxy != null && !proxy.isBlank()) {
            request.proxy(proxy, Integer.getInteger("https.proxyPort", 443));
        }
        response = request.get("/posts/{id}", id);
    }

    @Then("the response status is {int}")
    public void status(int expected) {
        response.then().statusCode(expected).contentType(ContentType.JSON);
    }

    @Then("the response matches the post schema")
    public void schema() {
        response.then().body(matchesJsonSchemaInClasspath("schemas/post.json"));
    }

    @Then("the post ID is {int} and its author ID is {int}")
    public void identifiers(int id, int author) {
        response.then().body("id", equalTo(id), "userId", equalTo(author));
    }

    @Then("the response is an empty JSON object")
    public void emptyObject() {
        response.then().body("", equalTo(Map.of()));
    }
}
