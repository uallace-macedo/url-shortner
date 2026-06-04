package com.uallace.ziplink_core.modules.user.mapper;

import com.uallace.ziplink_core.modules.user.dto.response.UserDTO;
import com.uallace.ziplink_core.modules.user.model.UserEntity;
import com.uallace.ziplink_core.modules.user.model.UserPrincipal;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);
    UserDTO userEntityToDTO(UserEntity userEntity);
    UserDTO userPrincipalToDTO(UserPrincipal userPrincipal);
}
