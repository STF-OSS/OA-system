package com.oa7.service.Impl;

import com.oa7.dao.LeaveApplyDao;
import com.oa7.pojo.LeaveApply;
import com.oa7.service.LeaveApplyService;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("leaveApplyService")
public class LeaveApplyServiceImpl implements LeaveApplyService {

    /** 数据库 DATE 列的字符串格式，同时作为 SQL 解析与对外返回的统一格式 */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private LeaveApplyDao leaveApplyDao;

    @Override
    public RESP getPendingLeave() {
        try {
            List<LeaveApply> list = leaveApplyDao.getLeaveByStatus("pending");
            return RESP.ok(list);
        } catch (Exception e) {
            e.printStackTrace();
            return RESP.error("查询失败");
        }
    }

    @Override
    public RESP getAllLeave() {
        try {
            List<LeaveApply> list = leaveApplyDao.getAllLeave();
            return RESP.ok(list);
        } catch (Exception e) {
            e.printStackTrace();
            return RESP.error("查询失败");
        }
    }

    @Override
    public RESP approveLeave(Integer id) {
        try {
            int result = leaveApplyDao.updateStatus(id, "approved");
            if (result > 0) {
                return RESP.ok(null, "审批通过");
            }
            return RESP.error("审批失败");
        } catch (Exception e) {
            e.printStackTrace();
            return RESP.error("审批失败：" + e.getMessage());
        }
    }

    @Override
    public RESP rejectLeave(Integer id) {
        try {
            int result = leaveApplyDao.updateStatus(id, "rejected");
            if (result > 0) {
                return RESP.ok(null, "审批拒绝");
            }
            return RESP.error("审批失败");
        } catch (Exception e) {
            e.printStackTrace();
            return RESP.error("审批失败：" + e.getMessage());
        }
    }

    @Override
    public RESP deleteLeaveApply(Integer id) {
        try {
            int result = leaveApplyDao.deleteLeaveApply(id);
            if (result > 0) {
                return RESP.ok(null, "删除成功");
            }
            return RESP.error("删除失败");
        } catch (Exception e) {
            e.printStackTrace();
            return RESP.error("删除失败：" + e.getMessage());
        }
    }

    @Override
    public int countApprovedLeaveByDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return 0;
        }
        try {
            // 使用线程安全的 DateTimeFormatter 解析
            LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
            return leaveApplyDao.countApprovedLeaveByDate(parseToSqlDate(date));
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public Map<String, Integer> countApprovedLeaveByDateBatch(List<String> dates) {
        if (dates == null || dates.isEmpty()) {
            return Collections.emptyMap();
        }

        // 1) 解析并去重，得到有序的 LocalDate 集合
        List<LocalDate> localDates = new ArrayList<>(dates.size());
        Set<LocalDate> unique = new HashSet<>();
        for (String d : dates) {
            if (d == null || d.isEmpty()) {
                continue;
            }
            try {
                LocalDate ld = LocalDate.parse(d, DATE_FORMATTER);
                if (unique.add(ld)) {
                    localDates.add(ld);
                }
            } catch (Exception e) {
                // 单条日期解析失败不影响整体结果，跳过即可
                e.printStackTrace();
            }
        }
        if (localDates.isEmpty()) {
            return Collections.emptyMap();
        }

        // 2) 找出区间端点，仅发 1 次 SQL
        LocalDate minDate = Collections.min(localDates);
        LocalDate maxDate = Collections.max(localDates);
        List<LeaveApply> records = leaveApplyDao.selectApprovedLeaveInRange(
                parseToSqlDate(minDate), parseToSqlDate(maxDate));

        // 3) 在内存中按目标日期聚合 distinct 工号
        Map<String, Set<Integer>> dateToNumbers = new HashMap<>();
        for (LocalDate ld : localDates) {
            dateToNumbers.put(ld.format(DATE_FORMATTER), new HashSet<>());
        }
        if (records != null) {
            for (LeaveApply la : records) {
                LocalDate start = safeParse(la.getStartDate());
                LocalDate end = safeParse(la.getEndDate());
                if (start == null || end == null) {
                    continue;
                }
                Integer number = la.getNumber();
                for (LocalDate ld : localDates) {
                    // 请假区间 [start, end] 覆盖目标日期 ld  ⇔  start <= ld <= end
                    if (!ld.isBefore(start) && !ld.isAfter(end)) {
                        dateToNumbers.get(ld.format(DATE_FORMATTER)).add(number);
                    }
                }
            }
        }

        // 4) 转成返回的 Map<String, Integer>
        Map<String, Integer> result = new HashMap<>(dateToNumbers.size());
        dateToNumbers.forEach((k, v) -> result.put(k, v.size()));
        return result;
    }

    /**
     * 将 LocalDate 转为 java.sql.Date，供 MyBatis 绑定到 DATE 列参数。
     */
    private static java.sql.Date parseToSqlDate(LocalDate ld) {
        return java.sql.Date.valueOf(ld);
    }

    /**
     * 安全解析 yyyy-MM-dd 字符串，失败返回 null。
     */
    private static LocalDate safeParse(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(s, DATE_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
}