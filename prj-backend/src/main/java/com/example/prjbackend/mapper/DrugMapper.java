package com.example.prjbackend.mapper;

import com.example.prjbackend.domain.Drug;
import com.example.prjbackend.domain.DrugQueryParam;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DrugMapper {
    @Select("SELECT * FROM drug")
    List<Drug> findAll();
    
    @Select("<script>" +
            "SELECT * FROM drug " +
            "<where>" +
              "<if test='param.catId != null and param.catId != 0'>and cat_id=#{param.catId} </if>" +
              "<if test='param.name != null'>and name like concat('%',#{param.name},'%') </if>" +
              "<if test='param.descp != null'>and descp like concat('%',#{param.descp},'%') </if>" +
            "</where>" +
            "</script>")
    List<Drug> findByParam(@Param("param") DrugQueryParam param);
    
    @Select("SELECT * FROM drug WHERE id = #{id}")
    Drug findById(@Param("id") Long id);
    
    @Insert("INSERT INTO drug(name, photoUrl, price, descp, release_date, cat_id, quantity) " +
            "VALUES(#{name}, #{photoUrl}, #{price}, #{descp}, #{releaseDate}, #{catId}, #{quantity})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int add(Drug drug);
    
    @Update("UPDATE drug " +
            "<set>" +
            "  <if test='name != null'>name=#{name},</if>" +
            "  <if test='photoUrl != null'>photoUrl=#{photoUrl},</if>" +
            "  <if test='price != null'>price=#{price},</if>" +
            "  <if test='descp != null'>descp=#{descp},</if>" +
            "  <if test='releaseDate != null'>release_date=#{releaseDate},</if>" +
            "  <if test='catId != null'>cat_id=#{catId},</if>" +
            "  <if test='quantity != null'>quantity=#{quantity},</if>" +
            "</set> " +
            "WHERE id = #{id}")
    int update(Drug drug);
    
    @Delete("DELETE FROM drug WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
