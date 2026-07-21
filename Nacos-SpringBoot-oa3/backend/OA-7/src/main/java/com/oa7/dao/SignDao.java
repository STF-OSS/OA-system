package com.oa7.dao;

import com.oa7.pojo.Sign;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SignDao {

    @Insert("INSERT INTO day.sign (number, sign_date, state, type) VALUES (#{number}, #{signDate}, #{state}, #{type})")
    int addSign(Sign sign);

    @Select("SELECT * FROM day.sign WHERE number = #{number} AND sign_date LIKE #{date}% ORDER BY sign_date DESC")
    List<Sign> selectByNumberAndDate(int number, String date);

    @Select("SELECT * FROM day.sign ORDER BY sign_date DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Sign> selectByPage(int offset, int pageSize);

    @Select("SELECT COUNT(*) FROM day.sign")
    int count();

    @Select("SELECT * FROM day.sign WHERE number = #{number} ORDER BY sign_date DESC")
    List<Sign> selectByNumber(int number);

    @Select("SELECT COUNT(*) FROM day.sign WHERE number = #{number}")
    int countByNumber(int number);

    @Select("SELECT * FROM day.sign WHERE state = #{state} ORDER BY sign_date DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Sign> selectByState(String state, int offset, int pageSize);

    @Select("SELECT COUNT(*) FROM day.sign WHERE state = #{state}")
    int countByState(String state);

    @Select("SELECT * FROM day.sign WHERE sign_date LIKE #{date}% ORDER BY sign_date DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Sign> selectByDate(String date, int offset, int pageSize);

    @Select("SELECT * FROM day.sign WHERE number = #{number} AND sign_date LIKE #{date}%")
    List<Sign> selectByNumberAndDatePrefix(int number, String date);

    @Select("SELECT * FROM day.sign ORDER BY sign_date DESC")
    List<Sign> selectAllOrderByDate();

    @Select("SELECT * FROM day.sign WHERE sign_date LIKE #{date}%")
    List<Sign> selectByDatePrefix(String date);

    @Select("SELECT COUNT(*) FROM day.sign WHERE sign_date LIKE #{date}% AND state = #{state}")
    int countByDatePrefixAndState(String date, String state);

    @Select("SELECT COUNT(*) FROM day.sign WHERE sign_date LIKE #{date}% AND type = #{type} AND state = #{state}")
    int countByDatePrefixAndTypeAndState(String date, String type, String state);

    @Select("SELECT * FROM day.sign WHERE sign_date LIKE #{date}% AND state = #{state} ORDER BY sign_date DESC LIMIT #{pageSize} OFFSET #{offset}")
    List<Sign> selectByDatePrefixAndState(String date, String state, int offset, int pageSize);
}