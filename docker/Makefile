# Указываем файл .env
ENV_FILE = .env
ifneq ("$(wildcard $(ENV_FILE))","")
    include $(ENV_FILE)
endif

# Цвета для вывода help
RED    = \033[0;31m
GREEN  = \033[0;32m
YELLOW = \033[0;33m
CYAN   = \033[0;36m
NC     = \033[0m # No Color

start-db:
	@echo "$(CYAN)Starting database services...$(NC)"
	docker compose \
		--project-name roles-model-service \
		-f docker-compose.yml \
		up \
		roles-model-db roles-model-flyway \
		-d

stop-db:
	@echo "$(CYAN)Stopping and removing database services...$(NC)"
	docker compose \
		--project-name roles-model-service \
		-f docker-compose.yml \
		down \
		roles-model-db roles-model-flyway

start-rls:
	@echo "$(CYAN)Starting roles model service...$(NC)"
	docker compose \
		--project-name roles-model-service \
		-f docker-compose.yml \
		up \
		roles-model-service roles-model-db roles-model-flyway \
		-d

stop-rls:
	@echo "$(CYAN)Stopping and removing roles model service...$(NC)"
	docker compose \
		--project-name roles-model-service \
		-f docker-compose.yml \
		down \
		roles-model-service roles-model-db roles-model-flyway

dimg-back:
	@echo "$(CYAN)Building and creating docker image...$(NC)"
	docker build -f Dockerfile ../ --no-cache \
		--build-arg srv_port=$(app_port) \
		--build-arg timezone=$(timezone) \
		--build-arg srv_container_name=$(srv_container_name) \
		--build-arg srv_version=$(srv_version) \
		--build-arg srv_condition=$(srv_condition) \
		-t $(docker_username)/$(srv_container_name):$(srv_version)-$(srv_condition) \
		-t $(docker_username)/$(srv_container_name):latest

help:
	@echo ""
	@echo "$(GREEN)Usage:$(NC) make [target]"
	@echo ""
	@echo "$(YELLOW)Targets:$(NC)"
	@echo "  $(CYAN)start-db$(NC)    - Запустить базы данных (roles-model-db и roles-model-flyway)"
	@echo "  $(CYAN)stop-db$(NC)     - Остановить и удалить базы данных"
	@echo "  $(CYAN)start-rls$(NC)   - Запустить сервис roles-model-service вместе с базами данных"
	@echo "  $(CYAN)stop-rls$(NC)    - Остановить и удалить сервис roles-model-service и базы данных"
	@echo "  $(CYAN)dimg-back$(NC)   - Собрать Docker-образ бекенда с параметрами из .env"
	@echo "  $(CYAN)help$(NC)        - Показать это сообщение"
	@echo ""

.PHONY: start-db stop-db start-rls stop-rls dimg-back help