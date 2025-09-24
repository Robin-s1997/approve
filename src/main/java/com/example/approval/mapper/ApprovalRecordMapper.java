package com.example.approval.mapper;

import com.example.approval.model.ApprovalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ApprovalRecordMapper {

    /**
     * 审批历史：仅包含提交记录（提交者+待审批）和审批结果（通过/驳回），按时间降序
     */
    List<ApprovalRecord> listSubmitApproveRejectHistory(@Param("ruleId") Long ruleId);

    /**
     * 节点2（待审批名单）：审批人记录，状态为待审批
     */
    List<ApprovalRecord> listPendingApprovers(@Param("ruleId") Long ruleId);

    /**
     * 节点2（已审批详情）：审批人记录，状态为通过或驳回
     */
    List<ApprovalRecord> listFinishedApprovals(@Param("ruleId") Long ruleId);

    /**
     * 最近一次提交记录（提交者）
     */
    ApprovalRecord selectLatestSubmitRecord(@Param("ruleId") Long ruleId);

    /**
     * 将上一轮未审批完成的审批人记录标记为上一轮（creator_flag=3）
     */
    int markOldPendingApproversAsPrevious(@Param("ruleId") Long ruleId);

    /**
     * 插入单条审批记录（用于提交者记录或单审批人记录）
     */
    int insertApprovalRecord(ApprovalRecord record);

    /**
     * 批量插入审批人待审批记录
     */
    int batchInsertApprovalRecords(@Param("records") List<ApprovalRecord> records);

    /**
     * 查找当前轮该审批人的待审批记录
     */
    ApprovalRecord selectPendingApprover(@Param("ruleId") Long ruleId, @Param("userId") Long userId);

    /**
     * 更新审批记录状态并写入意见与更新时间
     */
    int updateRecordStatus(@Param("id") Long id,
                           @Param("status") Integer status,
                           @Param("opinion") String opinion,
                           @Param("remark") String remark,
                           @Param("updateTime") java.sql.Timestamp updateTime);

    /**
     * 统计当前轮待审批的审批人数量
     */
    int countPendingApprovers(@Param("ruleId") Long ruleId);

    /**
     * 统计当前轮已驳回的审批人数量
     */
    int countRejects(@Param("ruleId") Long ruleId);
}