# Указываем файл .env
ENV_FILE = .env
ifneq ("$(wildcard $(ENV_FILE))","")
    include $(ENV_FILE)
endif

start-db:
	@echo "Starting database services..."
	docker compose \
		--project-name roles-model-service \
		-f docker-compose.yml \
		up \
		roles-model-db roles-model-flyway \
		-d

stop-db:
	@echo "Stopping and removing database services..."
	docker compose \
		-f docker-compose.yml \
		down \
		roles-model-db roles-model-flyway

start-opa:
	@echo "Starting opa service..."
	docker compose \
    	--project-name roles-model-service \
    	-f docker-compose.yml \
    	up \
    	open-policy-agent \
    	-d

stop-opa:
	@echo "Stoppling and removing opa service..."
	docker compose \
	-f docker-compose.yml \
	down \
	open-policy-agent

.PHONY: start-db stop-db