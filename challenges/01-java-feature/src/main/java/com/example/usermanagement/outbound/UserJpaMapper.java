package com.example.usermanagement.outbound;

import com.example.usermanagement.domain.UserEntity;
import com.example.usermanagement.domain.UserId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserJpaMapper {

    @Mapping(target = "id", source = "id", qualifiedByName = "longToUserId")
    UserEntity toDomain(UserJpaEntity jpaEntity);

    @Mapping(source = "id.value", target = "id")
    UserJpaEntity toJpa(UserEntity domain);

    List<UserEntity> toDomainList(List<UserJpaEntity> jpaEntities);

    @Named("longToUserId")
    default UserId longToUserId(Long id) {
        return new UserId(id);
    }
}
