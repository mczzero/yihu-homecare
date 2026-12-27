package com.yihu.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("family_member")
public class FamilyMember {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String relation;
    private String gender;
    private Integer age;
    private String phone;
    private String allergies;
    private String medicalHistory;
    private String mobility;
    private String careNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
