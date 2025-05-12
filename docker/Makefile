# Указываем файл .env
ENV_FILE = .env
ifneq ("$(wildcard $(ENV_FILE))","")
    include $(ENV_FILE)
endif

start-db:
	@echo "Starting database services..."
	docker compose \
		--project-name roles-model-serice \
		-f docker-compose.yml \
		up \
		roles-model-db roles-model-flyway \
		-d

stop-db:
	@echo "Stopping and removing database services..."
	docker compose \
		-f docker-compose.yml \
		down \
		roles-model-db roles-model-flyway \

.PHONY: start-db stop-db