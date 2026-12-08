# obo-travel-java

A Java client for the OBO Travel public MCP server, a read only hotel search service run by One Booking Online. It gives you one method for each of the 14 public search tools, with typed argument and result records, on `java.net.http` and Jackson.

```bash
git clone https://github.com/obo-travel/obo-travel-java
cd obo-travel-java
mvn install
```

> **Warning:** this library is not on Maven Central or any other registry. Install it only from the GitHub address shown above. A package named `obo-travel` (or `com.onebookingonline:obo-travel`) on a registry is not ours.

`mvn install` puts it in your local Maven repository; then add it to your build:

```xml
<dependency>
  <groupId>com.onebookingonline</groupId>
  <artifactId>obo-travel</artifactId>
  <version>0.1.0</version>
</dependency>
```

Or copy `target/obo-travel-0.1.0.jar` into your project and put `jackson-databind` 2.x beside it on the classpath. Java 17 or newer.

```java
import com.onebookingonline.obotravel.OboTravelClient;
import com.onebookingonline.obotravel.args.FindCheapestWeekendsArgs;
import com.onebookingonline.obotravel.args.SearchDestinationsArgs;
import com.onebookingonline.obotravel.model.DestinationCandidate;
import com.onebookingonline.obotravel.model.Weekend;
import java.util.List;

OboTravelClient client = OboTravelClient.create();

List<DestinationCandidate> found = client.searchDestinations(
        SearchDestinationsArgs.builder().query("Lisbon").build()).candidates();
if (found == null || found.isEmpty()) {
    return;
}
DestinationCandidate place = found.get(0);
System.out.println(place.name() + " " + place.destinationId());

List<Weekend> weekends = client.findCheapestWeekends(FindCheapestWeekendsArgs.builder()
        .destinationId(place.destinationId()).weeks(8).build()).weekends();
for (Weekend w : weekends == null ? List.<Weekend>of() : weekends) {
    // Indicative totals from tracked prices: confirm with searchHotels.
    String price = w.price() == null ? "no price" : w.price().text();
    System.out.println(w.checkIn() + " to " + w.checkOut() + " " + price);
}
```

Against the mock server of the tests it prints (real answers differ; the same code is `src/examples/java/.../Quickstart.java`):

```text
Lisbon d_example_lisbon
2027-05-14 to 2027-05-16 180 USD
2027-05-21 to 2027-05-23 200 USD
```

