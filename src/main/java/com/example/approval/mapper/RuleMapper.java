package com.example.approval.mapper;

import com.example.approval.model.Rule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RuleMapper {
    Rule selectById(@Param("id") Long id);

    int updateApprovalStatus(@Param("id") Long id,
                             @Param("approvalStatus") Integer approvalStatus,
                             @Param("approvalTime") java.sql.Timestamp approvalTime);
}