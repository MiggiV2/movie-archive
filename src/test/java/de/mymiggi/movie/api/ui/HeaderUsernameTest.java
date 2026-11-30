package de.mymiggi.movie.api.ui;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.oidc.OidcSecurity;
import io.quarkus.test.security.oidc.UserInfo;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class HeaderUsernameTest
{
	@Test
	@TestSecurity(user = "miggi@sso.mymiggi.de", roles = "movie_group@sso.mymiggi.de")
	@OidcSecurity(userinfo = @UserInfo(key = "name", value = "Miggi Hainz"))
	void header_shows_display_name_from_userinfo()
	{
		String header = renderHeader();

		assertTrue(header.contains("<span class=\"uname\">Miggi Hainz</span>"));
		assertFalse(header.contains("miggi@sso.mymiggi.de"));
	}

	@Test
	@TestSecurity(user = "miggi@sso.mymiggi.de", roles = "movie_group@sso.mymiggi.de")
	void header_falls_back_to_principal_without_display_name()
	{
		assertTrue(renderHeader().contains("<span class=\"uname\">miggi@sso.mymiggi.de</span>"));
	}

	private String renderHeader()
	{
		String page = given().when()
			.get("/ui/movies")
			.then()
			.statusCode(200)
			.extract().asString();
		return page.substring(page.indexOf("<header"), page.indexOf("</header>"));
	}
}
