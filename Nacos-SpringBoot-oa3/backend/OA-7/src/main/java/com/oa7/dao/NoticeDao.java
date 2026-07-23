package com.oa7.dao;

import com.oa7.pojo.Notice;
import com.oa7.pojo.NoticeRead;
import com.oa7.pojo.NoticeTarget;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface NoticeDao {

    @Insert("insert into day.sys_notice (title, content, type, status, publish_time, expire_time, creator) " +
            "values (#{title}, #{content}, #{type}, #{status}, #{publishTime}, #{expireTime}, #{creator})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertNotice(Notice notice);

    @Update("update day.sys_notice set title=#{title}, content=#{content}, type=#{type}, " +
            "status=#{status}, expire_time=#{expireTime}, update_time=now() where id=#{id}")
    int updateNotice(Notice notice);

    @Update("update day.sys_notice set status='published', publish_time=#{publishTime}, " +
            "expire_time=#{expireTime}, creator=#{creator}, update_time=now() where id=#{id}")
    int publishNotice(Notice notice);

    @Delete("delete from day.sys_notice where id=#{id}")
    int deleteNotice(int id);

    @Select("select * from day.sys_notice order by create_time desc")
    List<Notice> selectByPage();

    @Select("select count(*) from day.sys_notice")
    int countNotice();

    @Select("select * from day.sys_notice where id=#{id}")
    Notice selectById(int id);

    @Select("select * from day.sys_notice where status='published' and expire_time > now() order by publish_time desc")
    List<Notice> selectPublishedNotices();

    @Insert("insert into day.sys_notice_target (notice_id, target_type, target_id, target_name) " +
            "values (#{noticeId}, #{targetType}, #{targetId}, #{targetName})")
    int insertNoticeTarget(NoticeTarget target);

    @Delete("delete from day.sys_notice_target where notice_id=#{noticeId}")
    int deleteNoticeTargets(int noticeId);

    @Select("select * from day.sys_notice_target where notice_id=#{noticeId}")
    List<NoticeTarget> selectTargetsByNoticeId(int noticeId);

    @Insert("insert into day.sys_notice_read (notice_id, emp_number) values (#{noticeId}, #{empNumber})")
    int insertNoticeRead(NoticeRead read);

    @Select("select * from day.sys_notice_read where notice_id=#{noticeId} and emp_number=#{empNumber}")
    NoticeRead selectNoticeRead(@Param("noticeId") int noticeId, @Param("empNumber") int empNumber);

    @Select("select n.id, n.title, n.content, n.type, n.status, " +
            "n.publish_time as publishTime, n.expire_time as expireTime, " +
            "n.create_time as createTime, n.update_time as updateTime, n.creator " +
            "from day.sys_notice n " +
            "inner join day.sys_notice_target t on n.id = t.notice_id " +
            "where n.status='published' and n.expire_time > now() " +
            "and (t.target_type='all' or (t.target_type='emp' and t.target_id=cast(#{empNumber} as char)) " +
            "or (t.target_type='dept' and t.target_id in (select cast(dept_id as char) from day.emp where number=#{empNumber}))) " +
            "order by n.publish_time desc")
    List<Notice> selectNoticesByEmpNumber(@Param("empNumber") int empNumber);

    @Select("select n.id, n.title, n.content, n.type, n.status, " +
            "n.publish_time as publishTime, n.expire_time as expireTime, " +
            "n.create_time as createTime, n.update_time as updateTime, n.creator " +
            "from day.sys_notice n " +
            "inner join day.sys_notice_target t on n.id = t.notice_id " +
            "left join day.sys_notice_read r on n.id = r.notice_id and r.emp_number=#{empNumber} " +
            "where n.status='published' and n.expire_time > now() " +
            "and (t.target_type='all' or (t.target_type='emp' and t.target_id=cast(#{empNumber} as char)) " +
            "or (t.target_type='dept' and t.target_id in (select cast(dept_id as char) from day.emp where number=#{empNumber}))) " +
            "and r.id is null " +
            "order by n.publish_time desc")
    List<Notice> selectUnreadNoticesByEmpNumber(@Param("empNumber") int empNumber);
}
