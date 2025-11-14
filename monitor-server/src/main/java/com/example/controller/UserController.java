package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.vo.request.ChangePassWordVO;
import com.example.entity.vo.request.CreateSubAccountVO;
import com.example.entity.vo.request.ModifyEmailVO;
import com.example.entity.vo.response.SubAccountVO;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.example.utils.Const;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Resource
    AccountService accountService;

    @PostMapping("/change-password")
    public RestBean<Void> changePassword(@RequestBody @Valid ChangePassWordVO vo,
                                         @RequestAttribute(Const.ATTR_USER_ID) int userId){
        return accountService.changePassword(userId,vo.getPassword(),vo.getNew_password()) ?
                RestBean.success():RestBean.failure(400,"原密码输入错误");
    }

    @PostMapping("/sub/create")
    public RestBean<Void> createSubAccount(@RequestBody @Valid CreateSubAccountVO vo){
         accountService.createSubAccount(vo);
         return RestBean.success();
    }
    @GetMapping("/sub/delete")
    public RestBean<Void> deleteSubAccount(int uid,@RequestAttribute(Const.ATTR_USER_ID) int userId){
        if(uid==userId)
            return RestBean.failure(401,"非法参数");
        accountService.deleteSubAccount(uid);
        return RestBean.success();
    }
    @GetMapping("/sub/list")
    public RestBean<List<SubAccountVO>> listSubAccount(){
        return RestBean.success(accountService.listSubAccount());
    }
    @PostMapping("/modify-email")
    public RestBean<Void> modifyEmail(@RequestAttribute(Const.ATTR_USER_ID) int userId,
                                      @RequestBody @Valid ModifyEmailVO vo){
        String message = accountService.modifyEmail(userId,vo);
        if(message != null)
            return RestBean.failure(400,message);
        else
          return RestBean.success();
    }
}
