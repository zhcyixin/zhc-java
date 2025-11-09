package com.zhc.model.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Excel导入导出示例实体类
 *
 * @author zhouhengchao
 * @since 2025-01-09
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserExcelData {

    @ExcelProperty(value = "用户ID", index = 0)
    private Long userId;

    @ExcelProperty(value = "用户名", index = 1)
    private String username;

    @ExcelProperty(value = "邮箱", index = 2)
    private String email;

    @ExcelProperty(value = "年龄", index = 3)
    private Integer age;

    @ExcelProperty(value = "创建时间", index = 4)
    private Date createTime;
}
