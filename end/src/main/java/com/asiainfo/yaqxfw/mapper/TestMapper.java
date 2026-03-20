package com.asiainfo.yaqxfw.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TestMapper {

    @Select("select * from dbo.test_url ")
    List<String> getAllUrl();
}
