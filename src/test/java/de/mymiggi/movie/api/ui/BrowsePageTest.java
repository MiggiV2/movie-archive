package de.mymiggi.movie.api.ui;

import de.mymiggi.movie.api.entity.config.DefaultPage;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.panache.common.Sort;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@TestSecurity(user = "test", roles = "movie_group@sso.mymiggi.de")
class BrowsePageTest
{
	@Inject
	DefaultPage defaultPage;

	@Test
	void browse_shows_newest_movies_first_by_default()
	{
		assertEquals(newestYears(), years(get("/ui/movies")));
	}

	@Test
	void cleared_search_shows_newest_movies_first()
	{
		assertEquals(newestYears(), years(get("/ui/movies/search?query=")));
	}

	@Test
	void sort_buttons_start_in_their_natural_direction()
	{
		String page = get("/ui/movies");

		assertThat(page, containsString("href=\"/ui/movies?sort=name&desc=false\""));
		assertThat(page, containsString("href=\"/ui/movies?sort=year&desc=true\""));
	}

	@Test
	void posters_are_larger_on_desktop()
	{
		String css = get("/css/app.css");
		String desktop = css.substring(css.indexOf("@media (min-width: 1024px)"));

		assertThat(desktop, containsString("minmax(200px, 1fr)"));
	}

	private List<String> newestYears()
	{
		return QuarkusTransaction.requiringNew().call(() -> MovieEntity.<MovieEntity>findAll(Sort.descending("year"))
			.page(0, defaultPage.Size()).list()
			.stream().map(movie -> String.valueOf(movie.year)).toList());
	}

	private static List<String> years(String html)
	{
		return Pattern.compile("<span class=\"year\">([^<]*)</span>").matcher(html).results().map(r -> r.group(1)).toList();
	}

	private static String get(String path)
	{
		return given().when().get(path).then().statusCode(200).extract().asString();
	}
}
