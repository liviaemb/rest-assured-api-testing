# REST Assured API Testing

[![API checks](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml/badge.svg?branch=master)](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml)

A valid JSON response can still describe the wrong post. This Java 21 suite checks the HTTP response, validates the [JSON Schema](src/test/resources/schemas/post.json) and verifies that each post belongs to the expected author.

## Seven scenarios, two targets

| Request | Expected response | Checks |
| --- | --- | --- |
| GET /posts/1 | 200 | Post 1, author 1 and nonempty title and body |
| GET /posts/11 | 200 | Post 11, author 2 and the same schema |
| GET /posts/999999 | 404 | Empty JSON object |
| POST /posts | 201 | Generated ID 101 and submitted fields |
| PUT /posts/1 | 200 | Replacement title, body and author with the same ID |
| PATCH /posts/11 | 200 | New title with original body, author and ID |
| DELETE /posts/1 | 200 | Empty JSON object |

The [read](src/test/resources/features/posts.feature) and [write](src/test/resources/features/post-writes.feature) scenarios run through Cucumber on the JUnit 5 Platform. Each scenario uses a fresh REST Assured request and checks the JSON content type.

- **Local** starts a loopback HTTP server on an ephemeral port for each scenario. Fictional data makes the suite repeatable and exercises the test harness independently of the public service.
- **Live** sends the same seven scenarios to [JSONPlaceholder](https://jsonplaceholder.typicode.com/). Only this mode checks the external provider. No account or API key is required.

[JSONPlaceholder simulates writes](https://jsonplaceholder.typicode.com/guide/). Both targets return the simulated response without persisting changes. The PATCH scenario reads the original post before updating its title. Each scenario stands alone, so no test depends on a previous write.

## Run

Use a JDK 21 installation and Maven 3.9. The first build downloads dependencies from Maven Central.

```sh
mvn clean verify
```

Choose one of the following commands for a focused run. Each clean build replaces the previous results.

```sh
mvn clean verify -Dcucumber.filter.tags="@smoke"
mvn clean verify -Dcucumber.filter.tags="@negative"
mvn clean verify -Dcucumber.filter.tags="@writes"
mvn clean verify -Dapi.target=live
```

## Reports and CI

Pull requests and pushes to master run the local suite. In GitHub Actions, select **API checks → Run workflow → live** to check the public provider. Download the report artifact within 14 days and open `allure-report/index.html`. It includes the Surefire XML and raw Allure results alongside the portable report.

To generate the same HTML locally after a test run, use Node.js 24 and npm.

```sh
npx --yes allure@3.34.1 awesome target/allure-results --single-file --output target/allure-report
```

## Project structure

- [ApiTest](src/test/java/io/github/liviaemb/api/ApiTest.java) selects the Cucumber engine and feature directory.
- [PostSteps](src/test/java/io/github/liviaemb/api/PostSteps.java) selects the target, sends requests and checks responses.
- [PostFixture](src/test/java/io/github/liviaemb/api/PostFixture.java) owns the local HTTP server and its sample records.

[MIT License](LICENSE)
