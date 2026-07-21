package com.oa7.service;

import com.oa7.dao.EmpDao;
import com.oa7.dao.SignDao;
import com.oa7.pojo.Sign;
import com.oa7.util.DU;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;

@Configuration
@EnableScheduling
public class AutoCreateSign {
    @Autowired
    private SignDao signDao;
    @Autowired
    private EmpDao empDao;

    @Scheduled(cron = "0 0 0 * * ?")
    public void create() {
        List<Integer> list = empDao.selectAllEmpNumber();
        for (int n : list) {
            Sign sign = new Sign();
            sign.setSignDate(DU.getNowAM());
            sign.setNumber(n);
            sign.setState("未签到");
            sign.setType("a");
            signDao.addSign(sign);
            sign.setSignDate(DU.getNowPM());
            sign.setType("p");
            signDao.addSign(sign);
        }
    }
}