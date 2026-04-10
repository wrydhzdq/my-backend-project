package com.smartcanteen.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcanteen.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

//666 mybatis plus666
//创建接口继承BaseMapper<T>
@Mapper
//这个 <User> 是泛型，告诉 MyBatis-Plus 这个 Mapper 操作的是哪个实体类。
//复杂 SQL 写在 Mapper 接口里，用 @Select 注解或 XML 文件。
public interface UserMapper extends BaseMapper<User> {
}
