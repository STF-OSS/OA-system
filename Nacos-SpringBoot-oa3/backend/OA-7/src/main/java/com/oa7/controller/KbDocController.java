package com.oa7.controller;

import com.oa7.pojo.KbDoc;
import com.oa7.service.KbDocService;
import com.oa7.util.RESP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端 - AI 客服知识库管理
 *
 * 完整路由前缀：/api/v1/admin/kb-docs
 */
@RestController
@RequestMapping("/kb-docs")
public class KbDocController {

    @Autowired
    private KbDocService kbDocService;

    @GetMapping
    public RESP list(
            @RequestParam(defaultValue = "1") int currentPage,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return kbDocService.list(currentPage, pageSize, keyword);
    }

    @GetMapping("/{id}")
    public RESP getById(@PathVariable Integer id) {
        return kbDocService.getById(id);
    }

    @PostMapping
    public RESP add(@RequestBody KbDoc doc) {
        return kbDocService.add(doc);
    }

    @PutMapping("/{id}")
    public RESP update(@PathVariable Integer id, @RequestBody KbDoc doc) {
        return kbDocService.update(id, doc);
    }

    @DeleteMapping("/{id}")
    public RESP delete(@PathVariable Integer id) {
        return kbDocService.delete(id);
    }

    @PostMapping("/reload-index")
    public RESP reloadIndex() {
        return kbDocService.reloadIndex();
    }
}
