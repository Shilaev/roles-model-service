package com.smk.rolesmodelservice.data.roles_model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.ZonedDateTime;
import java.util.UUID;

//todo: Добавить пользователю поле inheritNodePrivileges: Boolean
// если true, то если пользователь находится "внутри" node
// к user.privileges конкатенируются node.privileges
// если false, то если пользователь находится "внутри" node
// у пользователя будут отняты node.privileges
// если false, то при создании пользователя "внутри" node
// пользователю не будут конкатенироваться node.privileges
// при чем user.privileges личные не будут дополняться
// получение privilege будет выполняться на лету, если
// true, то user.privileges + node.privileges
// false, то user.privileges

@Table(name = "users", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class User implements Persistable<UUID> {
    @Id private UUID id;
    @Column("username") private String username;
    @Column("password") private String password;

    @Column("is_enabled") private Boolean isEnabled;
    @Column("disabled_reason") private String disabledReason;
    @Column("disabled_at") private ZonedDateTime disabledAt;

    @Column("is_blocked") private Boolean isBlocked;
    @Column("blocked_reason") private String blockedReason;
    @Column("blocked_at") private ZonedDateTime blockedAt;

    @Transient @JsonIgnore
    private boolean isNew = false;

    //todo:
    // useNodePrivileges - к правам пользователя конкатенируют при запросе права Node
    // useNamespacePrivileges - к правам пользователя конкатенируют при запросе права Namespace
    // Список прав можно наследовать от List<InheritPrivileges>, в котором будут указываться
    // какие контейнерные типы должны делиться своими правами. Но тогда может быть путаница, что мол User находится в
    // ноде, но при этом наследует права непонятно чего.
    // ГДЕ Универсальное решение????
    //

    @Override public boolean isNew() {
        return isNew;
    }

    public User(String username, String password, Boolean isEnabled, String disabledReason, ZonedDateTime disabledAt, Boolean isBlocked, String blockedReason, ZonedDateTime blockedAt) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.username = username;
        this.password = password;
        this.isEnabled = isEnabled;
        this.disabledReason = disabledReason;
        this.disabledAt = disabledAt;
        this.isBlocked = isBlocked;
        this.blockedReason = blockedReason;
        this.blockedAt = blockedAt;
    }

    public User(UUID id, String username, String password, Boolean isEnabled, String disabledReason, ZonedDateTime disabledAt, Boolean isBlocked, String blockedReason, ZonedDateTime blockedAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.isEnabled = isEnabled;
        this.disabledReason = disabledReason;
        this.disabledAt = disabledAt;
        this.isBlocked = isBlocked;
        this.blockedReason = blockedReason;
        this.blockedAt = blockedAt;
    }
}
