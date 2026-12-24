package de.mymiggi.movie.api.actions.admin;

import de.mymiggi.movie.api.entity.db.MovieEntity;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class UpdateBlocksActionTest
{
	@Inject
	UpdateBlocksAction action;

	@Test
	void shouldUpdateAllBlocks()
	{
		// given
		long count = MovieEntity.count();

		// when
		long updated = action.updateAllBlocks();

		// then
		assertEquals(count, updated);
	}

	@Test
	void shouldGetBlock2A()
	{
		// given
		int index = 7;

		// when
		String block = action.getNewBlock(index);

		// then
		assertEquals("2A", block);
	}

	@Test
	void shouldGetBlock1A()
	{
		// given
		int index = 3;

		// when
		String block = action.getNewBlock(index);

		// then
		assertEquals("1A", block);
	}

	@Test
	void shouldGetBlock4A()
	{
		// given
		int index = 3 * 4 + 1;

		// when
		String block = action.getNewBlock(index);

		// then
		assertEquals("4A", block);
	}

	@Test
	void shouldGetBlock1B()
	{
		// given
		int index = 4 * 4;

		// when
		String block = action.getNewBlock(index);

		// then
		assertEquals("1B", block);
	}

	@Test
	void shouldGetBlock4B()
	{
		// given
		int index = 4 * 4 + 4 * 5 - 1;

		// when
		String block = action.getNewBlock(index);

		// then
		assertEquals("4B", block);
	}

	@Test
	void shouldGetBlock2C()
	{
		// given
		int index = 4 * 4 + 4 * 5 + 7;

		// when
		String block = action.getNewBlock(index);

		// then
		assertEquals("2C", block);
	}
}