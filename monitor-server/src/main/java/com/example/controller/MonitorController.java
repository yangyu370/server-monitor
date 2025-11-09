package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.vo.request.RenameClientVO;
import com.example.entity.vo.request.RenameNodeVO;
import com.example.entity.vo.request.RuntimeDetailVO;
import com.example.entity.vo.response.ClientDetailsVO;
import com.example.entity.vo.response.ClientPreviewVO;
import com.example.entity.vo.response.RuntimeHistoryVO;
import com.example.service.ClientService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {
    @Resource
    ClientService clientService;

    @GetMapping("/list")
    public RestBean<List<ClientPreviewVO>> listAllClient(){
        return RestBean.success(clientService.listAllClient());
    }

    @PostMapping("/rename")
    public RestBean<Void> renameClient(@RequestBody @Valid RenameClientVO vo){
        clientService.RenameClient(vo);
         return RestBean.success();
    }
    @PostMapping("/node")
    public RestBean<Void> renameNode(@RequestBody @Valid RenameNodeVO vo){
         clientService.RenameNode(vo);
         return RestBean.success();
    }
    @GetMapping("/details")
    public RestBean<ClientDetailsVO> details(@RequestParam Integer clientId){
       return RestBean.success(clientService.clientDetails(clientId));
    }

    @GetMapping("/runtime-history")
    public RestBean<RuntimeHistoryVO> runtimeHistory(@RequestParam Integer clientId){
        return RestBean.success(clientService.clientRuntimeHistory(clientId));
    }

    @GetMapping("/runtime-now")
    public RestBean<RuntimeDetailVO> runtimeNow(@RequestParam Integer clientId){
        return RestBean.success(clientService.clientRuntimeNow(clientId));
    }

    @GetMapping("/register")
    public RestBean<String> RegisterToken(){
        return RestBean.success(clientService.registerToken());
    }
    @GetMapping("/delete")
    public RestBean<String> deleteClient(int clientId){
        clientService.DeleteClient(clientId);
        return RestBean.success();
    }

}
