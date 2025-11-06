package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.vo.request.ClientDetailVO;
import com.example.entity.vo.request.RuntimeDetailVO;
import com.example.service.ClientService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.example.utils.Const;
import com.example.entity.dto.Client;
@RestController
@RequestMapping("/monitor")
public class ClientController {
    @Resource
    ClientService clientService;

    @GetMapping("register")
    public RestBean<Void> register(@RequestHeader("Authorization") String token){
        return clientService.verifyAndRegister(token)?RestBean.success():RestBean.failure(401,"客户端注册失败，请检查token是否正确");
    }

    @PostMapping("/detail")
    public RestBean<Void> updateClientDetail(@RequestAttribute(Const.ATTR_Client) Client client, @RequestBody @Valid ClientDetailVO vo){
        clientService.UpdateClientDetail(vo,client);
        return RestBean.success();
    }
    @PostMapping("/runtime")
    public RestBean<Void> updateRuntimeDetail(@RequestAttribute(Const.ATTR_Client) Client client, @RequestBody @Valid RuntimeDetailVO vo){
         clientService.UpdateRuntimeDetail(vo,client);
         return RestBean.success();
    }
}
