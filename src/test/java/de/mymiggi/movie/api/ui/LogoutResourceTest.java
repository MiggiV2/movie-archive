package de.mymiggi.movie.api.ui;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;

@QuarkusTest
@TestSecurity(user = "test", roles = "movie_group@sso.mymiggi.de")
class LogoutResourceTest
{
	@Test
	void logout_redirects_to_browse_so_the_next_login_lands_there()
	{
		given()
			.redirects().follow(false)
			.when().get("/ui/logout")
			.then()
				.statusCode(303)
				.header("Location", endsWith("/ui/movies"));
	}
}
