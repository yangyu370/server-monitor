package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.vo.request.RenameClientVO;
import com.example.entity.vo.request.RenameNodeVO;
import com.example.entity.vo.request.RuntimeDetailVO;
import com.example.entity.vo.request.SshConnectionVO;
import com.example.entity.vo.response.*;
import com.example.service.AccountService;
import com.example.service.ClientService;
import com.example.utils.Const;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {
    @Resource
    ClientService clientService;
    @Resource
    AccountService accountService;
    @GetMapping("/list")
    public RestBean<List<ClientPreviewVO>> listAllClient(@RequestAttribute(Const.ATTR_USER_ID) int userId,
                                                         @RequestAttribute(Const.ATTR_USER_ROLE) String role){
        List<ClientPreviewVO> list=clientService.listAllClient();
        if(this.isAdminAccount(role)){
            return RestBean.success(list);
        }else{
            List<Integer> clients = this.accountAccessClients(userId);
            return RestBean.success(list.stream().filter(vo->
                clients.contains(vo.getId())).toList());
        }
    }

    @GetMapping("/simple-list")
    public RestBean<List<ClientSimpleVO>> simpleClientList(@RequestAttribute(Const.ATTR_USER_ROLE) String role){
      if(this.isAdminAccount(role)){
          return RestBean.success(clientService.listSimpleList());
      }
       return RestBean.noPermission();
    }

    @PostMapping("/rename")
    public RestBean<Void> renameClient(@RequestBody @Valid RenameClientVO vo,
                                       @RequestAttribute(Const.ATTR_USER_ID) int userId,
                                       @RequestAttribute(Const.ATTR_USER_ROLE) String role){
        if(this.permissionCheck(userId,role,vo.getId())){
            clientService.RenameClient(vo);
            return RestBean.success();
        }else
          return RestBean.noPermission();
    }
    @PostMapping("/node")
    public RestBean<Void> renameNode(@RequestBody @Valid RenameNodeVO vo,
                                     @RequestAttribute(Const.ATTR_USER_ID) int userId,
                                     @RequestAttribute(Const.ATTR_USER_ROLE) String role){
        if(this.permissionCheck(userId,role,vo.getId())) {
            clientService.RenameNode(vo);
            return RestBean.success();
        }else
            return RestBean.noPermission();
    }
    @GetMapping("/details")
    public RestBean<ClientDetailsVO> details(@RequestParam Integer clientId,
                                             @RequestAttribute(Const.ATTR_USER_ID) int userId,
                                             @RequestAttribute(Const.ATTR_USER_ROLE) String role){
        if(this.permissionCheck(userId,role,clientId)){
            return RestBean.success(clientService.clientDetails(clientId));
        }else
            return RestBean.noPermission();
    }

    @GetMapping("/runtime-history")
    public RestBean<RuntimeHistoryVO> runtimeHistory(@RequestParam Integer clientId,
                                                     @RequestAttribute(Const.ATTR_USER_ID) int userId,
                                                     @RequestAttribute(Const.ATTR_USER_ROLE) String role){
        if(this.permissionCheck(userId,role,clientId)) {
            return RestBean.success(clientService.clientRuntimeHistory(clientId));
        }else
            return RestBean.noPermission();
    }

    @GetMapping("/runtime-now")
    public RestBean<RuntimeDetailVO> runtimeNow(@RequestParam Integer clientId,
                                                @RequestAttribute(Const.ATTR_USER_ID) int userId,
                                                @RequestAttribute(Const.ATTR_USER_ROLE) String role){
        if(this.permissionCheck(userId,role,clientId)){
            return RestBean.success(clientService.clientRuntimeNow(clientId));
        }else
            return RestBean.noPermission();
    }

    @GetMapping("/register")
    public RestBean<String> RegisterToken(@RequestAttribute(Const.ATTR_USER_ROLE) String role){
        if(this.isAdminAccount(Const.ROLE_ADMIN) ){
            return RestBean.success(clientService.registerToken());
        }else
            return RestBean.noPermission();
    }

    @GetMapping("/delete")
    public RestBean<String> deleteClient(int clientId,@RequestAttribute(Const.ATTR_USER_ROLE) String role){
        if(this.isAdminAccount(role)){
            clientService.DeleteClient(clientId);
            return RestBean.success();
        }else{
            return RestBean.noPermission();
        }
    }

    @PostMapping("/ssh-save")
    public RestBean<Void> saveSshConnection(@RequestBody @Valid SshConnectionVO vo,
                                            @RequestAttribute(Const.ATTR_USER_ROLE) String role,
                                            @RequestAttribute(Const.ATTR_USER_ID) int uid){
        if(this.permissionCheck(uid,role,vo.getId())) {
           clientService.saveClientSshConnection(vo);
           return RestBean.success();
        }else
            return RestBean.noPermission();
    }
    @GetMapping("/ssh")
    public RestBean<SshSettingsVO> sshSetting(int clientId,
                                              @RequestAttribute(Const.ATTR_USER_ROLE) String role,
                                              @RequestAttribute(Const.ATTR_USER_ID) int uid){
        if(this.permissionCheck(uid,role,clientId)){
             return RestBean.success(clientService.sshSettings(clientId));
        }else
            return RestBean.noPermission();
    }
   private List<Integer> accountAccessClients(int uid){
       Account account = accountService.getById(uid);
       return account.getClientsList();
   }
   private boolean isAdminAccount(String role){
        role=role.substring(5);
        return Const.ROLE_ADMIN.equals(role);
   }
   private boolean permissionCheck(int uid,String role,int clientId){
        if(this.isAdminAccount(role)){
            return true;
        }
        return this.accountAccessClients(uid).contains(clientId);
   }
}
