package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.junit.jupiter.api.Test;

class PersistenceConfigTest {

	@Test
	void runningAppUsesFileBasedH2WithoutDroppingExistingData() throws IOException {
		Properties properties = load(Path.of("src/main/resources/application.properties"));

		assertThat(properties.getProperty("spring.datasource.url")).startsWith("jdbc:h2:file:");
		assertThat(properties.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("update");
	}

	@Test
	void testsUseInMemoryH2() throws IOException {
		Properties properties = load(Path.of("src/test/resources/application.properties"));

		assertThat(properties.getProperty("spring.datasource.url")).startsWith("jdbc:h2:mem:");
	}

	private Properties load(Path path) throws IOException {
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(path)) {
			properties.load(reader);
		}
		return properties;
	}

}
