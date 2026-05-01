# ══════════════════════════════════════════════════════
# Makefile — TransportPro auth-service
# ══════════════════════════════════════════════════════

.PHONY: help build test docker-up docker-down clean

help:
	@echo "Commandes disponibles:"
	@echo "  make build         — Compiler le projet"
	@echo "  make test          — Lancer les tests"
	@echo "  make docker-up     — Lancer l'infrastructure locale"
	@echo "  make docker-down   — Stopper l'infrastructure"
	@echo "  make run           — Lancer le service en local"
	@echo "  make clean         — Nettoyer"

build:
	mvn -pl auth-service -am clean package -DskipTests

test:
	mvn -pl auth-service test

test-arch:
	mvn -pl auth-service test -Dtest="HexagonalArchitectureTest"

docker-up:
	docker-compose up -d
	@echo "Attente démarrage services..."
	@sleep 15
	@echo "✅ Infrastructure prête"

docker-down:
	docker-compose down -v

run:
	mvn -pl auth-service spring-boot:run -Dspring-boot.run.profiles=local

clean:
	mvn -pl auth-service clean
	docker-compose down -v --remove-orphans

sonar:
	mvn -pl auth-service sonar:sonar

coverage:
	mvn -pl auth-service jacoco:report
	open auth-service/target/site/jacoco/index.html
