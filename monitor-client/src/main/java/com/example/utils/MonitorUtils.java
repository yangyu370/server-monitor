package com.example.utils;

import com.example.entity.BaseDetail;
import com.example.entity.RuntimeDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.software.os.OperatingSystem;

import java.io.File;
import java.io.IOException;
import java.net.NetworkInterface;
import java.util.Arrays;
import java.util.Date;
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
    public RuntimeDetail MonitorRuntimeDetail(){
        double staticTime=0.5;
        try{
            HardwareAbstractionLayer HA=systemInfo.getHardware();
            NetworkIF network=Objects.requireNonNull(this.findNetworkInterface(HA));
            CentralProcessor processor=HA.getProcessor();
            double upload=network.getBytesSent(),download=network.getBytesRecv();
            double read=HA.getDiskStores().stream().mapToLong(HWDiskStore::getReadBytes).sum();
            double write=HA.getDiskStores().stream().mapToLong(HWDiskStore::getWriteBytes).sum();
            long[] systemCpuLoadTicks = processor.getSystemCpuLoadTicks();
            Thread.sleep((long)(1000*staticTime));
            network=Objects.requireNonNull(this.findNetworkInterface(HA));
            upload=(network.getBytesSent()-upload)/staticTime;
            download=(network.getBytesRecv()-download)/staticTime;
            read=(HA.getDiskStores().stream().mapToLong(HWDiskStore::getReadBytes).sum()-read)/staticTime;
            write=(HA.getDiskStores().stream().mapToLong(HWDiskStore::getWriteBytes).sum()-write)/staticTime;
            double memory=(HA.getMemory().getTotal()-HA.getMemory().getAvailable())/1024.0/1024.0/1024.0;
            double disk=Arrays.stream(File.listRoots())
                    .mapToLong(file->file.getTotalSpace()-file.getFreeSpace()).sum()/1024.0/1024.0/1024.0;
            return new RuntimeDetail()
                    .setCpuUsage(this.calculateCpuUsage(processor,systemCpuLoadTicks))
                    .setMemoryUsage(memory)
                    .setDiskUsage(disk)
                    .setNetworkUpload(upload/1024)
                    .setNetworkDownload(download/1024)
                    .setDiskRead(read/1024/1024)
                    .setDiskWrite(write/1024/1024)
                    .setTimestamp(new Date().getTime());
        }catch (Exception e){
             log.error("读取运行时数据出现问题",e);
        }
        return null;
    }
    private double calculateCpuUsage(CentralProcessor processor,long[] prevTicks){
        long[] ticks = processor.getSystemCpuLoadTicks();
        long nice = ticks[CentralProcessor.TickType.NICE.getIndex()]
                - prevTicks[CentralProcessor.TickType.NICE.getIndex()];
        long irq = ticks[CentralProcessor.TickType.IRQ.getIndex()]
                - prevTicks[CentralProcessor.TickType.IRQ.getIndex()];
        long softIrq = ticks[CentralProcessor.TickType.SOFTIRQ.getIndex()]
                - prevTicks[CentralProcessor.TickType.SOFTIRQ.getIndex()];
        long steal = ticks[CentralProcessor.TickType.STEAL.getIndex()]
                - prevTicks[CentralProcessor.TickType.STEAL.getIndex()];
        long cSys = ticks[CentralProcessor.TickType.SYSTEM.getIndex()]
                - prevTicks[CentralProcessor.TickType.SYSTEM.getIndex()];
        long cUser = ticks[CentralProcessor.TickType.USER.getIndex()]
                - prevTicks[CentralProcessor.TickType.USER.getIndex()];
        long ioWait = ticks[CentralProcessor.TickType.IOWAIT.getIndex()]
                - prevTicks[CentralProcessor.TickType.IOWAIT.getIndex()];
        long idle = ticks[CentralProcessor.TickType.IDLE.getIndex()]
                - prevTicks[CentralProcessor.TickType.IDLE.getIndex()];
        long totalCpu = cUser + nice + cSys + idle + ioWait + irq + softIrq + steal;
        return (cSys + cUser) * 1.0 / totalCpu;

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
