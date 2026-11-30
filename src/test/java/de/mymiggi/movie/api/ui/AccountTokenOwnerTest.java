package de.mymiggi.movie.api.ui;

import de.mymiggi.movie.api.entity.db.ApiTokenEntity;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.oidc.OidcSecurity;
import io.quarkus.test.security.oidc.UserInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class AccountTokenOwnerTest
{
	@Test
	@TestSecurity(user = "owner@sso.mymiggi.de", roles = "movie_group@sso.mymiggi.de")
	@OidcSecurity(userinfo = @UserInfo(key = "name", value = "Display Name"))
	void token_created_in_ui_is_owned_by_principal_not_display_name()
	{
		given().formParam("name", "owner-check")
			.when().post("/ui/tokens")
			.then().statusCode(200);

		List<String> owners = QuarkusTransaction.requiringNew().call(() -> ApiTokenEntity.<ApiTokenEntity>list("name", "owner-check")
			.stream().map(token -> token.principal).toList());
		assertEquals(List.of("owner@sso.mymiggi.de"), owners);
	}
}
