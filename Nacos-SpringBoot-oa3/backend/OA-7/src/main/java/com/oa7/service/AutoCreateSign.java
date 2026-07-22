package com.oa7.service;

import com.oa7.dao.EmpDao;
import com.oa7.dao.SignDao;
import com.oa7.pojo.Emp;
import com.oa7.pojo.Sign;
import com.oa7.repository.SignElasticsearchRepository;
import com.oa7.util.DU;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@EnableScheduling
public class AutoCreateSign {

    @Autowired
    private SignDao signDao;

    @Autowired
    private EmpDao empDao;

    @Autowired
    private SignElasticsearchRepository signRepository;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private final Map<Integer, Emp> empCache = new ConcurrentHashMap<>();

    @Scheduled(cron = "0 0 0 * * ?")
    public void create() {
        System.out.println("开始每日自动创建签到记录...");
        
        String today = dateFormat.format(new Date());
        long timestamp = System.currentTimeMillis();

        List<Integer> empNumbers = empDao.selectAllEmpNumber();
        System.out.println("共 " + empNumbers.size() + " 名员工需要创建签到记录");

        for (int number : empNumbers) {
            try {
                Emp emp = getEmpInfo(number);
                
                Sign morningSign = createSignRecord(number, DU.getNowAM(), "未签到", "a", today, timestamp, emp);
                Sign eveningSign = createSignRecord(number, DU.getNowPM(), "未签到", "p", today, timestamp, emp);

                saveSignRecordToBoth(morningSign);
                saveSignRecordToBoth(eveningSign);
            } catch (Exception e) {
                System.err.println("创建员工 " + number + " 的签到记录失败: " + e.getMessage());
                e.printStackTrace();
            }
        }

        empCache.clear();
        System.out.println("每日自动创建签到记录完成");
    }

    private Emp getEmpInfo(int number) {
        Emp emp = empCache.get(number);
        if (emp == null) {
            emp = empDao.selectByEmpNumber(number);
            if (emp != null) {
                empCache.put(number, emp);
            }
        }
        return emp;
    }

    private Sign createSignRecord(int empNumber, String signDate, String state, String type, 
                                  String dateOnly, long timestamp, Emp emp) {
        Sign sign = new Sign();
        sign.setId(UUID.randomUUID().toString());
        sign.setSignDate(signDate);
        sign.setNumber(empNumber);
        sign.setState(state);
        sign.setType(type);
        sign.setTimestamp(timestamp);
        sign.setDateOnly(dateOnly);
        sign.setTag(0);
        
        if (emp != null) {
            sign.setName(emp.getName());
            sign.setDept_name(emp.getDept_name());
        } else {
            sign.setName("未知员工");
            sign.setDept_name("未知部门");
        }
        
        return sign;
    }

    private void saveSignRecordToBoth(Sign sign) {
        try {
            Sign mysqlSign = new Sign();
            mysqlSign.setSignDate(sign.getSignDate());
            mysqlSign.setNumber(sign.getNumber());
            mysqlSign.setState(sign.getState());
            mysqlSign.setType(sign.getType());
            signDao.addSign(mysqlSign);
            
            signRepository.save(sign);
        } catch (Exception e) {
            throw e;
        }
    }
}