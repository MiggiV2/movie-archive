package de.mymiggi.movie.api.poster;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestProfile(PosterStorageTest.WithGarage.class)
class PosterStorageTest
{
	@Inject
	PosterStorage storage;

	@Test
	void round_trips_a_poster_through_garage()
	{
		assertEquals(Optional.empty(), storage.find("missing"));

		storage.save("some-key", new Poster(new byte[] { 4, 5, 6 }, "image/webp"));

		Poster stored = storage.find("some-key").orElseThrow();
		assertArrayEquals(new byte[] { 4, 5, 6 }, stored.content());
		assertEquals("image/webp", stored.contentType());
		assertTrue(storage.keys().contains("some-key"));
	}

	public static class WithGarage implements QuarkusTestProfile
	{
		@Override
		public Map<String, String> getConfigOverrides()
		{
			return Map.of("de.mymiggi.posters.bucket", "movie-posters");
		}

		@Override
		public List<TestResourceEntry> testResources()
		{
			return List.of(new TestResourceEntry(GarageTestResource.class));
		}
	}
}
