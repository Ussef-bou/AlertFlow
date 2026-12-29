package com.alertflow.simulateur;

import com.alertflow.simulateur.config.SimulationProperties;
import com.alertflow.simulateur.model.GeneratedAlert;
import com.alertflow.simulateur.scenario.SimulationEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@SpringBootApplication
@EnableConfigurationProperties(SimulationProperties.class)
public class SimulateurApplication {

	private static final Logger log =
			LoggerFactory.getLogger(SimulateurApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(
				SimulateurApplication.class,
				args
		);
	}

	@Bean
	CommandLineRunner run(
			SimulationEngine simulationEngine,
			AlertGenerator generator,
			RestAlertSender restSender,
			GrpcAlertSender grpcSender,
			SimulationProperties properties
	) {

		return args -> {

			log.info(
					"Démarrage du simulateur : {} alertes",
					properties.alertCount()
			);

			for (int i = 0; i < properties.alertCount(); i++) {

				List<GeneratedAlert> alerts =
						simulationEngine.generate();

				for (GeneratedAlert alert : alerts) {

					if (shouldUseRest(properties)) {

						restSender.send(
								generator.toDto(alert)
						);

					} else {

						grpcSender.send(
								generator.toProto(alert)
						);
					}

					Thread.sleep(properties.delayMs());
				}
			}

			log.info("Simulation terminée.");
		};
	}

	private boolean shouldUseRest(
			SimulationProperties properties
	) {

		return switch (properties.transport()) {

			case REST -> true;

			case GRPC -> false;

			case MIXED ->
					ThreadLocalRandom.current()
							.nextDouble()
							< properties.restRatio();
		};
	}
}