Both calls are catalogue tools: they answer from data the site already holds instead of running a live price search (a landmark lookup in `searchDestinations` can still count as one live call). [The tool reference](https://onebookingonline.com/mcp) gives an overview; `client.listTools()` returns every tool with its full input schema.

## The client

```java
OboTravelClient client = OboTravelClient.builder()
        .apiKey(myKey)                      // optional personal key, sent as X-OBO-Key
        .timeout(Duration.ofSeconds(30))    // the default
        .sourceContext("github-java")       // sent by getBookingLink; null or "" sends none
        // baseUrl, userAgent, maxResponseBytes (default 8 MB) and httpClient too
        .build();
```

- One method per tool, each taking an args record and returning a result record: `searchDestinations`, `searchHotels`, `getHotelDetails`, `getHotelOffers`, `getOfferPolicies`, `getPriceCalendar`, `findDeals`, `planTrips`, `getTripIdeas`, `listBrandHotels`, `compareHotels`, `searchFlexibleDates`, `findCheapestWeekends`, `getBookingLink`.
- Args records live in `com.onebookingonline.obotravel.args` and are built with `XxxArgs.builder()`. A setting you do not set is left out of the request; an explicit `false` or `0` (such as `refundableOnly(false)` or `minStars(0)`) is sent.
- Occupancy: `adults` (1 to 8 per room), `children` (0 to 4 per room), `childrenAges`, and `rooms` as a number, `rooms(2)`, or per room, `rooms(RoomSpec.of(2, 7), RoomSpec.of(1))` (two adults and a child of 7, then one adult).
- Result records live in `com.onebookingonline.obotravel.model`. Every field may be null. Unknown fields are ignored, missing ones are null, a field whose JSON type changes is left null instead of failing the call, and `raw()` keeps the whole structured answer as a Jackson `JsonNode`. Amounts are `BigDecimal`; `Price.text()` and `Money.text()` print `300 USD`.
- `client.callTool(name, Map)` is the generic path. It returns a `ToolResult` with `structured()` (a `JsonNode`), `text()`, `correlationId()` and `raw()`.
- `listTools()`, `ping()`, `initialize()` and `notify(method)` are there too. You do not need to call `initialize()` first: the server is stateless.
- Results carry links to the website (`bookingUrl`, `hotelUrl`, `searchUrl`, `plannerUrl`). Show them or pass them on exactly as received.
- `searchHotels` returns one page per call. When `result.nextOffset()` is not null, there is a next page: call it again yourself with `offset(result.nextOffset())`. On the last page it is null.
- Each method sends exactly one HTTP request. A client is safe for use from several threads.

## Errors and limits

A failed call throws an unchecked `OboTravelException`: a `ToolException` or a `TransportException`.

```java
try {
    client.searchHotels(args);
} catch (ToolException e) {
    System.out.println(e.code() + " " + e.serverMessage() + " " + e.suggestedAction() + " " + e.retryAfter());
} catch (TransportException e) {
    System.out.println(e.code() + " " + e.status() + " " + e.rpcCode() + " " + e.retryAfter());
}
```

- `ToolException`: the tool answered with an error. `code()`, `serverMessage()`, `isRetryable()`, `suggestedAction()`, `details()` (a `JsonNode`), `correlationId()`, `retryAfter()` (an `Optional<Duration>`). `isRetryable()` is the flag the server sent; without one it comes from the code. A code this client does not know still arrives as a `ToolException`.
- `TransportException`: HTTP, network, JSON or JSON-RPC failures. `code()`, `status()` (0 when there was no answer), `rpcCode()` (an `OptionalInt`), `isRetryable()`, `retryAfter()`.
- The codes are constants in `ErrorCodes`.

| Situation | Exception and code | Retryable |
| --- | --- | --- |
| `INVALID_INPUT`, `INVALID_DATES`, `INVALID_OCCUPANCY`, `DESTINATION_NOT_FOUND`, `DESTINATION_AMBIGUOUS`, `HOTEL_NOT_FOUND`, `UNSUPPORTED_CURRENCY` | `ToolException` | no |
| `NO_AVAILABILITY`, `UPSTREAM_TIMEOUT`, `UPSTREAM_ERROR`, `RATE_LIMITED`, `OFFER_EXPIRED`, `PRICE_CHANGED`, `TOOL_BUDGET_EXCEEDED`, `INTERNAL`, `OFFER_NOT_AVAILABLE` | `ToolException` | yes |
| A code this client does not know yet | `ToolException` | as the server says |
| HTTP 401: the server did not accept the personal key | `TransportException`, `INVALID_API_KEY` | no |
| A limit hit on `tools/list` or `initialize` (JSON-RPC -32000) | `TransportException`, `RATE_LIMITED` | yes |
| HTTP 503 | `TransportException`, `UNAVAILABLE` | yes |
| Network failure, timeout | `TransportException`, `NETWORK_ERROR`, `TIMEOUT` | yes |
| JSON-RPC errors such as -32700 (HTTP 400) | `TransportException`, `RPC_ERROR` | no |
| Bad JSON, a redirect, an answer over the size cap | `TransportException`, `INVALID_RESPONSE`, `REDIRECT`, `RESPONSE_TOO_LARGE` | no |
| The calling thread was interrupted (the interrupt flag is set again) | `TransportException`, `INTERRUPTED` | no |
| Arguments that cannot be encoded; nothing was sent | `TransportException`, `INVALID_ARGUMENTS` | no |

The limits count per IP address: all requests together and, separately, the live price tools, each per minute and per day; some live tools count as more than one call. The tool reference linked above has the figures. A personal key, created by a signed-in user on the website's developer page, makes the limits count per key instead.

The client never calls again by itself and never waits. When an exception is retryable, deciding whether and when to call again is up to you; `retryAfter()` carries the server's hint when it sent one.

The timeout covers the whole call, from sending to the last byte of the answer; a server that stops in the middle of an answer ends in `TIMEOUT`. It is also the connect timeout of the `HttpClient` the client builds.

## The personal key

The key is optional. It is taken only from `apiKey(...)` on the builder, kept in a private final field of the client and sent as the `X-OBO-Key` header. `toString()` says only whether one is set, and no exception message contains it: a network failure is replaced by a fixed text and a code, and its original exception is not attached. `build()` refuses a key when the base URL is plain http to anything other than localhost, 127.0.0.1 or ::1. Redirects are never followed (a 3xx is an error, and an `HttpClient` you pass in must use `Redirect.NEVER`), so the header is never sent to another address. The client never reads a key from a file or the environment.

Two things are yours to keep clean: `toString()` and `baseUrl()` show the base URL as you gave it, so do not put a secret in it; and an `HttpClient` you pass in brings its own proxy, authenticator and cookie handler, which then apply to every call.

## What this does not do

- This client has no booking, payment or account function. Booking happens on the website, [One Booking Online](https://onebookingonline.com), through the links in each result.
- No automatic retries, no sleeping, no loops over dates or pages, no caching.
- It does not read keys or settings from files.

## Development

```bash
mvn -B -ntp verify
```

The tests start a mock MCP server on 127.0.0.1 (`src/test/java/.../MockServer.java`, on the JDK's `com.sun.net.httpserver`) that answers from invented fixtures in `src/test/resources/fixtures/`. They never reach the real server. The examples in `src/examples/java` compile with the tests; only `Quickstart` is run, against the mock. `LiveSearch` makes one real live price search: run it by hand only.

## Licence

MIT. See `LICENSE`.
