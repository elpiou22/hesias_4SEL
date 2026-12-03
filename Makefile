export HOST_UID := $(shell id -u)
export HOST_GID := $(shell id -g)

DC       = docker compose
DATA_DIR = .docker/mariadb

$(DATA_DIR):
	mkdir -p $(DATA_DIR)

build: $(DATA_DIR)
	$(DC) pull
	$(DC) build

up: $(DATA_DIR)
	$(DC) up -d --wait

start: build up db

down:
	$(DC) down

stop:
	$(DC) stop

restart: down up

ps:
	$(DC) ps

logs:
	$(DC) logs -f

db:
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux < db_moment-jeux.sql

reset:
	$(DC) down -v
	rm -rf $(DATA_DIR)
	$(MAKE) up

db-test:
	$(DC) exec -T mariadb mariadb -uroot -proot -e "DROP DATABASE IF EXISTS db_momentjeux_test; CREATE DATABASE db_momentjeux_test"
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux_test < db_moment-jeux.sql

ar:
	JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true" ./mvnw allure:serve

grid-up:
	docker compose -p momentjeux-grid -f grid.yaml up -d --build

grid-down:
	docker compose -p momentjeux-grid -f grid.yaml down

GRID_URL ?= http://localhost:4444
GRID_BASE_URL ?= http://host.docker.internal:8082
GRID_THREADS ?= 1
BROWSER ?= chrome

grid-login:
	JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true" GRID_URL="$(GRID_URL)" BASE_URL="$(GRID_BASE_URL)" BROWSER="$(BROWSER)" ./mvnw -Dtest=LoginTest -Djunit.jupiter.execution.parallel.enabled=false test

grid-test:
	JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true" GRID_URL="$(GRID_URL)" BASE_URL="$(GRID_BASE_URL)" BROWSER="$(BROWSER)" ./mvnw $(if $(filter 1,$(GRID_THREADS)),-Djunit.jupiter.execution.parallel.enabled=false,-Djunit.jupiter.execution.parallel.enabled=true -Djunit.jupiter.execution.parallel.config.fixed.parallelism=$(GRID_THREADS) -Djunit.jupiter.execution.parallel.config.fixed.max-pool-size=$(GRID_THREADS)) test
