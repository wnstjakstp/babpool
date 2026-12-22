package com.ssafy.bappool.user;

import com.ssafy.bappool.user.dto.MeResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    int insert(User user);                       // useGeneratedKeys 로 userId 채워짐
    int insertInitialTrust(@Param("userId") Long userId);
    User findByEmail(@Param("email") String email);
    User findById(@Param("userId") Long userId);
    boolean existsByEmail(@Param("email") String email);
    boolean existsByNickname(@Param("nickname") String nickname);
    int update(User user);
    int softDelete(@Param("userId") Long userId);
    MeResponse findProfile(@Param("userId") Long userId);
}
