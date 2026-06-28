package cn.feynbin.oxymonitor;

import cn.feynbin.oxymonitor.nativeimage.NativeImageHints;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportRuntimeHints;

@SpringBootApplication
@ImportRuntimeHints(NativeImageHints.class)
public class OxyMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(OxyMonitorApplication.class, args);
    }

}
