package com.example.utils;

import com.example.entity.BaseDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.software.os.OperatingSystem;

import java.io.File;
import java.io.IOException;
import java.net.NetworkInterface;
import java.util.Arrays;
import java.util.Objects;
import java.util.Properties;

@Component
@Slf4j
public class MonitorUtils{
    private final SystemInfo systemInfo=new SystemInfo();
    private final Properties properties=System.getProperties();
    public BaseDetail MonitorBaseDetail(){
       OperatingSystem os=systemInfo.getOperatingSystem();
       HardwareAbstractionLayer HA= systemInfo.getHardware();
       double memory=HA.getMemory().getTotal()/1024.0/1024.0/1024.0;
       double diskSize= Arrays.stream(File.listRoots()).mapToLong(File::getTotalSpace).sum()/1024.0/1024.0/1024.0;
       String ip= Objects.requireNonNull(this.findNetworkInterface(HA)).getIPv4addr()[0];
       return new BaseDetail()
               .setOsArch(properties.getProperty("os.arch"))
               .setOsName(os.getFamily())
               .setOsVersion(os.getVersionInfo().getVersion())
               .setOsBit(os.getBitness())
               .setCpuName(HA.getProcessor().getProcessorIdentifier().getName())
               .setCpuCore(HA.getProcessor().getLogicalProcessorCount())
               .setMemory(memory)
               .setDisk(diskSize)
               .setIp(ip);
    }
    private NetworkIF findNetworkInterface(HardwareAbstractionLayer HA){
        try{
            for(NetworkIF network:HA.getNetworkIFs()){
                String[] ipv4Addr=network.getIPv4addr();
                NetworkInterface ni=network.queryNetworkInterface();
                if(!ni.isLoopback()&&!ni.isPointToPoint()&&ni.isUp()&&!ni.isVirtual()
                        &&(ni.getName().startsWith("eth")||ni.getName().startsWith("en"))&&ipv4Addr.length>0){
                    return network;
                }
            }
        }catch(IOException e){
            log.error("读取网络接口信息时出现错误",e);
        }
        return null;
    }
}
