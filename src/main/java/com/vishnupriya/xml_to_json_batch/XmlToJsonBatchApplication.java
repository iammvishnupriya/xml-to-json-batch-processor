package com.vishnupriya.xml_to_json_batch;

import com.vishnupriya.xml_to_json_batch.config.MappingConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MappingConfig.class)
public class XmlToJsonBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(XmlToJsonBatchApplication.class, args);
    }
}
