package de.mymiggi.movie.api.ui;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestSecurity(user = "test", roles = "movie_group@sso.mymiggi.de")
class UiLocalizationTest
{
	@Test
	void german_browser_gets_german_ui()
	{
		// given
		RequestSpecification request = given().header("Accept-Language", "de-DE,de;q=0.9,en;q=0.8");

		// when
		String page = render(request, "/ui/movies");

		// then
		assertTrue(page.contains("<html lang=\"de\""));
		assertTrue(page.contains("Durchsuchen"));
		assertTrue(page.contains("Nach Titel suchen…"));
		assertFalse(page.contains(">Browse<"));
	}

	@Test
	void english_browser_gets_english_ui()
	{
		// given
		RequestSpecification request = given().header("Accept-Language", "en-US,en;q=0.9");

		// when
		String page = render(request, "/ui/movies");

		// then
		assertTrue(page.contains("<html lang=\"en\""));
		assertTrue(page.contains(">Browse<"));
		assertFalse(page.contains("Durchsuchen"));
	}

	@Test
	void unsupported_language_falls_back_to_english()
	{
		// given
		RequestSpecification request = given().header("Accept-Language", "fr-FR,fr;q=0.9");

		// when
		String page = render(request, "/ui/movies");

		// then
		assertTrue(page.contains(">Browse<"));
	}

	@Test
	void missing_header_falls_back_to_english()
	{
		// when
		String page = render(given(), "/ui/movies");

		// then
		assertTrue(page.contains(">Browse<"));
	}

	@Test
	void german_home_page_is_translated()
	{
		// given
		RequestSpecification request = given().header("Accept-Language", "de");

		// when
		String page = render(request, "/ui");

		// then
		assertTrue(page.contains("Filme im Regal"));
		assertTrue(page.contains("Sammlung durchsuchen"));
	}

	@Test
	void german_htmx_search_fragment_is_translated()
	{
		// given
		RequestSpecification request = given().header("Accept-Language", "de")
			.queryParam("query", "no-such-movie-xyz");

		// when
		String fragment = render(request, "/ui/movies/search");

		// then
		assertTrue(fragment.contains("Keine Filme gefunden."));
	}

	private String render(RequestSpecification request, String path)
	{
		return request.when()
			.get(path)
			.then()
			.statusCode(200)
			.extract().asString();
	}
}
