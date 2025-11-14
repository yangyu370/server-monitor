package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.Client;
import com.example.entity.vo.request.*;
import com.example.entity.vo.response.*;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ClientService extends IService<Client> {
    String registerToken();
    boolean verifyAndRegister(String token);
    Client findClientByToken(String token);
    Client findClientById(int id);
    void UpdateClientDetail(ClientDetailVO vo,Client client);
    void UpdateRuntimeDetail(RuntimeDetailVO vo,Client client);
    List<ClientPreviewVO> listAllClient();
    void RenameClient(RenameClientVO vo);
    ClientDetailsVO clientDetails(int clientId);
    void RenameNode(RenameNodeVO vo);
    RuntimeDetailVO clientRuntimeNow(int clientId);
    RuntimeHistoryVO clientRuntimeHistory(int clientId);
    void DeleteClient(int clientId);
    List<ClientSimpleVO> listSimpleList();
    void saveClientSshConnection(SshConnectionVO vo);
    SshSettingsVO sshSettings(int clientId);
}
