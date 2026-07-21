package com.oa2.util;

import com.oa2.dao.SignDao;
import com.oa2.pojo.Sign;
import com.oa2.repository.SignElasticsearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 数据迁移工具类
 * 用于将 MySQL 中的签到记录迁移到 Elasticsearch
 */
@Component
public class DataMigrationUtil {

    @Autowired
    private SignDao signDao;

    @Autowired
    private SignElasticsearchRepository signRepository;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    /**
     * 将 MySQL 中的签到数据迁移到 Elasticsearch
     */
    public void migrateSignDataFromMysqlToElasticsearch() {
        System.out.println("******将 MySQL 中的签到数据迁移到 Elasticsearch*****");
        if (signDao == null || signRepository == null) {
            System.err.println("数据迁移失败：SignDao 或 SignElasticsearchRepository 未正确注入");
            return;
        }

        try {
            System.out.println("开始数据迁移...");

            // 从 MySQL 查询所有签到记录
            List<Sign> mysqlSigns = signDao.selectAll();
            System.out.println("从MySQL查询到 " + mysqlSigns.size() + " 条签到记录");

            if (mysqlSigns.isEmpty()) {
                System.out.println("MySQL中没有签到记录，迁移结束");
                return;
            }

            // 清空 Elasticsearch 中的现有数据
            signRepository.deleteAll();
            System.out.println("已清空 Elasticsearch 中的现有数据");

            // 遍历迁移数据
            int migratedCount = 0;
            for (Sign mysqlSign : mysqlSigns) {
                Sign esSign = convertMysqlSignToElasticsearchSign(mysqlSign);
                signRepository.save(esSign);
                migratedCount++;
            }

            System.out.println("数据迁移完成！共迁移 " + migratedCount + " 条记录");

        } catch (Exception e) {
            System.err.println("数据迁移过程中发生错误：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 将 MySQL 的 Sign 对象转换为 Elasticsearch 的 Sign 对象
     * 使用 MySQL 的主键 ID 作为 ES 的文档 ID，便于后续更新和关联
     */
    private Sign convertMysqlSignToElasticsearchSign(Sign mysqlSign) {
        System.out.println("*****MySQL 的 Sign 对象转换为 Elasticsearch 的 Sign 对象****");
        Sign esSign = new Sign();
        
        // 使用 MySQL 的主键 ID 作为 ES 的文档 ID（MySQL为int类型，ES为String类型）
        if (mysqlSign.getId() != null) {
            esSign.setId(mysqlSign.getId());
        } else {
            esSign.setId(UUID.randomUUID().toString());
        }
        
        // 复制基本字段
        esSign.setSignDate(mysqlSign.getSignDate());
        esSign.setNumber(mysqlSign.getNumber());
        esSign.setState(mysqlSign.getState());
        esSign.setDept_name(mysqlSign.getDept_name());
        esSign.setName(mysqlSign.getName());
        esSign.setType(mysqlSign.getType());
        esSign.setSign_address(mysqlSign.getSign_address());
        esSign.setTag(mysqlSign.getTag());
        
        // 设置新增字段
        try {
            Date signDate = DU.parseDate(mysqlSign.getSignDate());
            esSign.setTimestamp(signDate.getTime());
            esSign.setDateOnly(dateFormat.format(signDate));
        } catch (Exception e) {
            // 如果日期解析失败，使用当前时间
            esSign.setTimestamp(System.currentTimeMillis());
            esSign.setDateOnly(dateFormat.format(new Date()));
        }
        
        return esSign;
    }

    /**
     * 清空ES中的签到数据
     */
    public void clearElasticsearchData() {
        System.out.println("清空ES中的签到数据...");
        if (signRepository == null) {
            System.err.println("清空失败：SignElasticsearchRepository 未正确注入");
            return;
        }
        
        try {
            long countBefore = signRepository.count();
            signRepository.deleteAll();
            System.out.println("已清空ES中的签到数据，共删除 " + countBefore + " 条记录");
        } catch (Exception e) {
            System.err.println("清空ES数据失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 验证迁移结果
     */
    public void validateMigration() {
        if (signRepository == null) {
            System.err.println("验证失败：SignElasticsearchRepository 未正确注入");
            return;
        }

        try {
            long count = signRepository.count();
            System.out.println("Elasticsearch 中共有 " + count + " 条签到记录");

            // 可以添加更多验证逻辑
            List<Sign> recentSigns = signRepository.findAllByOrderByTimestampDesc();
            if (!recentSigns.isEmpty()) {
                System.out.println("最新的签到记录：");
                for (int i = 0; i < Math.min(5, recentSigns.size()); i++) {
                    Sign sign = recentSigns.get(i);
                    System.out.println("  员工编号: " + sign.getNumber() + 
                                     ", 签到时间: " + sign.getSignDate() + 
                                     ", 状态: " + sign.getState());
                }
            }
        } catch (Exception e) {
            System.err.println("验证过程中发生错误：" + e.getMessage());
            e.printStackTrace();
        }
    }
} 