package com.lucas.crypto_portfolio.mapper;

import com.lucas.crypto_portfolio.dto.response.UserResponse;
import com.lucas.crypto_portfolio.entity.User;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface UserMapper {

    UserResponse toResponse(User user);
}
