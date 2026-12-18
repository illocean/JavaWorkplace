package com.myblog.mapper;

import com.myblog.model.IdName;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LookupMapper {

    List<IdName> findAllStatuses();

    int countStatusById(@Param("id") Integer id);

    List<IdName> findAllCategories();

    int countCategoryById(@Param("id") Integer id);

    List<IdName> findAllTags();

    IdName findTagById(@Param("id") Integer id);
}
