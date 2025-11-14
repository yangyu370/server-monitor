package com.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.dto.Client;
import com.example.entity.dto.ClientDetail;
import com.example.entity.dto.ClientSsh;
import com.example.entity.vo.request.*;
import com.example.entity.vo.response.*;
import com.example.mapper.ClientDetailMapper;
import com.example.mapper.ClientMapper;
import com.example.mapper.ClientSshMapper;
import com.example.service.ClientService;
import com.example.utils.InfluxDbUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class ClientServiceImpl extends ServiceImpl<ClientMapper, Client> implements ClientService {
    private String registerToken=this.generateNewToken();

    private final Map<Integer,Client> cacheClientId=new ConcurrentHashMap<>();
    private final Map<String,Client> cacheClientToken=new ConcurrentHashMap<>();
    private final ReentrantLock lock=new ReentrantLock();
    @Resource
    ClientDetailMapper detailMapper;
    @Resource
    InfluxDbUtils influx;
    @Resource
    ClientSshMapper sshMapper;
    @PostConstruct
    public void init(){
        cacheClientId.clear();
        cacheClientToken.clear();
        this.list().forEach(this::addClientCache);
    }

    @Override
    public String registerToken() {
        return registerToken;
    }

    @Override
    public boolean verifyAndRegister(String token) {
        lock.lock();
        try{
            if(this.registerToken.equals(token)){
                int id=this.randomId();
                Client client=new Client(id,"未命名主机",token,new Date(),"cn","未命名节点");
                if(this.save(client)){
                    this.addClientCache(client);
                    registerToken=this.generateNewToken();
                    return true;
                }
            }
            return false;
        }finally {
            lock.unlock();
        }
    }

    @Override
    public Client findClientByToken(String token) {
        return cacheClientToken.get(token);
    }
    @Override
    public Client findClientById(int id) {
        return cacheClientId.get(id);
    }

    @Override
    public void UpdateClientDetail(ClientDetailVO vo,Client client) {
         ClientDetail detail=new ClientDetail();
         BeanUtils.copyProperties(vo,detail);
         detail.setId(client.getId());
         if(Objects.nonNull(detailMapper.selectById(client.getId()))){
             detailMapper.updateById(detail);
         }else{
           detailMapper.insert(detail);
         }
         }
    private final Map<Integer,RuntimeDetailVO> currentRuntime=new ConcurrentHashMap<>();
    @Override
    public void UpdateRuntimeDetail(RuntimeDetailVO vo, Client client) {
        currentRuntime.put(client.getId(), vo);
        influx.writeRuntimeData(client.getId(),vo);
    }

    @Override
    public List<ClientPreviewVO> listAllClient() {
        return cacheClientId.values().stream().map(client -> {
            ClientPreviewVO vo=client.asViewObject(ClientPreviewVO.class);
            BeanUtils.copyProperties(detailMapper.selectById(client.getId()),vo);
            RuntimeDetailVO runtimeDetailVO = currentRuntime.get(client.getId());
            if(this.isOnline(runtimeDetailVO)) {
                BeanUtils.copyProperties(runtimeDetailVO, vo);
                vo.setOnline(true);
            }
            return vo;
        }).toList();
    }

    @Override
    public void RenameClient(RenameClientVO vo) {
        this.update(Wrappers.<Client>update().eq("id",vo.getId()).set("name",vo.getName()));
        this.init();
    }

    @Override
    public ClientDetailsVO clientDetails(int clientId) {
        ClientDetailsVO vo=this.cacheClientId.get(clientId).asViewObject(ClientDetailsVO.class);
        BeanUtils.copyProperties(detailMapper.selectById(clientId),vo);
        vo.setOnline(this.isOnline(currentRuntime.get(clientId)));
        return vo;
    }

    @Override
    public void RenameNode(RenameNodeVO vo) {
        this.update(Wrappers.<Client>update().eq("id",vo.getId()).set("node",vo.getNode())
                .set("location",vo.getLocation()));
        this.init();
    }

    @Override
    public RuntimeDetailVO clientRuntimeNow(int clientId) {
        return currentRuntime.get(clientId);
    }

    @Override
    public RuntimeHistoryVO clientRuntimeHistory(int clientId) {
        RuntimeHistoryVO vo=influx.readRuntimeHistory(clientId);
        ClientDetail detail=detailMapper.selectById(clientId);
        BeanUtils.copyProperties(detail,vo);
        return vo;
    }

    @Override
    public void DeleteClient(int clientId) {
        this.removeById(clientId);
        detailMapper.deleteById(clientId);
        this.init();
        currentRuntime.remove(clientId);
    }

    @Override
    public List<ClientSimpleVO> listSimpleList() {
        return cacheClientId.values().stream().map(client -> {
            ClientSimpleVO vo=client.asViewObject(ClientSimpleVO.class);
            BeanUtils.copyProperties(detailMapper.selectById(client.getId()),vo);
            return vo;
        }).toList();
    }

    @Override
    public void saveClientSshConnection(SshConnectionVO vo) {
         Client client=cacheClientId.get(vo.getId());
         if(client==null) return;
         ClientSsh ssh=new ClientSsh();
         BeanUtils.copyProperties(vo,ssh);
         if(Objects.nonNull(sshMapper.selectById(client.getId()))){
             sshMapper.updateById(ssh);
         }else{
             sshMapper.insert(ssh);
         }
    }

    @Override
    public SshSettingsVO sshSettings(int clientId) {
        ClientDetail detail=detailMapper.selectById(clientId);
        ClientSsh ssh=sshMapper.selectById(clientId);
        SshSettingsVO vo;
        if(ssh==null){
            vo=new SshSettingsVO();
        }else{
            vo=ssh.asViewObject(SshSettingsVO.class);
        }
        vo.setIp(detail.getIp());
        return vo;
    }

    private boolean isOnline(RuntimeDetailVO runtime){
        return runtime != null&&System.currentTimeMillis()-runtime.getTimestamp()<1000*60;
    }

    private String generateNewToken() {
        String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(24);
        for (int i = 0; i < 24; i++)
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        return sb.toString();
    }
    private int randomId(){
        SecureRandom random = new SecureRandom();
        return random.nextInt(90000000)+10000000;
    }
   private void addClientCache(Client client){
         cacheClientId.put(client.getId(),client);
         cacheClientToken.put(client.getToken(),client);
   }
}
