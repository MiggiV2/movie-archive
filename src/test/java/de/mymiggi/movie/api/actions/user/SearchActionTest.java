package de.mymiggi.movie.api.actions.user;

import de.mymiggi.movie.api.entity.MoviePreview;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class SearchActionTest
{
	@Inject
	SearchAction searchAction;

	@BeforeEach
	void setup()
	{
		QuarkusTransaction.begin();
		MovieEntity movieEntity = MovieEntity.findById(278L);
		if (movieEntity != null)
		{
			movieEntity.name = "Oppenheimer";
			movieEntity.persist();
		}
		QuarkusTransaction.commit();
	}

	@Test
	void testSearchWithNullQuery()
	{
		assertThrows(BadRequestException.class, () -> searchAction.run(null));
	}

	@Test
	void testSearchWithEmptyQuery()
	{
		assertThrows(BadRequestException.class, () -> searchAction.run("   "));
	}

	@Test
	void testSearchPrefix()
	{
		// Should find "Oppenheimer"
		List<MoviePreview> results = searchAction.run("Oppen");
		assertFalse(results.isEmpty());
		boolean found = results.stream().anyMatch(m -> m.getTitle().equals("Oppenheimer"));
		assertTrue(found, "Should find Oppenheimer via prefix");
	}

	@Test
	void testSearchInfix()
	{
		// Should find "Oppenheimer"
		List<MoviePreview> results = searchAction.run("enhei");
		assertFalse(results.isEmpty());
		boolean found = results.stream().anyMatch(m -> m.getTitle().equals("Oppenheimer"));
		assertTrue(found, "Should find Oppenheimer via infix");
	}

	@Test
	void testSearchMultiWord()
	{
		// Should find "Oppenheimer" via "Opp" AND "heimer"
		List<MoviePreview> results = searchAction.run("Opp heimer");
		assertFalse(results.isEmpty());
		boolean found = results.stream().anyMatch(m -> m.getTitle().equals("Oppenheimer"));
		assertTrue(found, "Should find Oppenheimer via multi-word");
	}

	@Test
	void testSearchPrefixMatchDoesNotHideTitlesContainingQuery()
	{
		List<String> titles = searchAction.run("Mat").stream().map(MoviePreview::getTitle).toList();

		assertTrue(titles.contains("Matrix"), titles.toString());
		assertTrue(titles.contains("The Matrix Resurrections"), titles.toString());
	}

	@Test
	void testSearchRanksPrefixMatchFirst()
	{
		List<String> titles = searchAction.run("ice").stream().map(MoviePreview::getTitle).toList();

		assertEquals("Ice Age 4 – Voll verschoben", titles.getFirst(), titles.toString());
		assertTrue(titles.contains("Aline – The Voice of Love"), titles.toString());
	}

	@Test
	void testSearchRanksWordStartBeforeInfix()
	{
		List<String> titles = searchAction.run("age").stream().map(MoviePreview::getTitle).toList();

		assertTrue(titles.indexOf("Rock Of Ages") >= 0, titles.toString());
		assertTrue(titles.indexOf("Rock Of Ages") < titles.indexOf("Arbitrage – Macht ist das beste Alibi"), titles.toString());
	}

	@Test
	void testSearchNoMatch()
	{
		List<MoviePreview> results = searchAction.run("ThisMovieDoesNotExist12345");
		assertTrue(results.isEmpty());
	}
}
