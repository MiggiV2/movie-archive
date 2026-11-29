package de.mymiggi.movie.api.ui;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestSecurity(user = "test", roles = "movie_group@sso.mymiggi.de")
class HeaderLayoutTest
{
	@Test
	void brand_shows_text_only_without_circle_logo()
	{
		String page = renderMoviesPage();

		assertTrue(page.contains("class=\"brand\""));
		assertFalse(page.contains("class=\"mark\""));
	}

	@Test
	void theme_toggle_lives_inside_the_user_menu()
	{
		String page = renderMoviesPage();

		int menu = page.indexOf("class=\"menu\"");
		int toggle = page.indexOf("id=\"themeToggle\"");
		int logout = page.indexOf("href=\"/ui/logout\"");
		assertTrue(menu >= 0 && toggle > menu && toggle < logout,
			"theme toggle must be rendered inside the user menu, before logout");
	}

	private String renderMoviesPage()
	{
		return given().when()
			.get("/ui/movies")
			.then()
			.statusCode(200)
			.extract().asString();
	}
}
