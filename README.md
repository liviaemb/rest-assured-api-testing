# REST Assured API Testing

[![API checks](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml/badge.svg?branch=master)](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml)
![Java 21](https://img.shields.io/badge/Java-21-22577A)
![REST Assured 5.5.6](https://img.shields.io/badge/REST_Assured-5.5.6-24724A)
![Cucumber](https://img.shields.io/badge/BDD-Cucumber-286641)
![Allure 3](https://img.shields.io/badge/Allure-3-6646A3)

19 Cucumber scenarios validate HTTP responses, [JSON schemas](src/test/resources/schemas) and data relationships on [JSONPlaceholder](https://jsonplaceholder.typicode.com/).

| Coverage | Scenarios | What the tests check |
| --- | ---: | --- |
| [Post lookup](src/test/resources/features/posts.feature) | 8 | Post ID, author and 404 responses for missing posts |
| [Collections](src/test/resources/features/collections.feature) | 7 | Author filters, empty results and matching comments across two routes |
| [Simulated writes](src/test/resources/features/post-writes.feature) | 4 | POST, PUT, PATCH and DELETE responses. Changes do not persist. |

## Allure results

**19/19 passed** in the live run shown below. Select either image to enlarge it.

| Suite overview | Simulated writes |
| --- | --- |
| [![Allure summary showing 19 passing scenarios](docs/images/allure-overview.png)](docs/images/allure-overview.png) | [![Four passing write scenarios and their durations](docs/images/allure-writes.png)](docs/images/allure-writes.png) |

## Run the tests

Requires JDK 21 and Maven 3.9.

```sh
mvn clean verify                    # Local HTTP server
mvn clean verify -Dapi.target=live  # Public JSONPlaceholder API
mvn clean verify -Dgroups=negative  # Seven negative scenarios
```

[GitHub Actions](https://github.com/liviaemb/rest-assured-api-testing/actions/workflows/api.yml) runs the local suite on pull requests and pushes to master. To test the public API, choose **Run workflow → live**.

Download the run artifact and open `allure-report/index.html` to inspect HTTP requests, status codes and timings.

[MIT License](LICENSE)
