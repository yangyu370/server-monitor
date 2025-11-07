package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.Client;
import com.example.entity.vo.request.ClientDetailVO;
import com.example.entity.vo.request.RenameClientVO;
import com.example.entity.vo.request.RuntimeDetailVO;
import com.example.entity.vo.response.ClientPreviewVO;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ClientService extends IService<Client> {
    boolean verifyAndRegister(String token);
    Client findClientByToken(String token);
    Client findClientById(int id);
    void UpdateClientDetail(ClientDetailVO vo,Client client);
    void UpdateRuntimeDetail(RuntimeDetailVO vo,Client client);
    List<ClientPreviewVO> listAllClient();
    void RenameClient(RenameClientVO vo);
}
