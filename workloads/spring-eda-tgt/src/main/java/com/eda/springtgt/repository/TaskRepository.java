package com.eda.springtgt.repository;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.eda.springtgt.model.Task;

@Repository
public interface TaskRepository {

    List<Task> findAll(@Param("limit") Integer limit);

    Task insert(@Param("title") String title);

    Task update(@Param("id") Integer id, @Param("task") Task task);

    int delete(@Param("id") Integer id);

}
