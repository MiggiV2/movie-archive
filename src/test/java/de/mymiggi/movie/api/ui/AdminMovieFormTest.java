package de.mymiggi.movie.api.ui;

import de.mymiggi.movie.api.entity.DetailedMovie;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class AdminMovieFormTest
{
	@Test
	void typeOffersOnlyBluRayVariants()
	{
		// given
		DetailedMovie movie = movie("4K BD", "1A");

		// when
		String select = select(render(movie, false), "type");

		// then
		assertEquals(List.of("BD", "4K BD"), values(select));
		assertTrue(select.contains("<option value=\"4K BD\" selected>"));
		assertFalse(select.contains("<option value=\"BD\" selected>"));
	}

	@Test
	void shelfOffersEveryCompartmentAndShowRoom()
	{
		// given
		DetailedMovie movie = movie("BD", "2C");

		// when
		String select = select(render(movie, false), "block");

		// then
		assertEquals(List.of("", "1A", "1B", "1C", "1D", "2A", "2B", "2C", "2D",
			"3A", "3B", "3C", "3D", "4A", "4B", "4C", "4D", "Show-Room"), values(select));
		assertTrue(select.contains("<option value=\"2C\" selected>"));
	}

	@Test
	void unknownStoredValuesStaySelectedWhenEditing()
	{
		// given
		DetailedMovie movie = movie("DVD", "Block 4 - ");

		// when
		String page = render(movie, false);

		// then
		assertTrue(select(page, "type").contains("<option value=\"DVD\" selected>"));
		assertTrue(select(page, "block").contains("<option value=\"Block 4 - \" selected>"));
	}

	@Test
	void newMovieStartsAsBluRayWithoutShelf()
	{
		// when
		String page = render(new DetailedMovie(), true);

		// then
		assertEquals(List.of("BD", "4K BD"), values(select(page, "type")));
		assertEquals("", values(select(page, "block")).getFirst());
		assertFalse(page.contains(" selected>"));
	}

	private static DetailedMovie movie(String type, String block)
	{
		DetailedMovie movie = new DetailedMovie();
		movie.setId(1);
		movie.setTitle("Test");
		movie.setYear(2020);
		movie.setType(type);
		movie.setBlock(block);
		return movie;
	}

	private static String render(DetailedMovie movie, boolean isNew)
	{
		return AdminMovieResource.Templates.form(movie, isNew, true, "test").render();
	}

	private static String select(String page, String name)
	{
		return Pattern.compile("<select[^>]* name=\"" + name + "\".*?</select>", Pattern.DOTALL)
			.matcher(page).results().map(MatchResult::group).findFirst().orElseThrow();
	}

	private static List<String> values(String select)
	{
		return Pattern.compile("<option value=\"([^\"]*)\"").matcher(select).results().map(r -> r.group(1)).toList();
	}
}
