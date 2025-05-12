package com.smk.rolesmodelservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RolesModelService {
    private final R2dbcEntityTemplate template;
    //region service
    // Создать сервис

    // Вычитать сервис
    //   Вывести только информацию о сущности
    //   Возможно вывести доп информацию о кол-ве нод, пользователей и так далее

    // Обновить сервис
    //   Обновить только ту информацию, которая изменена.
    //   То есть запрос может быть - только с новыми полями
    //   или со всеми полями, как старыми, так и обновленными

    // Удалить сервис
    //   При удалении сервиса не нужно удалять сущности, связанные с ним,
    //   я думаю просто нужно сделать его inactive, то есть добавить всем сущностям поле inactive=true
    //   чтобы исключить их из поиска, но пусть они будут в базе, мало ли что
    //endregion service

    //region node
    //endregion node

    //region privilege
    //endregion privilege

    //region user
    //endregion user

    //region flag
    //endregion flag

    //region situation_data
    //endregion situation_data

    //region library_data
    //endregion library_data
}
