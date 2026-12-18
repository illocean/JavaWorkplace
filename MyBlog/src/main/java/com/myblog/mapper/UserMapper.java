package com.myblog.mapper;

import com.myblog.model.IdName;
import com.myblog.model.UserRow;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface UserMapper {

    List<UserRow> search(@Param("q") String q, @Param("statusId") Integer statusId,
                         @Param("limit") int limit, @Param("offset") int offset);

    long countSearch(@Param("q") String q, @Param("statusId") Integer statusId);

    UserRow findActiveById(@Param("id") Integer id);

    int countByEmail(@Param("email") String email, @Param("excludeId") Integer excludeId);

    int insert(UserRow row);

    int update(UserRow row);

    int softDelete(@Param("id") Integer id, @Param("deletedAt") LocalDateTime deletedAt);

    List<IdName> findOptions();

    int countActiveById(@Param("id") Integer id);
}
