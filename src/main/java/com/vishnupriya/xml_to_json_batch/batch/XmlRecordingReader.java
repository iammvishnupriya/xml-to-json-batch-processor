package com.vishnupriya.xml_to_json_batch.batch;

import com.vishnupriya.xml_to_json_batch.config.MappingConfig;
import com.vishnupriya.xml_to_json_batch.model.Recording;
import org.springframework.batch.item.ItemReader;

import javax.xml.stream.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Reads one RECORDING element at a time using StAX streaming — never loads full XML into memory
public class XmlRecordingReader implements ItemReader<Recording>, AutoCloseable {

    private final MappingConfig mappingConfig;
    private final XMLStreamReader xmlReader;
    private final FileInputStream fis;

    public XmlRecordingReader(String filePath, MappingConfig mappingConfig) throws Exception {
        this.mappingConfig = mappingConfig;
        fis = new FileInputStream(filePath);
        XMLInputFactory factory = XMLInputFactory.newInstance();
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        xmlReader = factory.createXMLStreamReader(fis);
    }

    @Override
    public Recording read() throws Exception {
        while (xmlReader.hasNext()) {
            int event = xmlReader.next();
            if (event == XMLStreamConstants.START_ELEMENT
                    && "RECORDING".equals(xmlReader.getLocalName())) {
                return parseRecording();
            }
        }
        return null; // signals end of input to Spring Batch
    }

    private Recording parseRecording() throws XMLStreamException {
        String title = null;
        List<String> artists = new ArrayList<>();
        String currentElement = null;

        while (xmlReader.hasNext()) {
            int event = xmlReader.next();

            if (event == XMLStreamConstants.START_ELEMENT) {
                currentElement = xmlReader.getLocalName();

            } else if (event == XMLStreamConstants.CHARACTERS) {
                String text = xmlReader.getText().trim();
                if (text.isEmpty()) continue;

                if (mappingConfig.getTitleXml().equals(currentElement)) {
                    title = text;
                } else if (mappingConfig.getArtistXml().equals(currentElement)) {
                    artists.add(text);
                }

            } else if (event == XMLStreamConstants.END_ELEMENT) {
                if ("RECORDING".equals(xmlReader.getLocalName())) break;
                currentElement = null;
            }
        }
        return new Recording(title, artists);
    }

    @Override
    public void close() throws IOException {
        try {
            if (xmlReader != null) xmlReader.close();
        } catch (XMLStreamException e) {
            throw new IOException(e);
        } finally {
            if (fis != null) fis.close();
        }
    }
}
