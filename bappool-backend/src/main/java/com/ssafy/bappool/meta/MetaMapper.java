package com.ssafy.bappool.meta;

import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface MetaMapper {
    /** MyBatis 는 기본 생성자 + setter 로 채우는 클래스가 가장 안전하다 (record 는 타입이 정확히 맞아야 함) */
    @Data class DistrictRow { private Integer districtId; private String city; private String name;
        private BigDecimal centerLat; private BigDecimal centerLng; private Long restaurantCount; }
    @Data class CategoryRow { private Integer categoryId; private String name; private Integer sortOrder; }

    /** 짧은 SQL 은 XML 대신 어노테이션으로 써도 된다 */
    @Select("""
            SELECT d.district_id, d.city, d.name, d.center_lat, d.center_lng,
                   (SELECT COUNT(*) FROM restaurants r WHERE r.district_id = d.district_id AND r.status = 'OPEN') AS restaurant_count
            FROM districts d ORDER BY d.name
            """)
    List<DistrictRow> findDistricts();

    @Select("SELECT category_id, name, sort_order FROM categories ORDER BY sort_order")
    List<CategoryRow> findCategories();
}
