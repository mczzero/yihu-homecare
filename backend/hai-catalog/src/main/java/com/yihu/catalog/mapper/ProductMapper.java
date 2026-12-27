package com.yihu.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yihu.catalog.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    @Update("UPDATE product SET stock = stock - #{qty}, sales = sales + #{qty} WHERE id = #{id} AND stock >= #{qty} AND status = 1")
    int reserveStock(@Param("id") Long id, @Param("qty") int qty);

    @Update("UPDATE product SET stock = stock + #{qty}, sales = CASE WHEN sales >= #{qty} THEN sales - #{qty} ELSE 0 END WHERE id = #{id}")
    int releaseStock(@Param("id") Long id, @Param("qty") int qty);
}
