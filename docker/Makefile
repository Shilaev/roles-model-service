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
		--project-name roles-model-service \
		-f docker-compose.yml \
		down \
		roles-model-db roles-model-flyway

start-rls:
	@echo "Starting roles model service..."
	docker compose \
	--project-name roles-model-service \
	-f docker-compose.yml \
	up \
	roles-model-service roles-model-db roles-model-flyway \
	-d

stop-rls:
	@echo "Stoppling and removing roles model service..."
	docker compose \
	--project-name roles-model-service \
	-f docker-compose.yml \
	up \
	roles-model-service roles-model-db roles-model-flyway \
	-d

dimg-back:
	@echo "build and create docker image"
	docker build -f Dockerfile ../ --no-cache \
		--build-arg srv_port=$(app_port) \
		--build-arg timezone=$(timezone) \
		--build-arg srv_container_name=$(srv_container_name) \
		--build-arg srv_version=$(srv_version) \
		--build-arg srv_condition=$(srv_condition) \
		-t $(docker_username)/$(srv_container_name):$(srv_version)-$(srv_condition) \
		-t $(docker_username)/$(srv_container_name):latest

.PHONY: start-db stop-db start-rls stop-rls dimg-back