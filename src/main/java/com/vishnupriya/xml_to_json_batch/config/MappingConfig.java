package com.vishnupriya.xml_to_json_batch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "batch.mapping")
public class MappingConfig {

    private String titleXml;
    private String titleJson;
    private String artistXml;
    private String artistJson;

    public String getTitleXml() { return titleXml; }
    public void setTitleXml(String titleXml) { this.titleXml = titleXml; }

    public String getTitleJson() { return titleJson; }
    public void setTitleJson(String titleJson) { this.titleJson = titleJson; }

    public String getArtistXml() { return artistXml; }
    public void setArtistXml(String artistXml) { this.artistXml = artistXml; }

    public String getArtistJson() { return artistJson; }
    public void setArtistJson(String artistJson) { this.artistJson = artistJson; }
}
