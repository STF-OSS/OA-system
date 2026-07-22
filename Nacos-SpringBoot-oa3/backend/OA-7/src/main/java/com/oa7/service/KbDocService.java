package com.oa7.service;

import com.oa7.pojo.KbDoc;
import com.oa7.util.RESP;

public interface KbDocService {

    RESP list(int currentPage, int pageSize, String keyword);

    RESP getById(Integer id);

    RESP add(KbDoc doc);

    RESP update(Integer id, KbDoc doc);

    RESP delete(Integer id);

    RESP reloadIndex();
}
