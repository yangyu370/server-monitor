package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.Client;
import com.example.entity.vo.request.ClientDetailVO;
import org.springframework.stereotype.Service;

public interface ClientService extends IService<Client> {
    boolean verifyAndRegister(String token);
    Client findClientByToken(String token);
    Client findClientById(int id);
    void UpdateClientDetail(ClientDetailVO vo,Client client);
}
