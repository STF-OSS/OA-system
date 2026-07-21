package com.oa7.service.Impl;

import com.oa7.dao.EmpDao;
import com.oa7.pojo.Emp;
import com.oa7.pojo.Sign;
import com.oa7.repository.SignElasticsearchRepository;
import com.oa7.service.LeaveApplyService;
import com.oa7.service.SignService;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import static org.elasticsearch.index.query.QueryBuilders.*;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service("signService")
public class SignServiceElasticsearchImpl implements SignService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String SIGN_TYPE_MORNING = "a";
    private static final String SIGN_TYPE_EVENING = "p";
    private static final String SIGN_STATE_SIGNED = "已签到";
    private static final int DEFAULT_STATISTICS_DAYS = 5;

    @Autowired
    private SignElasticsearchRepository signRepository;

    @Autowired
    private EmpDao empDao;

    @Autowired
    private LeaveApplyService leaveApplyService;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Override
    public RESP getDailyStatistics(int currentPage, int pageSize) {
        Pageable pageable = PageRequest.of(currentPage - 1, pageSize);
        Page<Sign> page = signRepository.findAllByOrderByTimestampDesc(pageable);

        List<Map<String, Object>> resultList = new ArrayList<>();
        Map<String, Map<String, Object>> dateMap = new HashMap<>();

        int totalEmployees = getTotalEmployeeCount();

        for (Sign sign : page.getContent()) {
            String dateOnly = getDateOnly(sign);
            if (dateOnly == null || dateOnly.isEmpty()) {
                continue;
            }

            dateMap.computeIfAbsent(dateOnly, k -> new HashMap<String, Object>() {{
                put("date", k);
                put("yc", 0);
                put("nc", 0);
            }});

            Map<String, Object> dateStats = dateMap.get(dateOnly);
            if (SIGN_STATE_SIGNED.equals(sign.getState())) {
                dateStats.put("yc", (int) dateStats.get("yc") + 1);
            }
        }

        List<String> dates = new ArrayList<>(dateMap.keySet());
        Map<String, Integer> leaveCounts = leaveApplyService.countApprovedLeaveByDateBatch(dates);

        for (Map<String, Object> dateStats : dateMap.values()) {
            String date = dateStats.get("date").toString();
            int approvedLeave = leaveCounts.getOrDefault(date, 0);
            int requiredSign = totalEmployees - approvedLeave;
            int signed = (int) dateStats.get("yc");
            int unsigned = Math.max(0, requiredSign - signed);

            dateStats.put("nc", unsigned);
            dateStats.put("requiredSign", requiredSign);
            dateStats.put("approvedLeave", approvedLeave);
        }

        List<Map<String, Object>> sortedList = new ArrayList<>(dateMap.values());
        sortedList.sort((a, b) -> b.get("date").toString().compareTo(a.get("date").toString()));

        return RESP.ok(sortedList, currentPage, (int) page.getTotalElements());
    }

    @Override
    public RESP getDailyDetails(String date) {
        Map<String, Object> result = new HashMap<>();

        int totalEmployees = getTotalEmployeeCount();
        int approvedLeave = leaveApplyService.countApprovedLeaveByDate(date);
        int requiredSign = totalEmployees - approvedLeave;

        long morningSignedCount = signRepository.countByDateOnlyAndTypeAndState(date, SIGN_TYPE_MORNING, SIGN_STATE_SIGNED);
        long morningUnsignedCount = Math.max(0, requiredSign - morningSignedCount);

        long eveningSignedCount = signRepository.countByDateOnlyAndTypeAndState(date, SIGN_TYPE_EVENING, SIGN_STATE_SIGNED);
        long eveningUnsignedCount = Math.max(0, requiredSign - eveningSignedCount);

        result.put("morningSignedCount", morningSignedCount);
        result.put("morningUnsignedCount", morningUnsignedCount);
        result.put("eveningSignedCount", eveningSignedCount);
        result.put("eveningUnsignedCount", eveningUnsignedCount);
        result.put("totalSignedCount", morningSignedCount + eveningSignedCount);
        result.put("totalUnsignedCount", morningUnsignedCount + eveningUnsignedCount);

        return RESP.ok(result);
    }

    @Override
    public RESP getTodaySignedCount() {
        String today = LocalDate.now().format(DATE_FORMATTER);

        int totalEmployees = getTotalEmployeeCount();
        int approvedLeave = leaveApplyService.countApprovedLeaveByDate(today);
        int requiredSign = totalEmployees - approvedLeave;

        long morningSignedCount = signRepository.countByDateOnlyAndTypeAndState(today, SIGN_TYPE_MORNING, SIGN_STATE_SIGNED);

        Map<String, Object> result = new HashMap<>();
        result.put("total", morningSignedCount);
        result.put("morningSigned", morningSignedCount);
        result.put("requiredSign", requiredSign);
        result.put("approvedLeave", approvedLeave);

        return RESP.ok(result);
    }

    @Override
    public RESP getStatisticsChart() {
        return getStatisticsChart(DEFAULT_STATISTICS_DAYS);
    }

    /**
     * 获取近 N 日签到统计图表数据（ECharts格式）。
     *
     * @param days 统计天数，默认5天
     * @return 包含日期列表、已签到人数、未签到人数、需签到人数
     */
    public RESP getStatisticsChart(int days) {
        int effectiveDays = Math.max(1, days);

        List<String> dates = generateRecentDates(effectiveDays);
        int totalEmployees = getTotalEmployeeCount();

        Map<String, Integer> leaveCounts = leaveApplyService.countApprovedLeaveByDateBatch(dates);

        List<Long> signedData = new ArrayList<>(effectiveDays);
        List<Long> unsignedData = new ArrayList<>(effectiveDays);
        List<Long> totalData = new ArrayList<>(effectiveDays);

        for (String date : dates) {
            int approvedLeave = leaveCounts.getOrDefault(date, 0);
            int requiredSign = totalEmployees - approvedLeave;
            long signedCount = signRepository.countByDateOnlyAndTypeAndState(date, SIGN_TYPE_MORNING, SIGN_STATE_SIGNED);
            long unsignedCount = Math.max(0L, requiredSign - signedCount);

            signedData.add(signedCount);
            unsignedData.add(unsignedCount);
            totalData.add((long) requiredSign);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("signedCount", signedData);
        result.put("unsignedCount", unsignedData);
        result.put("requiredSign", totalData);
        result.put("totalEmployees", totalEmployees);

        return RESP.ok(result);
    }

    /**
     * 获取员工总数。
     *
     * @return 员工总数
     */
    public int getTotalEmployeeCount() {
        return empDao.countUser();
    }

    /**
     * 生成最近 N 天的日期列表（包含今天），按时间正序排列。
     *
     * @param days 天数
     * @return 日期字符串列表（yyyy-MM-dd格式）
     */
    private List<String> generateRecentDates(int days) {
        List<String> dates = new ArrayList<>(days);
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.format(DATE_FORMATTER));
        }

        return dates;
    }

    

    /**
     * 安全获取签到记录的日期部分。
     * 优先使用 dateOnly 字段，其次从 signDate 中截取前10位。
     *
     * @param sign 签到记录
     * @return 日期字符串（yyyy-MM-dd格式），失败返回null
     */
    private String getDateOnly(Sign sign) {
        if (sign == null) {
            return null;
        }

        String dateOnly = sign.getDateOnly();
        if (dateOnly != null && !dateOnly.isEmpty()) {
            return dateOnly;
        }

        String signDate = sign.getSignDate();
        if (signDate != null && signDate.length() >= 10) {
            return signDate.substring(0, 10);
        }

        return null;
    }

    @Override
    public RESP searchSignRecords(String date, Integer number, String deptName, String state, int currentPage, int pageSize) {
        System.err.println("=== searchSignRecords 开始 ===");
        System.err.println("参数: date=" + date + ", number=" + number + ", deptName=" + deptName + ", state=" + state);
        
        NativeSearchQueryBuilder queryBuilder = new NativeSearchQueryBuilder();

        BoolQueryBuilder boolQuery = new BoolQueryBuilder();
        
        boolQuery.must(termQuery("type", SIGN_TYPE_MORNING));

        if (isNotBlank(date)) {
            boolQuery.must(termQuery("dateOnly", date.trim()));
        }

        if (number != null) {
            boolQuery.must(termQuery("number", number));
        }

        if (isNotBlank(deptName)) {
            boolQuery.must(matchQuery("dept_name", deptName.trim()));
        }

        if (isNotBlank(state)) {
            boolQuery.must(termQuery("state", state.trim()));
        }

        queryBuilder.withQuery(boolQuery);
        queryBuilder.withSort(Sort.by(Sort.Direction.DESC, "timestamp"));
        queryBuilder.withPageable(PageRequest.of(currentPage - 1, pageSize));

        NativeSearchQuery query = queryBuilder.build();
        SearchHits<Sign> searchHits = elasticsearchOperations.search(query, Sign.class);

        System.err.println("ES查询完成，总命中数=" + searchHits.getTotalHits());

        List<Sign> resultList = new ArrayList<>();
        for (var hit : searchHits.getSearchHits()) {
            Sign sign = hit.getContent();
            System.err.println("ES原始记录: number=" + sign.getNumber() + ", name=" + sign.getName() + ", dept_name=" + sign.getDept_name() + ", state=" + sign.getState());
            resultList.add(sign);
        }

        System.err.println("调用 enrichSignRecords，记录数=" + resultList.size());
        resultList = enrichSignRecords(resultList);

        System.err.println("enrichSignRecords 完成");
        for (Sign sign : resultList) {
            System.err.println("处理后记录: number=" + sign.getNumber() + ", name=" + sign.getName() + ", dept_name=" + sign.getDept_name());
        }

        long totalHits = searchHits.getTotalHits();
        int total = totalHits > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) totalHits;

        System.err.println("=== searchSignRecords 结束 ===");
        return RESP.ok(resultList, currentPage, total);
    }

    private boolean isNotBlank(String str) {
        return str != null && !str.trim().isEmpty();
    }

    private List<Sign> enrichSignRecords(List<Sign> signs) {
        System.err.println("=== enrichSignRecords 开始 ===");
        if (signs == null || signs.isEmpty()) {
            System.err.println("签到记录为空，无需补充员工信息");
            System.err.println("=== enrichSignRecords 结束 ===");
            return signs;
        }

        System.err.println("开始补充 " + signs.size() + " 条签到记录的员工信息");
        Map<Integer, Emp> empCache = new HashMap<>();

        for (Sign sign : signs) {
            try {
                Emp emp = empCache.get(sign.getNumber());
                if (emp == null) {
                    System.err.println("查询员工工号 " + sign.getNumber() + " 的信息");
                    emp = empDao.selectByEmpNumber(sign.getNumber());
                    empCache.put(sign.getNumber(), emp);
                    System.err.println("查询结果: " + (emp != null ? emp.getName() + "/" + emp.getDept_name() : "未找到"));
                }
                if (emp != null) {
                    sign.setName(emp.getName());
                    sign.setDept_name(emp.getDept_name());
                    System.err.println("补充成功: number=" + sign.getNumber() + ", name=" + emp.getName() + ", dept_name=" + emp.getDept_name());
                } else {
                    sign.setName("未知员工");
                    sign.setDept_name("未知部门");
                    System.err.println("员工 " + sign.getNumber() + " 未找到，设置为未知");
                }
            } catch (Exception e) {
                sign.setName("未知员工");
                sign.setDept_name("未知部门");
                System.err.println("补充员工 " + sign.getNumber() + " 信息失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
        System.err.println("员工信息补充完成");
        System.err.println("=== enrichSignRecords 结束 ===");
        return signs;
    }
}
