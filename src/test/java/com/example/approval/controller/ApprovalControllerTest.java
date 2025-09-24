package com.example.approval.controller;

import com.example.approval.dto.ApprovalHistoryItemDTO;
import com.example.approval.dto.ProcessNodeDTO;
import com.example.approval.dto.SubmitApprovalRequest;
import com.example.approval.service.ApprovalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class ApprovalControllerTest {

    @Test
    void controller_routes_delegate_to_service() throws Exception {
        ApprovalService service = mock(ApprovalService.class);
        ApprovalController controller = new ApprovalController(service);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        ObjectMapper om = new ObjectMapper();

        // submit
        SubmitApprovalRequest req = new SubmitApprovalRequest();
        SubmitApprovalRequest.Approver a = new SubmitApprovalRequest.Approver();
        a.setUserId(1L); a.setUserName("A");
        req.setApprovers(Arrays.asList(a));
        mvc.perform(post("/api/rules/10/approval/submit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
            .andReturn();
        ArgumentCaptor<SubmitApprovalRequest> reqCap = ArgumentCaptor.forClass(SubmitApprovalRequest.class);
        verify(service).submitApproval(eq(10L), reqCap.capture());
        assertEquals(1, reqCap.getValue().getApprovers().size());

        // approve
        mvc.perform(post("/api/rules/10/approval/approve")
                .param("approverUserId", "100")
                .param("opinion", "ok")
                .param("remark", "r"))
            .andReturn();
        verify(service).approve(10L, 100L, "ok", "r");

        // reject
        mvc.perform(post("/api/rules/11/approval/reject")
                .param("approverUserId", "200")
                .param("opinion", "no")
                .param("remark", "r"))
            .andReturn();
        verify(service).reject(11L, 200L, "no", "r");

        // history
        when(service.getApprovalHistory(12L)).thenReturn(Arrays.asList(new ApprovalHistoryItemDTO()));
        mvc.perform(get("/api/rules/12/approval/history"))
            .andReturn();
        verify(service).getApprovalHistory(12L);

        // process
        when(service.getProcessNodes(13L)).thenReturn(Arrays.asList(new ProcessNodeDTO(), new ProcessNodeDTO(), new ProcessNodeDTO()));
        mvc.perform(get("/api/rules/13/approval/process"))
            .andReturn();
        verify(service).getProcessNodes(13L);
    }
}