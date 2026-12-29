# REST Assured API Testing

[![API checks](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml/badge.svg?branch=master)](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml)
![Java 21](https://img.shields.io/badge/Java-21-22577A)
![REST Assured 5.5.6](https://img.shields.io/badge/REST_Assured-5.5.6-24724A)
![Cucumber](https://img.shields.io/badge/BDD-Cucumber-286641)
![Allure 3](https://img.shields.io/badge/Allure-3-6646A3)

A valid JSON response can still describe the wrong post. This Java 21 suite checks the HTTP response, validates the [JSON Schema](src/test/resources/schemas/post.json) and verifies that each post belongs to the expected author.

## Allure results

In this run against JSONPlaceholder, all 19 scenarios passed. The three groups cover 8 single-post lookups, 7 collection and relationship checks, and 4 simulated writes. The [CI badge](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml) tracks the separate local checks on master.

![Allure overview showing 19 passing scenarios across three groups](docs/images/allure-overview.png)

<details>
<summary>Inspect the four simulated writes</summary>

![Allure results for creating, replacing, partially updating and deleting posts](docs/images/allure-writes.png)

The PUT and PATCH scenarios catch different regressions. PUT checks that the response reflects the replacement fields. PATCH checks that changing the title leaves the original body, author and post ID intact.

</details>

## 19 scenarios, two targets

| Request | Expected response | Checks |
| --- | --- | --- |
| GET /posts/1 | 200 | Post 1, author 1 and nonempty title and body |
| GET /posts/11 | 200 | Post 11, author 2 and the same schema |
| GET /posts/100 | 200 | Last post in the sample dataset, author 10 |
| GET /posts/{id} | 404 | Empty object for 0, -1, abc, 101 and 999999 |
| GET /posts?userId={author} | 200 | Exact post IDs, schema and ownership for authors 1, 2 and 10 |
| GET /posts?userId={value} | 200 | Empty array for 0 and abc |
| GET /posts/{id}/comments and /comments?postId={id} | 200 | Both routes agree on the five comments for each of posts 1 and 11 |
| POST /posts | 201 | Generated ID 101 and submitted fields |
| PUT /posts/1 | 200 | Replacement title, body and author with the same ID |
| PATCH /posts/11 | 200 | New title with original body, author and ID |
| DELETE /posts/1 | 200 | Empty JSON object |

The [read](src/test/resources/features/posts.feature), [collection](src/test/resources/features/collections.feature) and [write](src/test/resources/features/post-writes.feature) scenarios run through Cucumber on the JUnit 5 Platform. Each scenario uses a fresh REST Assured request and checks the JSON content type.

- **Local** starts a loopback HTTP server on an ephemeral port for each scenario. Fictional data makes the suite repeatable and exercises the test harness independently of the public service.
- **Live** sends the same 19 scenarios to [JSONPlaceholder](https://jsonplaceholder.typicode.com/). Only this mode checks the external provider. No account or API key is required.

[JSONPlaceholder simulates writes](https://jsonplaceholder.typicode.com/guide/). Both targets return the simulated response without persisting changes. The PATCH scenario reads the original post before updating its title. Each scenario stands alone, so no test depends on a previous write.

## Why check the whole collection?

A filter can return HTTP 200 and still leak another author's posts or omit a record. The suite checks every post against the schema and compares the complete ID set in any order, including duplicate detection. For comments, it validates [the comment contract](src/test/resources/schemas/comments.json), the parent ID and the full records from both routes.

The expected ID ranges describe JSONPlaceholder’s sample dataset. Review those assumptions if the provider changes its data. An unknown post returns `404 {}`. A filter with no matches returns `200 []`.

## Run

Use a JDK 21 installation and Maven 3.9. The first build downloads dependencies from Maven Central.

```sh
mvn clean verify
```

Choose one of the following commands for a focused run. Each clean build replaces the previous results.

```sh
mvn clean verify -Dgroups="smoke"
mvn clean verify -Dgroups="negative"
mvn clean verify -Dgroups="collections"
mvn clean verify -Dgroups="relationships"
mvn clean verify -Dgroups="writes"
mvn clean verify -Dgroups="data-driven"
mvn clean verify -Dapi.target=live
```

## Reports and CI

Pull requests and pushes to master run all 19 scenarios locally. In GitHub Actions, choose **API checks → Run workflow**. Select the target (local or live) and one suite.

| Suite | Scenarios | Focus |
| --- | ---: | --- |
| full | 19 | All scenarios |
| smoke | 3 | Known posts |
| negative | 7 | Missing resources and unmatched filters |
| collections | 7 | Filters and comment routes |
| relationships | 2 | Nested and filtered comments |
| writes | 4 | Simulated CRUD writes |
| data-driven | 15 | Scenario Outline examples |

Tags overlap. The Actions summary counts each executed scenario once and checks that Surefire and Allure agree. The report records the target, suite, commit and run URL.

Open an Allure scenario and expand its request steps to inspect HTTP evidence. Each attachment records the target, method, route, outcome and elapsed milliseconds. The filter omits query strings, headers and bodies. Elapsed time includes client overhead and should not be used as a performance benchmark.

### Reading an HTTP attachment

This local example passes because a missing post should return HTTP 404. The scenario also checks that the response is an empty JSON object. The route template keeps the same label across all five invalid IDs.

```text
Target: local
Request: GET /posts/{id}
Result: HTTP 404
Elapsed: 22 ms
```

### Open the report

Download the report artifact within 14 days and open `allure-report/index.html`. It includes the Surefire XML and raw Allure results alongside the portable report.

To generate the same HTML locally after a test run, use Node.js 24 and npm.

```sh
npx --yes allure@3.34.1 awesome target/allure-results --single-file --output target/allure-report
```

## Project structure

- [ApiTest](src/test/java/io/github/liviaemb/api/ApiTest.java) selects the Cucumber engine and feature directory.
- [PostSteps](src/test/java/io/github/liviaemb/api/PostSteps.java) selects the target, sends requests and checks responses.
- [HttpEvidence](src/test/java/io/github/liviaemb/api/HttpEvidence.java) attaches request metadata to the corresponding Allure step.
- [PostFixture](src/test/java/io/github/liviaemb/api/PostFixture.java) owns the local HTTP server and its sample records.

[MIT License](LICENSE)
