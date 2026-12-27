package com.yihu.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yihu.catalog.entity.CarePackage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CarePackageMapper extends BaseMapper<CarePackage> {
    @Update("UPDATE care_package SET sales = sales + #{delta} WHERE id = #{id} AND status = 1")
    int increaseSales(@Param("id") Long id, @Param("delta") int delta);

    @Update("UPDATE care_package SET sales = CASE WHEN sales >= #{delta} THEN sales - #{delta} ELSE 0 END WHERE id = #{id}")
    int decreaseSales(@Param("id") Long id, @Param("delta") int delta);
}
