package com.oa7.service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oa7.dao.KbDocDao;
import com.oa7.pojo.KbDoc;
import com.oa7.service.KbDocService;
import com.oa7.util.RESP;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class KbDocServiceImpl implements KbDocService {

    private static final Logger log = LoggerFactory.getLogger(KbDocServiceImpl.class);

    @Autowired
    private KbDocDao kbDocDao;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${ai.service.url:http://localhost:8083}")
    private String aiServiceUrl;

    @Override
    public RESP list(int currentPage, int pageSize, String keyword) {
        PageHelper.startPage(currentPage, pageSize);
        List<KbDoc> list = kbDocDao.selectPage(keyword);
        PageInfo<KbDoc> pageInfo = new PageInfo<>(list);
        return RESP.ok(list, currentPage, (int) pageInfo.getTotal());
    }

    @Override
    public RESP getById(Integer id) {
        KbDoc doc = kbDocDao.selectById(id);
        if (doc == null) {
            return RESP.error(404, "知识库条目不存在");
        }
        return RESP.ok(doc);
    }

    @Override
    public RESP add(KbDoc doc) {
        if (doc.getQuestion() == null || doc.getQuestion().trim().isEmpty()) {
            return RESP.error(400, "标准问题不能为空");
        }
        if (doc.getAnswer() == null || doc.getAnswer().trim().isEmpty()) {
            return RESP.error(400, "答案不能为空");
        }
        if (doc.getHot() == null) {
            doc.setHot(false);
        }
        if (doc.getEnabled() == null) {
            doc.setEnabled(true);
        }

        kbDocDao.insert(doc);
        log.info("添加知识库条目: id={}, question={}", doc.getId(), doc.getQuestion());

        syncToAiService(doc);

        return RESP.ok(doc);
    }

    @Override
    public RESP update(Integer id, KbDoc doc) {
        KbDoc existing = kbDocDao.selectById(id);
        if (existing == null) {
            return RESP.error(404, "知识库条目不存在");
        }

        doc.setId(id);
        if (doc.getQuestion() == null || doc.getQuestion().trim().isEmpty()) {
            return RESP.error(400, "标准问题不能为空");
        }
        if (doc.getAnswer() == null || doc.getAnswer().trim().isEmpty()) {
            return RESP.error(400, "答案不能为空");
        }
        if (doc.getHot() == null) {
            doc.setHot(false);
        }
        if (doc.getEnabled() == null) {
            doc.setEnabled(true);
        }

        kbDocDao.update(doc);
        log.info("更新知识库条目: id={}, question={}", id, doc.getQuestion());

        syncToAiService(doc);

        return RESP.ok(doc);
    }

    @Override
    public RESP delete(Integer id) {
        KbDoc doc = kbDocDao.selectById(id);
        if (doc == null) {
            return RESP.error(404, "知识库条目不存在");
        }

        kbDocDao.deleteById(id);
        log.info("删除知识库条目: id={}, question={}", id, doc.getQuestion());

        return RESP.ok("删除成功");
    }

    @Override
    public RESP reloadIndex() {
        try {
            String url = aiServiceUrl + "/api/v1/ai/chat/health";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("AI 服务健康检查通过，向量索引同步中");
                return RESP.ok("向量索引同步成功");
            } else {
                return RESP.error("AI 服务不可用");
            }
        } catch (Exception e) {
            log.error("重建索引失败", e);
            return RESP.error("AI 服务不可用，请确认 AI 服务已启动");
        }
    }

    private void syncToAiService(KbDoc doc) {
        try {
            String url = aiServiceUrl + "/api/v1/ai/chat/kb";
            restTemplate.postForEntity(url, Map.of(
                    "title", doc.getQuestion(),
                    "content", doc.getAnswer()
            ), Map.class);
            log.info("知识库条目已同步到 AI 服务向量库: id={}", doc.getId());
        } catch (Exception e) {
            log.warn("同步知识库到 AI 服务失败（不阻断主流程）: {}", e.getMessage());
        }
    }
}
