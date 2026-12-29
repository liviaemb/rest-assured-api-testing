package io.github.liviaemb.api;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.specification.RequestSpecification;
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
    private Response original;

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

    private RequestSpecification request() {
        var request = given().baseUri(baseUrl).accept(ContentType.JSON);
        String proxy = System.getProperty("https.proxyHost");
        if (fixture == null && proxy != null && !proxy.isBlank()) {
            request.proxy(proxy, Integer.getInteger("https.proxyPort", 443));
        }
        return request;
    }

    @When("I request post {int}")
    public void getPost(int id) {
        response = request().get("/posts/{id}", id);
    }

    @When("I create a post for author {int} with title {string} and body {string}")
    public void create(int author, String title, String body) {
        response = request().contentType(ContentType.JSON)
            .body(Map.of("userId", author, "title", title, "body", body))
            .post("/posts");
    }

    @When("I replace post {int} for author {int} with title {string} and body {string}")
    public void replace(int id, int author, String title, String body) {
        response = request().contentType(ContentType.JSON)
            .body(Map.of("id", id, "userId", author, "title", title, "body", body))
            .put("/posts/{id}", id);
    }

    @Given("I have retrieved post {int}")
    public void remember(int id) {
        getPost(id);
        status(200);
        schema();
        response.then().body("id", equalTo(id));
        original = response;
    }

    @When("I change only its title to {string}")
    public void patch(String title) {
        response = request().contentType(ContentType.JSON)
            .body(Map.of("title", title))
            .patch("/posts/{id}", original.jsonPath().getInt("id"));
    }

    @When("I delete post {int}")
    public void delete(int id) {
        response = request().delete("/posts/{id}", id);
    }

    @Then("the title is {string} and the body is {string}")
    public void content(String title, String body) {
        response.then().body("title", equalTo(title), "body", equalTo(body));
    }

    @Then("the new title is {string} with the original ID, author and body")
    public void preservedFields(String title) {
        var before = original.jsonPath();
        identifiers(before.getInt("id"), before.getInt("userId"));
        content(title, before.getString("body"));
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
