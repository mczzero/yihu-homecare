package com.yihu.common;

import java.io.Serializable;
import java.util.List;

public record PageResult<T>(List<T> records, long total, long page, long size) implements Serializable {
}
