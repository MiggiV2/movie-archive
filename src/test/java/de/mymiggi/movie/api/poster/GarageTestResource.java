package de.mymiggi.movie.api.poster;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/** Runs the same S3 server as production, set up as a single node with one bucket and key. */
public class GarageTestResource implements QuarkusTestResourceLifecycleManager
{
	private static final String ACCESS_KEY = "GK" + "0".repeat(24);
	private static final String SECRET_KEY = "1".repeat(64);
	private static final String CONFIG = """
		metadata_dir = "/tmp/meta"
		data_dir = "/tmp/data"
		db_engine = "sqlite"
		replication_factor = 1
		rpc_bind_addr = "127.0.0.1:3901"
		rpc_public_addr = "127.0.0.1:3901"
		rpc_secret = "%s"

		[s3_api]
		s3_region = "garage"
		api_bind_addr = "[::]:3900"
		""".formatted("2".repeat(64));

	private GenericContainer<?> garage;

	@Override
	public Map<String, String> start()
	{
		garage = new GenericContainer<>("dxflrs/garage:v2.6.0")
			.withCopyToContainer(Transferable.of(CONFIG), "/etc/garage.toml")
			.withExposedPorts(3900)
			.waitingFor(Wait.forHttp("/").forPort(3900).forStatusCodeMatching(code -> true));
		garage.start();
		String node = garage("node", "id", "-q").split("@")[0].trim();
		garage("layout", "assign", "-z", "test", "-c", "1G", node);
		garage("layout", "apply", "--version", "1");
		garage("bucket", "create", "movie-posters");
		garage("key", "import", "--yes", "-n", "test", ACCESS_KEY, SECRET_KEY);
		garage("bucket", "allow", "--read", "--write", "movie-posters", "--key", ACCESS_KEY);
		return Map.of(
			"quarkus.s3.endpoint-override", "http://" + garage.getHost() + ":" + garage.getMappedPort(3900),
			"quarkus.s3.aws.credentials.static-provider.access-key-id", ACCESS_KEY,
			"quarkus.s3.aws.credentials.static-provider.secret-access-key", SECRET_KEY);
	}

	private String garage(String... arguments)
	{
		String[] command = new String[arguments.length + 1];
		command[0] = "/garage";
		System.arraycopy(arguments, 0, command, 1, arguments.length);
		try
		{
			var result = garage.execInContainer(command);
			if (result.getExitCode() != 0)
			{
				throw new IllegalStateException(String.join(" ", arguments) + ": " + result.getStderr());
			}
			return result.getStdout();
		}
		catch (IOException e)
		{
			throw new UncheckedIOException(e);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		}
	}

	@Override
	public void stop()
	{
		if (garage != null)
		{
			garage.stop();
		}
	}
}
