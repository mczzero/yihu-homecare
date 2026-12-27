package com.yihu.trade.service;

import com.yihu.common.BizException;
import com.yihu.common.R;

final class RemoteSupport {
    private RemoteSupport() {
    }

    static <T> T data(R<T> response) {
        if (response == null) {
            throw new BizException(503, "上游服务无响应，请稍后重试");
        }
        if (response.getCode() != 200) {
            throw new BizException(response.getCode() == 500 ? 503 : response.getCode(), response.getMessage());
        }
        return response.getData();
    }
}
