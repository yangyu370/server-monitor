package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.Client;
import com.example.entity.vo.request.ClientDetailVO;
import com.example.entity.vo.request.RenameClientVO;
import com.example.entity.vo.request.RenameNodeVO;
import com.example.entity.vo.request.RuntimeDetailVO;
import com.example.entity.vo.response.ClientDetailsVO;
import com.example.entity.vo.response.ClientPreviewVO;
import com.example.entity.vo.response.ClientSimpleVO;
import com.example.entity.vo.response.RuntimeHistoryVO;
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

}
