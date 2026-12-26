package de.mymiggi.movie.api.ui;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
@TestSecurity(user = "test", roles = "movie_group@sso.mymiggi.de")
class PosterSkeletonTest
{
	private static final long MOVIE_ID = 278L;

	@Test
	void grid_posters_are_marked_for_the_skeleton()
	{
		assertBodyContains("/ui/movies", "<img class=\"poster\" data-poster ");
	}

	@Test
	void detail_poster_is_marked_for_the_skeleton()
	{
		assertBodyContains("/ui/movies/" + MOVIE_ID, "<span class=\"detail-poster\"><img data-poster ");
	}

	@Test
	void page_registers_poster_listeners_before_the_body_is_parsed()
	{
		String page = given().when().get("/ui/movies").then().statusCode(200).extract().asString();
		String head = page.substring(0, page.indexOf("<body>"));

		assertThat(head, containsString("addEventListener('load', onPosterLoad, true)"));
		assertThat(head, containsString("addEventListener('error', onPosterError, true)"));
	}

	@Test
	void stylesheet_shimmers_until_the_poster_is_loaded()
	{
		assertBodyContains("/css/app.css", ":has(> [data-poster]:not(.loaded))");
	}

	private void assertBodyContains(String path, String expected)
	{
		given().when()
			.get(path)
			.then()
			.statusCode(200)
			.body(containsString(expected));
	}
}
