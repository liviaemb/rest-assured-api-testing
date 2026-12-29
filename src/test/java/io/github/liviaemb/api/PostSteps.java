package io.github.liviaemb.api;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;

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
        var request = given().baseUri(baseUrl).accept(ContentType.JSON)
            .filter(new HttpEvidence(fixture == null ? "live" : "local"));
        String proxy = System.getProperty("https.proxyHost");
        if (fixture == null && proxy != null && !proxy.isBlank()) {
            request.proxy(proxy, Integer.getInteger("https.proxyPort", 443));
        }
        return request;
    }

    @When("I request post {word}")
    public void getPost(String id) {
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
        getPost(String.valueOf(id));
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

    @When("I filter posts by author {string}")
    public void filter(String author) {
        response = request().queryParam("userId", author).get("/posts");
    }

    @Then("the response is an empty JSON array")
    public void emptyArray() {
        response.then().body("", equalTo(List.of()));
    }

    private void checkIds(Response rows, int first, int last) {
        Integer[] expected = IntStream.rangeClosed(first, last).boxed().toArray(Integer[]::new);
        rows.then().body("id", containsInAnyOrder(expected));
    }

    @Then("every post belongs to author {int} with IDs {int} through {int}")
    public void checkPosts(int author, int first, int last) {
        checkIds(response, first, last);
        response.then().body("userId", everyItem(equalTo(author)));
        for (var row : response.as(JsonNode.class)) {
            assertThat(row.toString(), matchesJsonSchemaInClasspath("schemas/post.json"));
        }
    }

    @When("I retrieve its nested comments")
    public void nestedComments() {
        response = request().get("/posts/{id}/comments", original.jsonPath().getInt("id"));
    }

    @Then("both routes return comments {int} through {int} for that post")
    public void compareComments(int first, int last) {
        int postId = original.jsonPath().getInt("id");
        Response filtered = request().queryParam("postId", postId).get("/comments");
        for (Response rows : List.of(response, filtered)) {
            rows.then().statusCode(200).contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/comments.json"))
                .body("postId", everyItem(equalTo(postId)));
            checkIds(rows, first, last);
        }
        List<Map<String, Object>> nested = response.jsonPath().getList("");
        List<Map<String, Object>> queried = filtered.jsonPath().getList("");
        assertThat(queried, containsInAnyOrder(nested.toArray()));
    }
}
